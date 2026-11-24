package com.lord.growfaster.blocks;

import com.lord.growfaster.config.ModConfig;

public class BlockAcceleratorTier5 extends BlockGrowthAccelerator {
   public BlockAcceleratorTier5() {
      super(ModConfig.tier5Multiplier, ModConfig.tier5Radius, ModConfig.tier5RF, 5, "accelerator_tier5");
   }
}
