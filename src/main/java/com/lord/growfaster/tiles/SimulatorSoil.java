package com.lord.growfaster.tiles;

import com.lord.growfaster.blocks.BlockEnhancedFarmland;
import com.lord.growfaster.config.ModConfig;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.oredict.OreDictionary;

public final class SimulatorSoil {
    private SimulatorSoil() {}

    public static boolean isSoil(ItemStack stack) {
        if (stack.isEmpty() || stack.getMetadata() == OreDictionary.WILDCARD_VALUE) return false;
        if (!(stack.getItem() instanceof ItemBlock) && stack.getItem() != Items.WATER_BUCKET) return false;
        if (stack.getItem().getRegistryName() == null || ModConfig.simulatorAllowedSoils == null) return false;
        String id = stack.getItem().getRegistryName().toString();
        for (String raw : ModConfig.simulatorAllowedSoils) {
            if (raw == null) continue;
            String entry = raw.trim();
            if (entry.equals(id) || entry.equals(id + ":*")) return true;
            if (!entry.startsWith(id + ":")) continue;
            try {
                if (Integer.parseInt(entry.substring(id.length() + 1)) == stack.getMetadata()) return true;
            } catch (NumberFormatException ignored) {}
        }
        return false;
    }

    private static IBlockState state(ItemStack stack) {
        Block block = ((ItemBlock) stack.getItem()).getBlock();
        return block.getStateFromMeta(stack.getMetadata());
    }

    public static int getGrowthMultiplier(ItemStack soil) {
        if (soil.isEmpty()) return 1;
        Block block = Block.getBlockFromItem(soil.getItem());
        return block instanceof BlockEnhancedFarmland ? ((BlockEnhancedFarmland) block).getSpeedMultiplier() : 1;
    }

    public static boolean supports(IBlockState crop, ItemStack soil, World world, BlockPos pos) {
        if (crop == null || !isSoil(soil)) return false;
        Block soilBlock = Block.getBlockFromItem(soil.getItem());
        if (soilBlock instanceof BlockEnhancedFarmland && ((BlockEnhancedFarmland) soilBlock).isUniversal()) return true;
        Block plant = crop.getBlock();
        if (plant == Blocks.WATERLILY) return soil.getItem() == Items.WATER_BUCKET;
        if (soil.getItem() == Items.WATER_BUCKET) return plantType(plant, world, pos) == EnumPlantType.Water;
        try {
            IBlockState ground = state(soil);
            Block block = ground.getBlock();
            Material material = ground.getMaterial();
            boolean farmland = block instanceof BlockFarmland;
            boolean dirt = !farmland && (material == Material.GROUND || material == Material.GRASS || SimulatedCrop.hasOre(soil, "dirt"));
            boolean sand = material == Material.SAND && block != Blocks.SOUL_SAND || SimulatedCrop.hasOre(soil, "sand");
            if (plant == Blocks.CHORUS_FLOWER) return block == Blocks.END_STONE;
            if (plant == Blocks.NETHER_WART) return block == Blocks.SOUL_SAND;
            if (plant == Blocks.CACTUS) return sand;
            if (plant == Blocks.REEDS) return dirt || sand;
            if (plant == Blocks.COCOA) return block == Blocks.LOG && (soil.getMetadata() & 3) == 3;
            if (plant == Blocks.PUMPKIN || plant == Blocks.MELON_BLOCK || plant == Blocks.WHEAT || plant == Blocks.CARROTS || plant == Blocks.POTATOES || plant == Blocks.BEETROOTS) return dirt || farmland;
            if (SimulatedCrop.isTree(crop)) return dirt;
            if (plant == Blocks.BROWN_MUSHROOM || plant == Blocks.RED_MUSHROOM) return dirt || farmland;
            if (plant == Blocks.DEADBUSH) return dirt || sand || material == Material.CLAY;
            if (plant == Blocks.VINE) return material == Material.WOOD || material == Material.ROCK;
            EnumPlantType type = plantType(plant, world, pos);
            if (world != null && plant instanceof IPlantable) {
                try {
                    if (block.canSustainPlant(ground, world, pos.down(), EnumFacing.UP, (IPlantable) plant)) return true;
                } catch (RuntimeException | LinkageError ignored) {}
            }
            if (type == EnumPlantType.Crop) return farmland || dirt;
            if (type == EnumPlantType.Desert) return sand;
            if (type == EnumPlantType.Nether) return block == Blocks.SOUL_SAND;
            if (type == EnumPlantType.Beach) return dirt || sand;
            if (type == EnumPlantType.Cave) return dirt || material == Material.ROCK;
            if (type == EnumPlantType.Water) return false;
            return dirt || farmland;
        } catch (RuntimeException | LinkageError ignored) { return false; }
    }

    private static EnumPlantType plantType(Block plant, World world, BlockPos pos) {
        if (plant instanceof IPlantable) {
            try { return ((IPlantable) plant).getPlantType(world, pos); }
            catch (RuntimeException | LinkageError ignored) {}
        }
        return null;
    }
}
