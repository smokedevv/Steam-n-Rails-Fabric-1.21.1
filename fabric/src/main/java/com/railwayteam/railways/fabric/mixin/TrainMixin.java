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

package com.railwayteam.railways.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Train.class)
public class TrainMixin {
    @ModifyExpressionValue(method = "burnFuel", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/foundation/transfer/item/IItemHandlerModifiable;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack railways$filterFuel(ItemStack stack) {
        return stack.is(CRTags.AllItemTags.NOT_TRAIN_FUEL.tag) ? ItemStack.EMPTY : stack;
    }

    @ModifyExpressionValue(method = "burnFuel", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getBurnTime(Lnet/minecraft/world/item/crafting/RecipeType;)I"))
    private int railways$scaleSolidFuel(int ticks) {
        if (ticks <= 0) return ticks;
        return Math.ceilDiv(ticks, CRConfigs.server().realism.solidFuelConsumptionMultiplier.get());
    }
}
