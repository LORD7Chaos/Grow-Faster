package com.lord.growfaster.tiles;

import com.lord.growfaster.GrowFaster;
import com.lord.growfaster.blocks.BlockGrowthAccelerator;
import com.lord.growfaster.config.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nullable;

public class TileAgriculturalSimulator extends TileEntity implements ITickable, IEnergyStorage {
    public static final int CROP = 0, SOIL = 1, ACCELERATOR = 2, FIRST_OUTPUT = 3, SLOT_COUNT = 15;
    private double progress;
    private int energy;
    private boolean loading;
    private boolean harvestFailed;
    private final NonNullList<ItemStack> pending = NonNullList.create();

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override public int getSlotLimit(int slot) { return slot < FIRST_OUTPUT ? 1 : 64; }
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return slot == CROP ? isCrop(stack) : slot == SOIL ? SimulatorSoil.isSoil(stack) : slot == ACCELERATOR && getAccelerator(stack) != null;
        }
        @Override protected void onContentsChanged(int slot) {
            if (loading) return;
            if (slot == CROP || slot == SOIL) { progress = 0; harvestFailed = false; }
            markDirty();
        }
    };

    private final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return SLOT_COUNT; }
        @Override public ItemStack getStackInSlot(int slot) { return inventory.getStackInSlot(slot); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < FIRST_OUTPUT && inventory.isItemValid(slot, stack) ? inventory.insertItem(slot, stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot >= FIRST_OUTPUT ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) { return inventory.getSlotLimit(slot); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return inventory.isItemValid(slot, stack); }
    };

    public ItemStackHandler getInventory() { return inventory; }
    public boolean isCrop(ItemStack stack) { return world != null && SimulatedCrop.resolve(stack, world, pos) != null; }
    public static BlockGrowthAccelerator getAccelerator(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Block block = Block.getBlockFromItem(stack.getItem());
        return block instanceof BlockGrowthAccelerator ? (BlockGrowthAccelerator) block : null;
    }
    public int getProgressPercent() {
        return pending.isEmpty() ? MathHelper.clamp((int) (progress * 100 / Math.max(1, ModConfig.simulatorGrowthTicks)), 0, 100) : 100;
    }
    public int getEnergyPercent() { return MathHelper.clamp((int) (100L * getEnergyStored() / Math.max(1, getMaxEnergyStored())), 0, 100); }
    public boolean canUse(EntityPlayer player) {
        return world != null && world.getTileEntity(pos) == this && player.getDistanceSq(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5) <= 64;
    }

    @Override public void update() {
        if (world == null || world.isRemote) return;
        if (!pending.isEmpty()) {
            if (storeHarvest()) { pending.clear(); markDirty(); }
            return;
        }
        ItemStack cropStack = inventory.getStackInSlot(CROP);
        if (harvestFailed || cropStack.isEmpty()) return;
        if (ModConfig.requireRedstone && !world.isBlockPowered(pos)) return;
        BlockGrowthAccelerator accelerator = getAccelerator(inventory.getStackInSlot(ACCELERATOR));
        double speed = accelerator == null ? 1 : accelerator.getSpeedMultiplier();
        int cost = accelerator == null ? ModConfig.simulatorBaseRF : accelerator.getRfPerTick();
        if (energy < cost) return;
        IBlockState crop = SimulatedCrop.resolve(cropStack, world, pos);
        ItemStack soil = inventory.getStackInSlot(SOIL);
        if (crop == null || !SimulatorSoil.supports(crop, soil, world, pos)) return;
        speed *= SimulatorSoil.getGrowthMultiplier(soil);
        int growthTicks = Math.max(1, ModConfig.simulatorGrowthTicks);
        energy -= cost;
        // Preserve fractional progress and allow multiple harvests for fast combinations.
        // Cap extreme custom settings to avoid excessive work in a single server tick.
        progress = Math.min(progress + speed, growthTicks * 64.0);
        while (progress >= growthTicks && pending.isEmpty() && !harvestFailed) {
            progress -= growthTicks;
            try {
                pending.addAll(SimulatedCrop.harvest(cropStack, crop, world, pos));
                if (!pending.isEmpty() && storeHarvest()) pending.clear();
            } catch (RuntimeException | LinkageError ex) {
                harvestFailed = true;
                GrowFaster.LOGGER.warn("Unable to simulate crop {} at {}", crop, pos, ex);
            }
        }
        markDirty();
    }

    private boolean storeHarvest() {
        NonNullList<ItemStack> result = NonNullList.withSize(SLOT_COUNT - FIRST_OUTPUT, ItemStack.EMPTY);
        for (int i = 0; i < result.size(); i++) result.set(i, inventory.getStackInSlot(i + FIRST_OUTPUT).copy());
        for (ItemStack drop : pending) {
            int left = drop.getCount();
            for (int pass = 0; pass < 2 && left > 0; pass++) {
                for (int i = 0; i < result.size() && left > 0; i++) {
                    ItemStack current = result.get(i);
                    if (pass == 0 ? current.isEmpty() || !ItemHandlerHelper.canItemStacksStack(current, drop) : !current.isEmpty()) continue;
                    int count = Math.min(left, Math.min(64, drop.getMaxStackSize()) - current.getCount());
                    if (count <= 0) continue;
                    if (current.isEmpty()) { current = drop.copy(); current.setCount(count); result.set(i, current); }
                    else current.grow(count);
                    left -= count;
                }
            }
            if (left > 0) return false;
        }
        for (int i = 0; i < result.size(); i++) inventory.setStackInSlot(i + FIRST_OUTPUT, result.get(i));
        return true;
    }

    public void dropInventory() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
            inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
        for (ItemStack stack : pending) InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
        pending.clear();
    }

    @Override public int receiveEnergy(int amount, boolean simulate) {
        int received = Math.max(0, Math.min(amount, getMaxEnergyStored() - energy));
        if (!simulate && received > 0) { energy += received; markDirty(); }
        return received;
    }
    @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
    @Override public int getEnergyStored() { return energy; }
    @Override public int getMaxEnergyStored() { return ModConfig.rfBuffer; }
    @Override public boolean canExtract() { return false; }
    @Override public boolean canReceive() { return true; }
    @Override public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing side) {
        return capability == CapabilityEnergy.ENERGY || capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, side);
    }
    @Override @Nullable public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing side) {
        if (capability == CapabilityEnergy.ENERGY) return CapabilityEnergy.ENERGY.cast(this);
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(automation);
        return super.getCapability(capability, side);
    }
    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("Inventory", inventory.serializeNBT());
        tag.setDouble("Progress", progress);
        tag.setInteger("Energy", energy);
        tag.setBoolean("HarvestFailed", harvestFailed);
        NBTTagList list = new NBTTagList();
        for (ItemStack stack : pending) list.appendTag(stack.writeToNBT(new NBTTagCompound()));
        tag.setTag("Pending", list);
        return tag;
    }
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        loading = true;
        if (tag.hasKey("Inventory")) {
            NBTTagCompound saved = tag.getCompoundTag("Inventory").copy();
            if (saved.getInteger("Size") == 14) {
                NBTTagList oldItems = saved.getTagList("Items", 10);
                for (int i = 0; i < oldItems.tagCount(); i++) {
                    NBTTagCompound item = oldItems.getCompoundTagAt(i);
                    int slot = item.getInteger("Slot");
                    if (slot >= 1) item.setInteger("Slot", slot + 1);
                }
            }
            saved.setInteger("Size", SLOT_COUNT);
            inventory.deserializeNBT(saved);
        }
        loading = false;
        progress = Math.max(0, tag.getDouble("Progress"));
        energy = MathHelper.clamp(tag.getInteger("Energy"), 0, getMaxEnergyStored());
        harvestFailed = tag.getBoolean("HarvestFailed");
        pending.clear();
        NBTTagList list = tag.getTagList("Pending", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack stack = new ItemStack(list.getCompoundTagAt(i));
            if (!stack.isEmpty()) pending.add(stack);
        }
    }
}
