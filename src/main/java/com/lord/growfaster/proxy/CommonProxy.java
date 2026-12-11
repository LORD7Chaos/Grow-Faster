package com.lord.growfaster.proxy;

import com.lord.growfaster.init.ModTileEntities;
import com.lord.growfaster.GrowFaster;
import com.lord.growfaster.gui.SimulatorGuiHandler;
import com.lord.growfaster.inventory.ContainerAgriculturalSimulator;
import net.minecraftforge.fml.common.network.NetworkRegistry;

public class CommonProxy {
   public void preInit() {
   }

   public void init() {
      ModTileEntities.register();
      NetworkRegistry.INSTANCE.registerGuiHandler(GrowFaster.instance, new SimulatorGuiHandler());
   }

   public Object createSimulatorGui(ContainerAgriculturalSimulator container) { return null; }

   public void postInit() {
   }
}
