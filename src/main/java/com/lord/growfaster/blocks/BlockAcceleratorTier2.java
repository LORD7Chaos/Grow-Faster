package com.lord.growfaster.blocks;

import com.lord.growfaster.config.ModConfig;

public class BlockAcceleratorTier2 extends BlockGrowthAccelerator {
   public BlockAcceleratorTier2() {
      super(ModConfig.tier2Multiplier, ModConfig.tier2Radius, ModConfig.tier2RF, 2, "accelerator_tier2");
   }
}
