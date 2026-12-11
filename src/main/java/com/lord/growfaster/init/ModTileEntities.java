package com.lord.growfaster.init;

import com.lord.growfaster.config.ModConfig;
import com.lord.growfaster.tiles.TileCreativeGenerator;
import com.lord.growfaster.tiles.TileAgriculturalSimulator;
import com.lord.growfaster.tiles.TileGrowthAccelerator;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ModTileEntities {
   public static void register() {
      GameRegistry.registerTileEntity(TileAgriculturalSimulator.class, "growfaster:agricultural_simulator");
      GameRegistry.registerTileEntity(TileGrowthAccelerator.class, "growfaster:accelerator_tile");
      if (ModConfig.creativeGeneratorEnabled) {
         GameRegistry.registerTileEntity(TileCreativeGenerator.class, "growfaster:creative_generator");
      }
   }
}
