/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2024 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.content.conductor;

import com.railwayteam.railways.Railways;
import com.simibubi.create.AllBlocks;
import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;
import java.util.Map;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import java.util.Locale;

public abstract class ConductorCapItem extends ArmorItem {
  private static final Holder<ArmorMaterial> MATERIAL = Registry.registerForHolder(
      BuiltInRegistries.ARMOR_MATERIAL, Railways.asResource("conductor_cap"),
      new ArmorMaterial(Map.of(Type.HELMET, 0), 0, SoundEvents.ARMOR_EQUIP_LEATHER,
          () -> Ingredient.EMPTY, List.of(), 0, 0));

  public final DyeColor color;
  public final ResourceLocation textureId;
  public final String textureStr;

  protected ConductorCapItem(Properties props, DyeColor color) {
    super(MATERIAL, Type.HELMET, props.stacksTo(1));
    this.color  = color;
    String colorName = color.getName().toLowerCase(Locale.ROOT);
    this.textureId = Railways.asResource("textures/entity/caps/%s_conductor_cap.png".formatted(colorName));
    this.textureStr = textureId.toString();
  }

  @ExpectPlatform
  public static ConductorCapItem create(Properties props, DyeColor color) {
    throw new AssertionError();
  }

  static boolean isCasing (Block block) { return block.equals( AllBlocks.ANDESITE_CASING.get()); }
  static boolean isCasing (BlockState state) { return isCasing(state.getBlock()); }
  static boolean isCasing (Level level, BlockPos pos) { return isCasing(level.getBlockState(pos)); }

  @Nonnull
  @Override
  public InteractionResult useOn (UseOnContext ctx) {
    Level level  = ctx.getLevel();
    BlockPos pos = ctx.getClickedPos();
    if (isCasing(level, pos)) {
      if (level.isClientSide)
        return InteractionResult.SUCCESS;
      BlockState casing = level.getBlockState(pos);
      if (!level.removeBlock(pos, false)) return InteractionResult.FAIL;
      if (ConductorEntity.spawn(level, pos, ctx.getItemInHand()) == null) {
        level.setBlockAndUpdate(pos, casing);
        return InteractionResult.FAIL;
      }
      if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
        ctx.getItemInHand().shrink(1);
      return InteractionResult.CONSUME;
    }
    return super.useOn(ctx);
  }

}
