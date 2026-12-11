package com.lord.growfaster.proxy;

import com.lord.growfaster.gui.GuiAgriculturalSimulator;
import com.lord.growfaster.inventory.ContainerAgriculturalSimulator;

public class ClientProxy extends CommonProxy {
   @Override
   public Object createSimulatorGui(ContainerAgriculturalSimulator container) { return new GuiAgriculturalSimulator(container); }
   @Override
   public void preInit() {
      super.preInit();
   }

   @Override
   public void init() {
      super.init();
   }

   @Override
   public void postInit() {
      super.postInit();
   }
}
