package com.lord.growfaster.blocks;

import com.lord.growfaster.GrowFasterTab;
import com.lord.growfaster.config.ModConfig;
import com.lord.growfaster.tiles.TileGrowthAccelerator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public abstract class BlockGrowthAccelerator extends Block implements ITileEntityProvider {
   protected final double speedMultiplier;
   protected final int radius;
   protected final int rfPerTick;
   protected final int tier;

   public BlockGrowthAccelerator(double speedMultiplier, int radius, int rfPerTick, int tier, String name) {
      super(Material.IRON);
      this.speedMultiplier = speedMultiplier;
      this.radius = radius;
      this.rfPerTick = rfPerTick;
      this.tier = tier;
      this.setTranslationKey(name);
      this.setRegistryName(name);
      this.setHardness(3.0F);
      this.setResistance(15.0F);
      this.setHarvestLevel("pickaxe", 2);
      this.setCreativeTab(GrowFasterTab.INSTANCE);
   }

   public double getSpeedMultiplier() { return this.speedMultiplier; }
   public int getRadius() { return this.radius; }
   public int getRfPerTick() { return this.rfPerTick; }
   public int getTier() { return this.tier; }

   public boolean hasTileEntity(IBlockState state) {
      return true;
   }

   @Nullable
   public TileEntity createTileEntity(World world, IBlockState state) {
      return new TileGrowthAccelerator(this.speedMultiplier, this.radius, this.rfPerTick, this.tier);
   }

   @Nullable
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileGrowthAccelerator(this.speedMultiplier, this.radius, this.rfPerTick, this.tier);
   }

   @Deprecated
   public EnumBlockRenderType getRenderType(IBlockState state) {
      return EnumBlockRenderType.MODEL;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.speed", new Object[0]) + ": " + this.speedMultiplier + "x");
      tooltip.add(
         TextFormatting.GRAY
            + I18n.format("growfaster.tooltip.radius", new Object[0])
            + ": "
            + this.radius
            + " "
            + I18n.format("growfaster.tooltip.blocks", new Object[0])
      );
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.consumes", new Object[0]) + ": " + this.rfPerTick + " FE/t");
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.buffer", new Object[0]) + ": " + ModConfig.rfBuffer + " FE");
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.tier", new Object[0]) + ": " + this.tier);
      if (ModConfig.requireRedstone) {
         tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.requires_redstone", new Object[0]));
      }
   }

   public boolean onBlockActivated(
      World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ
   ) {
      if (!world.isRemote && player.isSneaking()) {
         TileEntity te = world.getTileEntity(pos);
         if (te instanceof TileGrowthAccelerator) {
            TileGrowthAccelerator accelerator = (TileGrowthAccelerator)te;
            player.sendMessage(
               new TextComponentString(
                  TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.energy")
                     + ": "
                     + accelerator.getEnergyStored()
                     + " / "
                     + accelerator.getMaxEnergyStored()
                     + " FE\n"
                     + TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.multiplier")
                     + ": "
                     + this.speedMultiplier
                     + "x\n"
                     + TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.radius")
                     + ": "
                     + this.radius
                     + "\n"
                     + TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.rf_per_tick")
                     + ": "
                     + this.rfPerTick
                     + " FE/t"
               )
            );
            return true;
         }
      }

      return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
   }
}
