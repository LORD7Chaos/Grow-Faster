package com.lord.growfaster.blocks;

import com.lord.growfaster.GrowFaster;
import com.lord.growfaster.GrowFasterTab;
import com.lord.growfaster.tiles.TileAgriculturalSimulator;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockAgriculturalSimulator extends BlockContainer {
    public BlockAgriculturalSimulator() {
        super(Material.IRON);
        setRegistryName("agricultural_simulator");
        setTranslationKey("agricultural_simulator");
        setCreativeTab(GrowFasterTab.INSTANCE);
        setHardness(3.5F);
        setResistance(15.0F);
        setHarvestLevel("pickaxe", 2);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileAgriculturalSimulator();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing side, float x, float y, float z) {
        if (!world.isRemote) player.openGui(GrowFaster.instance, 0, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof TileAgriculturalSimulator) {
            TileAgriculturalSimulator simulator = (TileAgriculturalSimulator) tile;
            simulator.dropInventory();
        }
        super.breakBlock(world, pos, state);
    }
}
