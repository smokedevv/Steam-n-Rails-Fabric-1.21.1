/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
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

package com.railwayteam.railways.fabric.mixin.client;

import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRItems;
import com.simibubi.create.compat.recipeViewer.category.SpoutCategory;
import com.simibubi.create.compat.recipeViewer.IngredientAccess;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.Consumer;

import static com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider.Ingredients.palettesPaint;

@Mixin(value = SpoutCategory.class, remap = false)
abstract class SpoutCategoryMixin {
    @Inject(method = "consumeRecipes", at = @At("RETURN"))
    private static void railways$addPitchers(Consumer<RecipeHolder<FillingRecipe>> consumer,
                                              IngredientAccess ingredients, CallbackInfo ci) {
        for (PalettesColor color : PalettesColor.values()) {
            if (color.isNetherite()) continue;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("railways", "filling/paint_pitcher/" + color.getSerializedName());
            FillingRecipe recipe = new StandardProcessingRecipe.Builder<>(FillingRecipe::new, id)
                .withItemIngredients(Ingredient.of(CRItems.EMPTY_PAINT_PITCHER))
                .withFluidIngredients(palettesPaint(color, PaintPitcherItem.FLUID_PER_LEVEL * PaintPitcherItem.MAX_LEVELS))
                .withSingleItemOutput(CRItems.PAINT_PITCHERS.get(color).get().copyAsFilledStack(CRItems.EMPTY_PAINT_PITCHER.asStack(), PaintPitcherItem.MAX_LEVELS))
                .build();
            consumer.accept(new RecipeHolder<>(id, recipe));
        }
    }
}
