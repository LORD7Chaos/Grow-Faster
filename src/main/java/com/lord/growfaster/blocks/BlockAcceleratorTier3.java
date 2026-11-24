package com.lord.growfaster.blocks;

import com.lord.growfaster.config.ModConfig;

public class BlockAcceleratorTier3 extends BlockGrowthAccelerator {
   public BlockAcceleratorTier3() {
      super(ModConfig.tier3Multiplier, ModConfig.tier3Radius, ModConfig.tier3RF, 3, "accelerator_tier3");
   }
}
