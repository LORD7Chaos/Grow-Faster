package com.lord.growfaster.inventory;

import com.lord.growfaster.tiles.TileAgriculturalSimulator;
import com.lord.growfaster.tiles.SimulatorSoil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerAgriculturalSimulator extends Container {
    private final TileAgriculturalSimulator tile;
    public int progressPercent, energyPercent;
    private int lastProgress = -1, lastEnergy = -1;

    public ContainerAgriculturalSimulator(InventoryPlayer player, TileAgriculturalSimulator tile) {
        this.tile = tile;
        addMachineSlot(TileAgriculturalSimulator.CROP, 39, 25);
        addMachineSlot(TileAgriculturalSimulator.SOIL, 39, 50);
        addMachineSlot(TileAgriculturalSimulator.ACCELERATOR, 39, 75);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 4; col++)
                addMachineSlot(TileAgriculturalSimulator.FIRST_OUTPUT + row * 4 + col, 105 + col * 18, 29 + row * 18);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlotToContainer(new Slot(player, col + row * 9 + 9, 14 + col * 18, 118 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlotToContainer(new Slot(player, col, 14 + col * 18, 176));
    }

    private void addMachineSlot(final int index, int x, int y) {
        addSlotToContainer(new SlotItemHandler(tile.getInventory(), index, x, y) {
            @Override public boolean isItemValid(ItemStack stack) { return tile.getInventory().isItemValid(index, stack); }
            @Override public int getItemStackLimit(ItemStack stack) { return Math.min(getSlotStackLimit(), stack.getMaxStackSize()); }
            @Override public void onSlotChanged() { tile.markDirty(); }
        });
    }

    @Override public boolean canInteractWith(EntityPlayer player) { return tile.canUse(player); }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (!slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        int machine = TileAgriculturalSimulator.SLOT_COUNT;
        if (index < machine) {
            if (!mergeItemStack(stack, machine, inventorySlots.size(), true)) return ItemStack.EMPTY;
        } else if (TileAgriculturalSimulator.getAccelerator(stack) != null) {
            if (!mergeItemStack(stack, TileAgriculturalSimulator.ACCELERATOR, TileAgriculturalSimulator.ACCELERATOR + 1, false)) return ItemStack.EMPTY;
        } else if (tile.isCrop(stack)) {
            if (!mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (SimulatorSoil.isSoil(stack)) {
            if (!mergeItemStack(stack, TileAgriculturalSimulator.SOIL, TileAgriculturalSimulator.SOIL + 1, false)) return ItemStack.EMPTY;
        } else if (index < machine + 27) {
            if (!mergeItemStack(stack, machine + 27, inventorySlots.size(), false)) return ItemStack.EMPTY;
        } else if (!mergeItemStack(stack, machine, machine + 27, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override public void addListener(IContainerListener listener) {
        super.addListener(listener);
        listener.sendWindowProperty(this, 0, tile.getProgressPercent());
        listener.sendWindowProperty(this, 1, tile.getEnergyPercent());
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int progress = tile.getProgressPercent(), energy = tile.getEnergyPercent();
        for (IContainerListener listener : listeners) {
            if (lastProgress != progress) listener.sendWindowProperty(this, 0, progress);
            if (lastEnergy != energy) listener.sendWindowProperty(this, 1, energy);
        }
        lastProgress = progress;
        lastEnergy = energy;
    }

    @Override public void updateProgressBar(int id, int value) {
        if (id == 0) progressPercent = value;
        if (id == 1) energyPercent = value;
    }
}
