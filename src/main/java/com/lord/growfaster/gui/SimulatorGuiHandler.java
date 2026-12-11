package com.lord.growfaster.gui;

import com.lord.growfaster.GrowFaster;
import com.lord.growfaster.inventory.ContainerAgriculturalSimulator;
import com.lord.growfaster.tiles.TileAgriculturalSimulator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class SimulatorGuiHandler implements IGuiHandler {
    @Override public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(new BlockPos(x, y, z));
        return id == 0 && tile instanceof TileAgriculturalSimulator ? new ContainerAgriculturalSimulator(player.inventory, (TileAgriculturalSimulator) tile) : null;
    }
    @Override public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        Object container = getServerGuiElement(id, player, world, x, y, z);
        return container instanceof ContainerAgriculturalSimulator ? GrowFaster.proxy.createSimulatorGui((ContainerAgriculturalSimulator) container) : null;
    }
}
