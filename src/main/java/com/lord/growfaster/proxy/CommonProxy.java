package com.lord.growfaster.proxy;

import com.lord.growfaster.init.ModTileEntities;

public class CommonProxy {
   public void preInit() {
   }

   public void init() {
      ModTileEntities.register();
   }

   public void postInit() {
   }
}
