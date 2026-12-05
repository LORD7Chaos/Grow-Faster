package com.lord.growfaster;

import com.lord.growfaster.init.ModBlocks;
import com.lord.growfaster.proxy.CommonProxy;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.crafting.IRecipe;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent.Register;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = "growfaster", version = Tags.VERSION, name = "Grow Faster", acceptedMinecraftVersions = "[1.12.2]")
public class GrowFaster {
   public static final Logger LOGGER = LogManager.getLogger("growfaster");
   @SidedProxy(clientSide = "com.lord.growfaster.proxy.ClientProxy", serverSide = "com.lord.growfaster.proxy.CommonProxy")
   public static CommonProxy proxy;
   @Instance("growfaster")
   public static GrowFaster instance;

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      MinecraftForge.EVENT_BUS.register(this);
      LOGGER.info("I am Grow Faster at version " + Tags.VERSION);
      proxy.preInit();
   }

   @SubscribeEvent
   public void registerRecipes(Register<IRecipe> event) {
   }

   @SubscribeEvent
   public void registerItems(Register<Item> event) {
      ModBlocks.registerItemBlocks(event);
   }

   @SubscribeEvent
   public void registerBlocks(Register<Block> event) {
      ModBlocks.registerBlocks(event);
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      proxy.init();
   }

   @EventHandler
   public void postInit(FMLPostInitializationEvent event) {
      proxy.postInit();
   }

   @EventHandler
   public void serverStarting(FMLServerStartingEvent event) {
   }
}
