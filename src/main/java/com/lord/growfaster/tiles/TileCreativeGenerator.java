package com.lord.growfaster.tiles;

import com.lord.growfaster.config.ModConfig;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

public class TileCreativeGenerator extends TileEntity implements ITickable, IEnergyStorage {
   private static final EnumFacing[] SIDES = EnumFacing.values();
   private int energyStored;
   private final int rfPerTick;
   private final int maxEnergy = ModConfig.creativeGeneratorBuffer;

   public TileCreativeGenerator() {
      this.rfPerTick = ModConfig.creativeGeneratorRF;
      this.energyStored = this.maxEnergy;
   }

   public void update() {
      if (!this.world.isRemote) {
         if (ModConfig.creativeGeneratorEnabled) {
            if (this.energyStored < this.maxEnergy) {
               this.energyStored = this.maxEnergy;
               this.markDirty();
            }

            for (EnumFacing facing : SIDES) {
               if (this.energyStored <= 0 || this.rfPerTick <= 0) break;
               net.minecraft.util.math.BlockPos target = this.pos.offset(facing);
               if (!this.world.isBlockLoaded(target)) continue;
               TileEntity te = this.world.getTileEntity(target);
               if (te != null) {
                  IEnergyStorage receiver = (IEnergyStorage)te.getCapability(CapabilityEnergy.ENERGY, facing.getOpposite());
                  if (receiver != null && receiver.canReceive()) {
                     int energyToSend = Math.min(this.rfPerTick, this.energyStored);
                     int energyReceived = receiver.receiveEnergy(energyToSend, false);
                     if (energyReceived > 0) {
                        this.energyStored -= energyReceived;
                        this.markDirty();
                        if (this.world.rand.nextInt(20) == 0) {
                           this.world.playEvent(2000, this.pos, 0);
                        }
                     }
                  }
               }
            }

            if (this.energyStored < this.maxEnergy) {
               this.energyStored = this.maxEnergy;
               this.markDirty();
            }
         }
      }
   }

   public int receiveEnergy(int maxReceive, boolean simulate) {
      return 0;
   }

   public int extractEnergy(int maxExtract, boolean simulate) {
      int energyExtracted = Math.min(maxExtract, this.energyStored);
      if (!simulate && energyExtracted > 0) {
         this.energyStored -= energyExtracted;
         this.markDirty();
      }

      return energyExtracted;
   }

   public int getEnergyStored() {
      return this.energyStored;
   }

   public int getMaxEnergyStored() {
      return this.maxEnergy;
   }

   public boolean canExtract() {
      return true;
   }

   public boolean canReceive() {
      return false;
   }

   public NBTTagCompound writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      compound.setInteger("Energy", this.energyStored);
      return compound;
   }

   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      this.energyStored = compound.getInteger("Energy");
      if (this.energyStored <= 0) {
         this.energyStored = this.maxEnergy;
      }
   }

   public int getRfPerTick() {
      return this.rfPerTick;
   }
}
