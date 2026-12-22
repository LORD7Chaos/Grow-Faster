package com.lord.growfaster.integration.jei;

import com.lord.growfaster.gui.GuiAgriculturalSimulator;
import com.lord.growfaster.init.ModBlocks;
import com.lord.growfaster.tiles.SimulatedCrop;
import com.lord.growfaster.tiles.SimulatorSoil;
import mezz.jei.api.*;
import mezz.jei.api.gui.*;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemBlock;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import java.util.*;

@JEIPlugin
public final class SimulatorJeiPlugin implements IModPlugin {
    private static final String UID = "growfaster:agricultural_simulator";
    @Override public void registerCategories(IRecipeCategoryRegistration registry) {
        registry.addRecipeCategories(new Category(registry.getJeiHelpers().getGuiHelper()));
    }
    @Override public void register(IModRegistry registry) {
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.AGRICULTURAL_SIMULATOR), UID);
        registry.addRecipeClickArea(GuiAgriculturalSimulator.class, GuiAgriculturalSimulator.ARROW_X,
                GuiAgriculturalSimulator.ARROW_Y, GuiAgriculturalSimulator.ARROW_W, GuiAgriculturalSimulator.ARROW_H, UID);
        List<Recipe> recipes = new ArrayList<>();
        Collection<ItemStack> all = registry.getIngredientRegistry().getAllIngredients(VanillaTypes.ITEM);
        List<ItemStack> soils = new ArrayList<>();
        for (ItemStack stack : all) if (SimulatorSoil.isSoil(stack)) soils.add(stack);
        ItemStack universal = new ItemStack(ModBlocks.UNIVERSAL_FARMLAND);
        if (SimulatorSoil.isSoil(universal) && soils.stream().noneMatch(stack -> ItemStack.areItemsEqual(stack, universal))) soils.add(universal);
        for (ItemStack stack : all) {
            try {
                IBlockState state = SimulatedCrop.resolve(stack, Minecraft.getMinecraft().world, BlockPos.ORIGIN);
                if (state == null) continue;
                if (stack.getItem() instanceof ItemBlock && !listedPlantBlock(stack)) continue;
                List<ItemStack> outputs = SimulatedCrop.preview(stack, state, Minecraft.getMinecraft().world);
                if (outputs.isEmpty()) continue;
                List<ItemStack> validSoils = new ArrayList<>();
                for (ItemStack soil : soils) {
                    if (SimulatorSoil.supports(state, soil, Minecraft.getMinecraft().world, BlockPos.ORIGIN)) {
                        ItemStack copy = soil.copy(); copy.setCount(1); validSoils.add(copy);
                    }
                }
                if (!validSoils.isEmpty()) recipes.add(new Recipe(stack, validSoils, outputs));
            } catch (RuntimeException | LinkageError ignored) {}
        }
        registry.addRecipes(recipes, UID);
    }
    private static boolean listedPlantBlock(ItemStack stack) {
        if (stack.getItem().getRegistryName() != null && "minecraft".equals(stack.getItem().getRegistryName().getNamespace())) return true;
        NonNullList<ItemStack> variants = NonNullList.create();
        stack.getItem().getSubItems(CreativeTabs.SEARCH, variants);
        for (ItemStack variant : variants) if (ItemStack.areItemsEqual(stack, variant)) return true;
        return false;
    }
    private static final class Recipe implements IRecipeWrapper {
        private final ItemStack crop;
        private final List<ItemStack> soils, outputs;
        private Recipe(ItemStack crop, List<ItemStack> soils, List<ItemStack> outputs) {
            this.crop = crop.copy(); this.crop.setCount(1);
            this.soils = new ArrayList<>(soils);
            this.outputs = new ArrayList<>(outputs.subList(0, Math.min(12, outputs.size())));
        }
        @Override public void getIngredients(IIngredients ingredients) {
            ingredients.setInputLists(VanillaTypes.ITEM, Arrays.asList(Collections.singletonList(crop), soils));
            ingredients.setOutputs(VanillaTypes.ITEM, outputs);
        }
    }
    private static final class Category implements IRecipeCategory<Recipe> {
        private final IDrawable background;
        private static final ResourceLocation ARROW = new ResourceLocation("growfaster", "textures/gui/progress.png");
        private Category(IGuiHelper helper) { background = helper.createBlankDrawable(156, 77); }
        @Override public String getUid() { return UID; }
        @Override public String getTitle() { return I18n.format("growfaster.simulator.title"); }
        @Override public String getModName() { return "Grow Faster"; }
        @Override public IDrawable getBackground() { return background; }
        private static void slot(int x, int y) {
            Gui.drawRect(x,y,x+18,y+18,0xff555555);
            Gui.drawRect(x+1,y+1,x+18,y+18,0xffffffff);
            Gui.drawRect(x+1,y+1,x+17,y+17,0xff8b8b8b);
        }
        @Override public void drawExtras(Minecraft mc) {
            slot(6,12);
            slot(6,40);
            for(int i=0;i<12;i++) slot(81+i%4*18,9+i/4*18);
            GlStateManager.color(1F,1F,1F,1F);
            mc.getTextureManager().bindTexture(ARROW);
            Gui.drawModalRectWithCustomSizedTexture(39,28,0,0,24,16,48,16);
            int fill = (int) ((System.nanoTime() / 1000000L % 2000L + 2000L) % 2000L * 24L / 1800L);
            fill = Math.min(24, fill);
            if (fill > 0) Gui.drawModalRectWithCustomSizedTexture(39,28,24,0,fill,16,48,16);
        }
        @Override public void setRecipe(IRecipeLayout layout, Recipe recipe, IIngredients ingredients) {
            IGuiItemStackGroup items = layout.getItemStacks();
            items.init(0,true,6,12);
            items.init(1,true,6,40);
            for(int i=0;i<12;i++) items.init(i+2,false,81+i%4*18,9+i/4*18);
            items.set(0, recipe.crop);
            items.set(1, recipe.soils);
            for (int i = 0; i < recipe.outputs.size(); i++) items.set(i + 2, recipe.outputs.get(i));
        }
    }
}
