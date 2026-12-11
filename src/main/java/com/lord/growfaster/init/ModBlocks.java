package com.lord.growfaster.init;

import com.lord.growfaster.blocks.BlockAcceleratorTier1;
import com.lord.growfaster.blocks.BlockAgriculturalSimulator;
import com.lord.growfaster.blocks.BlockEnhancedFarmland;
import com.lord.growfaster.blocks.BlockAcceleratorTier2;
import com.lord.growfaster.blocks.BlockAcceleratorTier3;
import com.lord.growfaster.blocks.BlockAcceleratorTier4;
import com.lord.growfaster.blocks.BlockAcceleratorTier5;
import com.lord.growfaster.blocks.BlockAgriculturalMachineFrame;
import com.lord.growfaster.blocks.BlockCreativeGenerator;
import com.lord.growfaster.config.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry.ObjectHolder;
import net.minecraftforge.fml.relauncher.Side;

@ObjectHolder("growfaster")
@EventBusSubscriber(modid = "growfaster")
public class ModBlocks {
   public static final Block AGRICULTURAL_SIMULATOR = new BlockAgriculturalSimulator();
   public static final Block AGRICULTURAL_MACHINE_FRAME = new BlockAgriculturalMachineFrame();
   public static final Block ACCELERATOR_TIER1 = new BlockAcceleratorTier1();
   public static final Block ACCELERATOR_TIER2 = new BlockAcceleratorTier2();
   public static final Block ACCELERATOR_TIER3 = new BlockAcceleratorTier3();
   public static final Block ACCELERATOR_TIER4 = new BlockAcceleratorTier4();
   public static final Block ACCELERATOR_TIER5 = new BlockAcceleratorTier5();
   public static final Block FERTILIZED_FARMLAND = new BlockEnhancedFarmland("fertilized_farmland", 2);
   public static final Block ENHANCED_FARMLAND = new BlockEnhancedFarmland("enhanced_farmland", 4);
   public static final Block ULTIMATE_FARMLAND = new BlockEnhancedFarmland("ultimate_farmland", 8);
   public static final Block UNIVERSAL_FARMLAND = new BlockEnhancedFarmland("universal_farmland", 16, true);
   public static final Block CREATIVE_GENERATOR = ModConfig.creativeGeneratorEnabled ? new BlockCreativeGenerator() : null;

   public static void registerBlocks(Register<Block> event) {
      event.getRegistry()
         .registerAll(new Block[]{AGRICULTURAL_SIMULATOR, AGRICULTURAL_MACHINE_FRAME, ACCELERATOR_TIER1, ACCELERATOR_TIER2, ACCELERATOR_TIER3, ACCELERATOR_TIER4, ACCELERATOR_TIER5, FERTILIZED_FARMLAND, ENHANCED_FARMLAND, ULTIMATE_FARMLAND, UNIVERSAL_FARMLAND});
      if (CREATIVE_GENERATOR != null) {
         event.getRegistry().register(CREATIVE_GENERATOR);
      }
   }

   public static void registerItemBlocks(Register<Item> event) {
      event.getRegistry()
         .registerAll(
            new Item[]{
               createItemBlock(AGRICULTURAL_SIMULATOR),
               createItemBlock(AGRICULTURAL_MACHINE_FRAME),
               createItemBlock(ACCELERATOR_TIER1),
               createItemBlock(ACCELERATOR_TIER2),
               createItemBlock(ACCELERATOR_TIER3),
               createItemBlock(ACCELERATOR_TIER4),
               createItemBlock(ACCELERATOR_TIER5),
               createItemBlock(FERTILIZED_FARMLAND),
               createItemBlock(ENHANCED_FARMLAND),
               createItemBlock(ULTIMATE_FARMLAND),
               createItemBlock(UNIVERSAL_FARMLAND)
            }
         );
      if (CREATIVE_GENERATOR != null) {
         event.getRegistry().register(createItemBlock(CREATIVE_GENERATOR));
      }
   }

   private static ItemBlock createItemBlock(Block block) {
      ItemBlock itemBlock = new ItemBlock(block);
      itemBlock.setRegistryName(block.getRegistryName());
      return itemBlock;
   }

   @EventBusSubscriber(modid = "growfaster", value = Side.CLIENT)
   public static class ClientModels {
      @SubscribeEvent
      public static void registerModels(ModelRegistryEvent event) {
         registerModel(AGRICULTURAL_SIMULATOR);
         registerModel(AGRICULTURAL_MACHINE_FRAME);
         registerModel(ACCELERATOR_TIER1);
         registerModel(ACCELERATOR_TIER2);
         registerModel(ACCELERATOR_TIER3);
         registerModel(ACCELERATOR_TIER4);
         registerModel(ACCELERATOR_TIER5);
         registerModel(FERTILIZED_FARMLAND);
         registerModel(ENHANCED_FARMLAND);
         registerModel(ULTIMATE_FARMLAND);
         registerModel(UNIVERSAL_FARMLAND);

         if (CREATIVE_GENERATOR != null) {
            registerModel(CREATIVE_GENERATOR);
         }
      }

      private static void registerModel(Block block) {
         ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(block), 0, new ModelResourceLocation(block.getRegistryName(), "inventory"));
      }
   }
}
