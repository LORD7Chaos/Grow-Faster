package com.lord.growfaster.blocks;

import com.lord.growfaster.GrowFasterTab;
import com.lord.growfaster.config.ModConfig;
import com.lord.growfaster.tiles.TileCreativeGenerator;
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

public class BlockCreativeGenerator extends Block implements ITileEntityProvider {
   public BlockCreativeGenerator() {
      super(Material.IRON);
      this.setTranslationKey("creative_generator");
      this.setRegistryName("creative_generator");
      this.setHardness(5.0F);
      this.setResistance(2000.0F);
      this.setHarvestLevel("pickaxe", 3);
      this.setCreativeTab(GrowFasterTab.INSTANCE);
   }

   public boolean hasTileEntity(IBlockState state) {
      return true;
   }

   @Nullable
   public TileEntity createTileEntity(World world, IBlockState state) {
      return new TileCreativeGenerator();
   }

   @Nullable
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileCreativeGenerator();
   }

   @Deprecated
   public EnumBlockRenderType getRenderType(IBlockState state) {
      return EnumBlockRenderType.MODEL;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.creative_generator", new Object[0]));
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.generates", new Object[0]) + ": " + ModConfig.creativeGeneratorRF + " RF/t");
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.buffer", new Object[0]) + ": " + ModConfig.creativeGeneratorBuffer + " RF");
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.infinite", new Object[0]));
      tooltip.add(TextFormatting.GRAY + I18n.format("growfaster.tooltip.no_fuel", new Object[0]));
   }

   public boolean onBlockActivated(
      World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ
   ) {
      if (!world.isRemote && player.isSneaking()) {
         TileEntity te = world.getTileEntity(pos);
         if (te instanceof TileCreativeGenerator) {
            TileCreativeGenerator generator = (TileCreativeGenerator)te;
            player.sendMessage(
               new TextComponentString(
                  TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.energy_stored")
                     + ": "
                     + generator.getEnergyStored()
                     + " / "
                     + generator.getMaxEnergyStored()
                     + " RF\n"
                     + TextFormatting.GRAY
                     + net.minecraft.util.text.translation.I18n.translateToLocal("growfaster.info.generation_rate")
                     + ": "
                     + generator.getRfPerTick()
                     + " RF/t"
               )
            );
            return true;
         }
      }

      return super.onBlockActivated(world, pos, state, player, hand, facing, hitX, hitY, hitZ);
   }
}
