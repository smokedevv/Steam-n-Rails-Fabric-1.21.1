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

package com.railwayteam.railways.mixin;

import com.railwayteam.railways.util.TrainPermissions;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.schedule.ScheduleItemEntityInteraction;
import com.simibubi.create.foundation.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.minecraft.world.InteractionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ScheduleItemEntityInteraction.class, remap = false)
public abstract class MixinScheduleItemEntityInteraction {
    @Inject(method = "interactWithConductor", at = @At("HEAD"), cancellable = true)
    private static void railways$protectSchedule(EntityInteractSpecific event, CallbackInfo ci) {
        var target = event.getTarget();
        if (target == null || TrainPermissions.canInteractWithPassenger(event.getEntity(), target)
            || !(target.getRootVehicle() instanceof CarriageContraptionEntity entity)
            || !(entity.getContraption() instanceof CarriageContraption carriage))
            return;
        Integer index = carriage.getSeatMapping().get(target.getUUID());
        if (index != null && index >= 0 && index < carriage.getSeats().size()
            && carriage.conductorSeats.containsKey(carriage.getSeats().get(index))) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
            ci.cancel();
        }
    }
}
