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

package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.Railways;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import com.google.common.collect.MapMaker;
import java.util.concurrent.ConcurrentMap;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BasinRecipe.class)
public class MixinBasingRecipe {
    // Recipe objects are replaced on datapack reload. Weak identity keys avoid retaining old recipes.
    @Unique
    private static final ConcurrentMap<Recipe<?>, Boolean> railways$ownRecipes = new MapMaker().weakKeys().makeMap();

    @WrapOperation(
        method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;Z)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/Ingredient;test(Lnet/minecraft/world/item/ItemStack;)Z"
        )
    )
    private static boolean fixDyeWastingRecipe(Ingredient instance, ItemStack stack, Operation<Boolean> original, BasinBlockEntity basin, Recipe<?> recipe, boolean test) {
        if (!original.call(instance, stack))
            return false;

        // Create passes a bare Recipe in 1.21. Only resolve its holder for matching
        // inputs that would otherwise be consumed to reproduce the same item.
        var level = basin.getLevel();
        if (level == null || !ItemStack.isSameItem(stack, recipe.getResultItem(level.registryAccess())))
            return true;
        return !railways$ownRecipes.computeIfAbsent(recipe, candidate ->
            level.getRecipeManager().getRecipes().stream()
                .anyMatch(holder -> holder.value() == candidate && Railways.MOD_ID.equals(holder.id().getNamespace())));
    }
}
