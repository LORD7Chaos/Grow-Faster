package com.lord.growfaster.blocks;

import com.lord.growfaster.config.ModConfig;

public class BlockAcceleratorTier1 extends BlockGrowthAccelerator {
   public BlockAcceleratorTier1() {
      super(ModConfig.tier1Multiplier, ModConfig.tier1Radius, ModConfig.tier1RF, 1, "accelerator_tier1");
   }
}
