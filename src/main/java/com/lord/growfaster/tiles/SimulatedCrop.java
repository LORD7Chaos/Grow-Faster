package com.lord.growfaster.tiles;

import net.minecraft.block.*;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.oredict.OreDictionary;
import gnu.trove.map.TIntObjectMap;
import java.lang.reflect.Field;
import java.util.*;

public final class SimulatedCrop {
    private SimulatedCrop() {}
    private static final Map<IBlockState, List<ItemStack>> TREES = new HashMap<>();

    public static IBlockState resolve(ItemStack stack, World world, BlockPos pos) {
        if (stack.isEmpty() || stack.getMetadata() == OreDictionary.WILDCARD_VALUE) return null;
        try {
            IBlockState plant;
            if (stack.getItem() == Items.DYE && stack.getMetadata() == 3) plant = Blocks.COCOA.getDefaultState();
            else if (stack.getItem() == Items.REEDS) plant = Blocks.REEDS.getDefaultState();
            else if (stack.getItem() == Items.WHEAT_SEEDS) plant = Blocks.WHEAT.getDefaultState();
            else if (stack.getItem() == Items.BEETROOT_SEEDS) plant = Blocks.BEETROOTS.getDefaultState();
            else if (stack.getItem() == Items.PUMPKIN_SEEDS) plant = Blocks.PUMPKIN_STEM.getDefaultState();
            else if (stack.getItem() == Items.MELON_SEEDS) plant = Blocks.MELON_STEM.getDefaultState();
            else if (stack.getItem() == Items.CARROT) plant = Blocks.CARROTS.getDefaultState();
            else if (stack.getItem() == Items.POTATO) plant = Blocks.POTATOES.getDefaultState();
            else if (stack.getItem() == Items.NETHER_WART) plant = Blocks.NETHER_WART.getDefaultState();
            else if (stack.getItem() instanceof ItemBlock) {
                Block block = ((ItemBlock) stack.getItem()).getBlock();
                if (!isPlant(block) && !hasOre(stack, "treeSapling")) return null;
                if (!isPlantingBlock(stack, block)) return null;
                plant = block.getStateFromMeta(stack.getMetadata());
            } else if (stack.getItem() instanceof IPlantable) {
                plant = plantOf(stack, world, pos);
                if (plant != null && isOtherSeedVariant(stack, plant, world, pos)) return null;
            } else return null;
            if (plant == null || plant.getBlock() == Blocks.AIR) return null;
            Block block = plant.getBlock();
            if (isTree(plant)) return treeProducts(plant).isEmpty() ? null : plant;
            if (block == Blocks.PUMPKIN_STEM) return Blocks.PUMPKIN.getDefaultState();
            if (block == Blocks.MELON_STEM) return Blocks.MELON_BLOCK.getDefaultState();
            if (block == Blocks.COCOA) return plant.withProperty(BlockCocoa.AGE, 2);
            if (block == Blocks.CHORUS_FLOWER) return Blocks.CHORUS_FLOWER.getDefaultState();
            if (block == Blocks.REEDS || block == Blocks.CACTUS) return block.getDefaultState();
            for (IProperty<?> property : plant.getPropertyKeys()) {
                String name = property.getName();
                if ((name.equals("age") || name.equals("growth") || name.equals("stage")) && property.getValueClass() == Integer.class)
                    plant = mature(plant, property);
            }
            return plant;
        } catch (RuntimeException | LinkageError ignored) { return null; }
    }

    // IPlantable.getPlant has no stack argument, so one item holding several seeds (Natura) answers
    // the same block for all of them. Such items keep their real blocks in a metadata keyed "states" map.
    private static IBlockState plantOf(ItemStack stack, World world, BlockPos pos) {
        for (Class<?> type = stack.getItem().getClass(); type != Item.class && type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField("states");
                field.setAccessible(true);
                Object states = field.get(stack.getItem());
                if (states instanceof TIntObjectMap) {
                    Object state = ((TIntObjectMap<?>) states).get(stack.getMetadata());
                    return state instanceof IBlockState ? (IBlockState) state : null;
                }
            } catch (NoSuchFieldException ignored) {
            } catch (IllegalAccessException | RuntimeException ignored) { break; }
        }
        return ((IPlantable) stack.getItem()).getPlant(world, pos);
    }

    // The crop's pick-block stack is its seed. The same item with another metadata means this
    // variant is not the seed (Tropicraft roasted beans and coffee berries).
    private static boolean isOtherSeedVariant(ItemStack stack, IBlockState plant, World world, BlockPos pos) {
        if (!stack.getItem().getHasSubtypes()) return false;
        ItemStack seed = pickSeed(plant, world, pos);
        return seed.getItem() == stack.getItem() && seed.getMetadata() != stack.getMetadata();
    }

    private static ItemStack pickSeed(IBlockState plant, World world, BlockPos pos) {
        try { return plant.getBlock().getItem(world, pos, plant); }
        catch (RuntimeException | LinkageError ignored) { return ItemStack.EMPTY; }
    }

    private static boolean grows(IBlockState state) {
        for (IProperty<?> property : state.getPropertyKeys()) {
            String name = property.getName();
            if (name.equals("age") || name.equals("growth") || name.equals("stage")) return true;
        }
        return false;
    }

    private static boolean isPlantingBlock(ItemStack stack, Block block) {
        if (block instanceof BlockCrops || block instanceof BlockStem || block instanceof BlockNetherWart
                || block instanceof BlockCocoa || block == Blocks.REEDS || block == Blocks.CHORUS_PLANT) return false;
        if (block == Blocks.DOUBLE_PLANT && (stack.getMetadata() < 0 || stack.getMetadata() > 5
                || stack.getMetadata() == 2 || stack.getMetadata() == 3)) return false;
        if (block == Blocks.TALLGRASS && (stack.getMetadata() < 1 || stack.getMetadata() > 2)) return false;
        if (block == Blocks.SAPLING && (stack.getMetadata() < 0 || stack.getMetadata() > 5)) return false;
        if (block == Blocks.CHORUS_FLOWER && stack.getMetadata() != 0) return false;
        if (block == Blocks.CHORUS_FLOWER || block == Blocks.SAPLING || block == Blocks.CACTUS
                || block == Blocks.VINE || block == Blocks.TALLGRASS || block == Blocks.DEADBUSH
                || block == Blocks.DOUBLE_PLANT || block == Blocks.WATERLILY
                || block == Blocks.RED_FLOWER || block == Blocks.YELLOW_FLOWER
                || block == Blocks.BROWN_MUSHROOM || block == Blocks.RED_MUSHROOM) return true;
        if (block.getRegistryName() == null || "minecraft".equals(block.getRegistryName().getNamespace())) return false;
        // Reject internal block forms which use a different item for planting or harvesting.
        IBlockState state = block.getStateFromMeta(stack.getMetadata());
        for (IProperty<?> property : state.getPropertyKeys()) {
            String name = property.getName();
            if (name.equals("age") || name.equals("growth")) {
                if (property.getValueClass() == Integer.class) state = mature(state, property);
                Item dropped = block.getItemDropped(state, new Random(42), 0);
                if (dropped != stack.getItem() && !hasOre(stack, "treeSapling")) return false;
            }
        }
        return Item.getItemFromBlock(block) == stack.getItem();
    }

    private static boolean isPlant(Block block) {
        return block instanceof IPlantable || block instanceof BlockBush || block instanceof BlockVine
                || block instanceof BlockCactus || block instanceof BlockReed || block == Blocks.CHORUS_FLOWER || block == Blocks.CHORUS_PLANT
                || (block instanceof IGrowable && block.getDefaultState().getMaterial() == net.minecraft.block.material.Material.PLANTS);
    }
    static boolean hasOre(ItemStack stack, String name) {
        if (stack.isEmpty()) return false;
        for (int id : OreDictionary.getOreIDs(stack)) if (name.equals(OreDictionary.getOreName(id))) return true;
        return false;
    }
    static boolean isTree(IBlockState state) {
        return state.getBlock() instanceof BlockSapling || hasOre(asItem(state), "treeSapling");
    }
    private static ItemStack asItem(IBlockState state) {
        return new ItemStack(state.getBlock(), 1, state.getBlock().damageDropped(state));
    }
    @SuppressWarnings("unchecked")
    private static IBlockState mature(IBlockState state, IProperty<?> property) {
        IProperty<Integer> age = (IProperty<Integer>) property;
        return state.withProperty(age, Collections.max(age.getAllowedValues()));
    }

    private static List<ItemStack> treeProducts(IBlockState state) {
        List<ItemStack> cached = TREES.get(state);
        if (cached != null) return cached;
        List<ItemStack> products = new ArrayList<>();
        Block block = state.getBlock();
        if (block == Blocks.SAPLING) {
            int type = state.getValue(BlockSapling.TYPE).getMetadata();
            products.add(new ItemStack(type < 4 ? Blocks.LOG : Blocks.LOG2, 4, type % 4));
            products.add(new ItemStack(type < 4 ? Blocks.LEAVES : Blocks.LEAVES2, 2, type % 4));
        } else {
            ItemStack sapling = asItem(state);
            ItemStack log = findTreePart(sapling, "logWood");
            ItemStack leaves = findTreePart(sapling, "treeLeaves");
            if (!log.isEmpty()) {
                log.setCount(4); products.add(log);
                if (!leaves.isEmpty()) { leaves.setCount(2); products.add(leaves); }
            }
        }
        if (!products.isEmpty()) products.add(asItem(state));
        if (!products.isEmpty()) TREES.put(state, products);
        return products;
    }
    private static ItemStack findTreePart(ItemStack sapling, String ore) {
        if (sapling.isEmpty() || sapling.getItem().getRegistryName() == null) return ItemStack.EMPTY;
        List<ItemStack> sameMod = new ArrayList<>();
        for (ItemStack part : OreDictionary.getOres(ore, false)) {
            if (part.isEmpty() || part.getItem().getRegistryName() == null || !part.getItem().getRegistryName().getNamespace().equals(sapling.getItem().getRegistryName().getNamespace())) continue;
            if (part.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                NonNullList<ItemStack> variants = NonNullList.create();
                try { part.getItem().getSubItems(net.minecraft.creativetab.CreativeTabs.SEARCH, variants); } catch (RuntimeException | LinkageError ignored) {}
                sameMod.addAll(variants);
            } else sameMod.add(part);
        }
        String key = species(sapling);
        for (ItemStack part : sameMod) if (!key.isEmpty() && key.equals(species(part))) return part.copy();
        return ItemStack.EMPTY;
    }
    private static String species(ItemStack stack) {
        return stack.getItem().getTranslationKey(stack).toLowerCase(Locale.ROOT)
                .replaceAll("saplings?|logs?|wood|leaves|leaf|tile|item|[^a-z0-9]", "");
    }
    @SuppressWarnings("deprecation")
    public static NonNullList<ItemStack> harvest(ItemStack seed, IBlockState state, World world, BlockPos pos) {
        NonNullList<ItemStack> drops = NonNullList.create();
        if (state.getBlock() == Blocks.REEDS) {
            drops.add(new ItemStack(Items.REEDS, 2));
        } else if (isTree(state)) {
            for (ItemStack product : treeProducts(state)) if (!product.isEmpty()) drops.add(product.copy());
        } else if (state.getBlock() == Blocks.CHORUS_FLOWER) {
            drops.add(new ItemStack(Items.CHORUS_FRUIT, 4));
            drops.add(new ItemStack(Blocks.CHORUS_FLOWER));
        } else if (state.getBlock() instanceof BlockDoublePlant) {
            drops.add(new ItemStack(Blocks.DOUBLE_PLANT, 1, state.getValue(BlockDoublePlant.VARIANT).getMeta()));
        } else if (state.getBlock() instanceof BlockVine || state.getBlock() instanceof BlockMushroom || state.getBlock() == Blocks.TALLGRASS || state.getBlock() == Blocks.DEADBUSH) {
            drops.add(new ItemStack(state.getBlock(), 1, state.getBlock().getMetaFromState(state)));
        } else {
            // Same method Forge uses when a block is broken; some mods (Tropicraft) override only this one.
            drops.addAll(state.getBlock().getDrops(world, pos, state, 0));
        }
        // Decorative mod plants with several variants in one block often forget damageDropped
        // (GalaxySpace glow plants), so every variant would turn into the first one.
        if (seed.getItem() instanceof ItemBlock && !isTree(state) && !grows(state)
                && !"minecraft".equals(seed.getItem().getRegistryName().getNamespace())) {
            for (ItemStack drop : drops) if (drop.getItem() == seed.getItem()) drop.setItemDamage(seed.getMetadata());
        }
        drops.removeIf(ItemStack::isEmpty);
        return drops;
    }
    public static List<ItemStack> preview(ItemStack seed, IBlockState state, World world) {
        Block block = state.getBlock();
        if (block == Blocks.REEDS) return Collections.singletonList(new ItemStack(Items.REEDS, 2));
        if (block == Blocks.WHEAT) return Arrays.asList(new ItemStack(Items.WHEAT), new ItemStack(Items.WHEAT_SEEDS));
        if (block == Blocks.BEETROOTS) return Arrays.asList(new ItemStack(Items.BEETROOT), new ItemStack(Items.BEETROOT_SEEDS));
        if (block == Blocks.POTATOES) return Arrays.asList(new ItemStack(Items.POTATO), new ItemStack(Items.POISONOUS_POTATO));
        if (block == Blocks.CARROTS) return Collections.singletonList(new ItemStack(Items.CARROT));
        if (block == Blocks.NETHER_WART) return Collections.singletonList(new ItemStack(Items.NETHER_WART));
        if (block == Blocks.COCOA) return Collections.singletonList(new ItemStack(Items.DYE, 3, 3));
        if (block == Blocks.MELON_BLOCK) return Collections.singletonList(new ItemStack(Items.MELON));
        List<ItemStack> result = new ArrayList<>();
        try { result.addAll(harvest(seed, state, world, BlockPos.ORIGIN)); } catch (RuntimeException ignored) {}
        if (result.isEmpty()) {
            try {
                Item item = block.getItemDropped(state, new Random(42), 0);
                if (item != null && item != Items.AIR) result.add(new ItemStack(item, 1, block.damageDropped(state)));
            } catch (RuntimeException ignored) {}
        }
        result.removeIf(ItemStack::isEmpty);
        // Seed drops are random, so make sure the recipe always lists the seed itself.
        if (seed.getItem() instanceof IPlantable && !(seed.getItem() instanceof ItemBlock) && seed.getItem().getHasSubtypes()
                && ItemStack.areItemsEqual(seed, pickSeed(state, world, BlockPos.ORIGIN))
                && result.stream().noneMatch(drop -> ItemStack.areItemsEqual(drop, seed))) {
            ItemStack copy = seed.copy(); copy.setCount(1); result.add(copy);
        }
        return result;
    }
}
