package com.lord.growfaster.blocks;

import com.lord.growfaster.GrowFasterTab;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.EnumPlantType;

public class BlockEnhancedFarmland extends BlockFarmland {
    private final int multiplier;
    private final boolean universal;

    public BlockEnhancedFarmland(String name, int multiplier) {
        this(name, multiplier, false);
    }

    public BlockEnhancedFarmland(String name, int multiplier, boolean universal) {
        super();
        this.multiplier = multiplier;
        this.universal = universal;
        setRegistryName(name);
        setTranslationKey(name);
        setCreativeTab(GrowFasterTab.INSTANCE);
        setHardness(0.6F);
        setLightOpacity(0);
        this.useNeighborBrightness = true;
        setDefaultState(blockState.getBaseState().withProperty(MOISTURE, 7));
        setTickRandomly(true);
    }

    public int getSpeedMultiplier() { return multiplier; }

    public boolean isUniversal() { return universal; }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(MOISTURE, 7);
    }

    @Override
    public boolean isFertile(World world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, IPlantable plantable) {
        if (direction != EnumFacing.UP || plantable == null) return false;
        if (universal) return true;

        BlockPos plantPos = pos.up();
        EnumPlantType type = plantable.getPlantType(world, plantPos);
        if (type == EnumPlantType.Crop) return true;

        Block plantBlock;
        if (plantable instanceof Block) {
            plantBlock = (Block) plantable;
        } else {
            IBlockState plantState = plantable.getPlant(world, plantPos);
            if (plantState == null) return false;
            plantBlock = plantState.getBlock();
        }
        ResourceLocation id = plantBlock.getRegistryName();
        if (id == null || "minecraft".equals(id.getNamespace())) return false;

        if (type == EnumPlantType.Plains) return true;

        IBlockState vanillaFarmland = Blocks.FARMLAND.getDefaultState().withProperty(MOISTURE, 7);
        return Blocks.FARMLAND.canSustainPlant(vanillaFarmland, world, pos, direction, plantable);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote) return;
        if (state.getValue(MOISTURE) != 7) {
            world.setBlockState(pos, state.withProperty(MOISTURE, 7), 2);
        }
        BlockPos plantPos = pos.up();
        if (!world.isBlockLoaded(plantPos)) return;
        for (int i = 1; i < multiplier; i++) {
            IBlockState soil = world.getBlockState(pos);
            if (soil.getBlock() != this) break;
            IBlockState plant = world.getBlockState(plantPos);
            Block block = plant.getBlock();
            if (block instanceof IPlantable) {
                if (!canSustainPlant(soil, world, pos, EnumFacing.UP, (IPlantable) block)) break;
            } else if (!universal || !(block instanceof IGrowable)) break;
            block.updateTick(world, plantPos, plant, random);
        }
    }

    @Override
    public void onFallenUpon(World world, BlockPos pos, Entity entity, float fallDistance) {
        entity.fall(fallDistance, 1.0F);
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.translateToLocal("growfaster.tooltip.speed") + ": x" + multiplier);
        tooltip.add(I18n.translateToLocal("growfaster.tooltip.always_hydrated"));
        tooltip.add(I18n.translateToLocal("growfaster.tooltip.trample_proof"));
        if (universal) tooltip.add(I18n.translateToLocal("growfaster.tooltip.universal_farmland"));
    }
}
