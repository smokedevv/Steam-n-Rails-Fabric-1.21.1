/*
 * Steam 'n' Rails
 * Copyright (c) 2026 The Railways Team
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

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm.RestorationTarget;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

// earlier priority to bypass OPAC protections, which freak out about there being no entity associated with the relocation
@Mixin(value = TrainRelocationPacket.class, priority = 500)
public class TrainRelocationPacketMixin {
    @Shadow @Final
    UUID trainId;

    @Shadow @Final
    BlockPos pos;

    @Shadow @Final private BezierTrackPointLocation hoveredBezier;

    @Shadow @Final private boolean direction;

    @Shadow @Final
    Vec3 lookAngle;

    @WrapOperation(method = "handle(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithEntity(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean unrestrictRange(ServerPlayer sender, Entity entity, double distance, Operation<Boolean> original) {
        if (sender.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get())
            return true;

        return original.call(sender, entity, distance);
    }

    @Inject(method = "handle(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void relocateShadowTrain(ServerPlayer sender, CallbackInfo ci) {
        RestorationTarget target = new RestorationTarget(sender.level(), pos, hoveredBezier, direction, lookAngle);
        ShadowRealm.handleTrainRelocationPacket(sender, trainId, target, ci);
    }
}
