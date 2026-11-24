package com.lord.growfaster.blocks;

import com.lord.growfaster.GrowFasterTab;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockAgriculturalMachineFrame extends Block {
   public BlockAgriculturalMachineFrame() {
      super(Material.IRON);
      this.setHardness(5.0F);
      this.setResistance(10.0F);
      this.setHarvestLevel("pickaxe", 1);
      this.setSoundType(SoundType.METAL);
      this.setTranslationKey("agricultural_machine_frame");
      this.setRegistryName("agricultural_machine_frame");
      this.setCreativeTab(GrowFasterTab.INSTANCE);
   }
}
