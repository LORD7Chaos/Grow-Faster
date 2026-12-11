package com.lord.growfaster.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.common.config.Config.LangKey;
import net.minecraftforge.common.config.Config.Name;
import net.minecraftforge.common.config.Config.RangeDouble;
import net.minecraftforge.common.config.Config.RangeInt;
import net.minecraftforge.common.config.Config.Type;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = "growfaster")
@LangKey("growfaster.config.title")
public class ModConfig {
   @Name("Tier 1 Multiplier")

   @RangeDouble(min = 1.0, max = 100.0)
   public static double tier1Multiplier = 2.0;
   @Name("Tier 2 Multiplier")

   @RangeDouble(min = 1.0, max = 100.0)
   public static double tier2Multiplier = 4.0;
   @Name("Tier 3 Multiplier")

   @RangeDouble(min = 1.0, max = 100.0)
   public static double tier3Multiplier = 8.0;
   @Name("Tier 4 Multiplier")

   @RangeDouble(min = 1.0, max = 100.0)
   public static double tier4Multiplier = 16.0;
   @Name("Tier 5 Multiplier")

   @RangeDouble(min = 1.0, max = 100.0)
   public static double tier5Multiplier = 32.0;
   @Name("Tier 1 Radius")

   @RangeInt(min = 0, max = 8)
   public static int tier1Radius = 1;
   @Name("Tier 2 Radius")
   @RangeInt(min = 0, max = 8)
   public static int tier2Radius = 2;
   @Name("Tier 3 Radius")
   @RangeInt(min = 0, max = 8)
   public static int tier3Radius = 3;
   @Name("Tier 4 Radius")
   @RangeInt(min = 0, max = 8)
   public static int tier4Radius = 4;
   @Name("Tier 5 Radius")
   @RangeInt(min = 0, max = 8)
   public static int tier5Radius = 5;
   @Name("Tier 1 RF/t")

   @RangeInt(min = 0, max = 100000)
   public static int tier1RF = 5;
   @Name("Tier 2 RF/t")
   @RangeInt(min = 0, max = 100000)
   public static int tier2RF = 20;
   @Name("Tier 3 RF/t")
   @RangeInt(min = 0, max = 100000)
   public static int tier3RF = 80;
   @Name("Tier 4 RF/t")
   @RangeInt(min = 0, max = 100000)
   public static int tier4RF = 320;
   @Name("Tier 5 RF/t")
   @RangeInt(min = 0, max = 100000)
   public static int tier5RF = 1280;
   @Name("Internal RF Buffer")

   @RangeInt(min = 1000, max = 1000000)
   public static int rfBuffer = 10000;
   @Name("Base Growth Tick Interval")

   @RangeInt(min = 5, max = 100)
   public static int baseTickInterval = 20;
   @Name("Particle Effects")

   public static boolean particleEffects = true;
   @Name("Require Redstone Signal")

   public static boolean requireRedstone = false;
   @Name("Creative Generator RF/t")

   @RangeInt(min = 0, max = 10000000)
   public static int creativeGeneratorRF = 500000;
   @Name("Creative Generator Internal Buffer")

   @RangeInt(min = 10000, max = 100000000)
   public static int creativeGeneratorBuffer = 10000000;
   @Name("Creative Generator Enabled")

   public static boolean creativeGeneratorEnabled = true;
   @Name("Simulator Base Growth Ticks")
   @RangeInt(min = 1, max = 72000)
   public static int simulatorGrowthTicks = 200;
   @Name("Simulator Base RF/t")
   @RangeInt(min = 0, max = 100000)
   public static int simulatorBaseRF = 5;

   @Name("Simulator Allowed Soils")
   @Config.Comment({
      "Allowed soil items for the Technical Agricultural Simulator.",
      "Use modid:item for all metadata values, or modid:item:meta for a specific variant.",
      "Add soil blocks from other mods here. Removing an entry disables that soil.",
      "Plants still require compatible soil; Universal Farmland supports all recognized crops.",
      "Restart Minecraft/server after editing so JEI and the simulator use the same list."
   })
   @Config.RequiresMcRestart
   public static String[] simulatorAllowedSoils = {
      "minecraft:dirt",
      "minecraft:grass",
      "minecraft:farmland",
      "minecraft:sand",
      "minecraft:soul_sand",
      "minecraft:end_stone",
      "minecraft:mycelium",
      "growfaster:fertilized_farmland",
      "growfaster:enhanced_farmland",
      "growfaster:ultimate_farmland",
      "growfaster:universal_farmland"
   };

   @Name("Cache Update Interval")

   @RangeInt(min = 20, max = 200)
   public static int cacheUpdateInterval = 100;

   @EventBusSubscriber(modid = "growfaster")
   private static class EventHandler {
      @SubscribeEvent
      public static void onConfigChanged(OnConfigChangedEvent event) {
         if (event.getModID().equals("growfaster")) {
            ConfigManager.sync("growfaster", Type.INSTANCE);
         }
      }
   }
}
