package com.lord.growfaster.tiles;

import com.lord.growfaster.config.ModConfig;
import com.lord.growfaster.blocks.BlockGrowthAccelerator;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.IGrowable;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockMycelium;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

public class TileGrowthAccelerator extends TileEntity implements ITickable, IEnergyStorage {
   private double multiplier;
   private int radius;
   private int rfPerTick;
   private int tier;
   private int energyStored = 0;
   private int tickCounter = 0;
   private boolean isActive = true;
   private final List<BlockPos> cachedPlantPositions = new ArrayList<>();
   private boolean cacheInitialized = false;
   private int cacheUpdateCounter = 0;

   public TileGrowthAccelerator(double multiplier, int radius, int rfPerTick, int tier) {
      this.multiplier = multiplier;
      this.radius = radius;
      this.rfPerTick = rfPerTick;
      this.tier = tier;
   }

   public TileGrowthAccelerator() {
      this.multiplier = 1.0;
      this.radius = 1;
      this.rfPerTick = 0;
      this.tier = 1;
   }

   @Override
   public void onLoad() {
      super.onLoad();
      if (this.world != null && this.world.getBlockState(this.pos).getBlock() instanceof BlockGrowthAccelerator) {
         BlockGrowthAccelerator block = (BlockGrowthAccelerator) this.world.getBlockState(this.pos).getBlock();
         this.multiplier = block.getSpeedMultiplier();
         this.radius = block.getRadius();
         this.rfPerTick = block.getRfPerTick();
         this.tier = block.getTier();
      }
   }

   public void update() {
      if (this.world != null && !this.world.isRemote) {
         if (this.pos != null) {
            if (ModConfig.requireRedstone && !this.world.isBlockPowered(this.pos)) {
               this.isActive = false;
            } else {
               this.isActive = true;
               if (this.rfPerTick <= 0 || this.energyStored >= this.rfPerTick) {
                  this.tickCounter++;
                  int requiredTicks = (int)Math.max(1L, Math.round(ModConfig.baseTickInterval / this.multiplier));
                  if (this.tickCounter >= requiredTicks) {
                     this.tickCounter = 0;
                     if (this.rfPerTick > 0) {
                        this.energyStored = this.energyStored - this.rfPerTick;
                        this.markDirty();
                     }

                     this.cacheUpdateCounter++;
                     if (this.cacheUpdateCounter >= ModConfig.cacheUpdateInterval || !this.cacheInitialized) {
                        this.updateCache();
                        this.cacheUpdateCounter = 0;
                     }

                     this.accelerateCachedPlants();
                  }
               }
            }
         }
      }
   }

   private void updateCache() {
      if (this.world != null && this.pos != null) {
         this.cachedPlantPositions.clear();
         this.cacheInitialized = true;
         BlockPos.MutableBlockPos targetPos = new BlockPos.MutableBlockPos();
         BlockPos center = this.pos.up();

         for (int x = -this.radius; x <= this.radius; x++) {
            for (int y = -this.radius; y <= this.radius; y++) {
               for (int z = -this.radius; z <= this.radius; z++) {
                  targetPos.setPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                  if (targetPos.getY() >= 0 && targetPos.getY() < this.world.getHeight() && this.world.isBlockLoaded(targetPos) && this.isGrowableBlock(targetPos)) {
                     this.cachedPlantPositions.add(targetPos.toImmutable());
                  }
               }
            }
         }

      }
   }

   private boolean isGrowableBlock(BlockPos pos) {
      if (this.world == null) {
         return false;
      }

      IBlockState state = this.world.getBlockState(pos);
      return isSupportedPlant(state);
   }

   private boolean isSupportedPlant(IBlockState state) {
      return state.getBlock() instanceof IGrowable
          && !(state.getBlock() instanceof BlockGrass)
          && !(state.getBlock() instanceof BlockMycelium);
   }

   private void accelerateCachedPlants() {
      if (!this.cachedPlantPositions.isEmpty()) {
         Iterator<BlockPos> iterator = this.cachedPlantPositions.iterator();

         while (iterator.hasNext()) {
            BlockPos plantPos = iterator.next();
            if (plantPos != null && this.world.isBlockLoaded(plantPos)) {
               if (this.tryGrowAtPosition(plantPos)) {
                  iterator.remove();
               }
            }
         }
      }
   }

   private boolean tryGrowAtPosition(BlockPos pos) {
      IBlockState state = this.world.getBlockState(pos);
      if (!isSupportedPlant(state)) {
         return true;
      }

      int growthSteps = this.calculateGrowthSteps();
      boolean grew = false;

      for (int i = 0; i < growthSteps; i++) {
         IBlockState current = i == 0 ? state : this.world.getBlockState(pos);
         if (!isSupportedPlant(current)) {
            break;
         }

         IGrowable currentGrowable = (IGrowable)current.getBlock();
         if (!currentGrowable.canGrow(this.world, pos, current, false)) {
            break;
         }

         currentGrowable.grow(this.world, this.world.rand, pos, current);
         grew = true;
      }

      if (grew && ModConfig.particleEffects) {
         this.world.playEvent(2005, pos, 0);
         if (this.tier >= 4 && this.world.rand.nextInt(3) == 0) {
            this.world.playEvent(2005, pos, 7);
         }
      }

      IBlockState newState = this.world.getBlockState(pos);
      if (isSupportedPlant(newState)) {
         IGrowable newGrowable = (IGrowable)newState.getBlock();
         return !newGrowable.canGrow(this.world, pos, newState, false);
      } else {
         return true;
      }
   }

   private int calculateGrowthSteps() {
      switch (this.tier) {
         case 1:
            return 1;
         case 2:
            return 1;
         case 3:
            return 2;
         case 4:
            return 3;
         case 5:
            return 4;
         default:
            return 1;
      }
   }

   public int receiveEnergy(int maxReceive, boolean simulate) {
      int energyReceived = Math.max(0, Math.min(maxReceive, this.getMaxEnergyStored() - this.energyStored));
      if (!simulate && energyReceived > 0) {
         this.energyStored += energyReceived;
         this.markDirty();
      }

      return energyReceived;
   }

   public int extractEnergy(int maxExtract, boolean simulate) {
      return 0;
   }

   public int getEnergyStored() {
      return this.energyStored;
   }

   public int getMaxEnergyStored() {
      return ModConfig.rfBuffer;
   }

   public boolean canExtract() {
      return false;
   }

   public boolean canReceive() {
      return true;
   }

   public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
      return capability == CapabilityEnergy.ENERGY ? true : super.hasCapability(capability, facing);
   }

   @Nullable
   public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
      return (T)(capability == CapabilityEnergy.ENERGY ? CapabilityEnergy.ENERGY.cast(this) : super.getCapability(capability, facing));
   }

   public NBTTagCompound writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      compound.setInteger("Energy", this.energyStored);
      compound.setInteger("TickCounter", this.tickCounter);
      return compound;
   }

   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.energyStored = compound.getInteger("Energy");
      this.tickCounter = compound.getInteger("TickCounter");
   }

   public int getRfPerTick() {
      return this.rfPerTick;
   }

   public double getMultiplier() {
      return this.multiplier;
   }

   public int getRadius() {
      return this.radius;
   }

   public int getTier() {
      return this.tier;
   }

   public boolean isActive() {
      return this.isActive && (this.rfPerTick == 0 || this.energyStored >= this.rfPerTick);
   }

   public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
      return oldState.getBlock() != newState.getBlock();
   }
}
