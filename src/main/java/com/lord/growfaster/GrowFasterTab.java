package com.lord.growfaster;

import com.lord.growfaster.init.ModBlocks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class GrowFasterTab extends CreativeTabs {
   public static final GrowFasterTab INSTANCE = new GrowFasterTab();

   public GrowFasterTab() {
      super("growfaster");
   }

   public ItemStack createIcon() {
      return new ItemStack(ModBlocks.ACCELERATOR_TIER1);
   }
}
