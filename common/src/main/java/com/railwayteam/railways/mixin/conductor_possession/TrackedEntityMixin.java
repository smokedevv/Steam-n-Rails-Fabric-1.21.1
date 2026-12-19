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

package com.railwayteam.railways.mixin.conductor_possession;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChunkMap.TrackedEntity.class, priority = 1200)
public abstract class TrackedEntityMixin {
    @Shadow @Final Entity entity;

    // Keep vanilla visibility and chunk checks, extending only the distance test.
    @ModifyExpressionValue(method = "updatePlayer", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/phys/Vec3;subtract(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 railways$nearestView(Vec3 fromPlayer, ServerPlayer player) {
        if (!ConductorPossessionController.isPossessingConductor(player)) return fromPlayer;
        Vec3 fromCamera = player.getCamera().position().subtract(entity.position());
        return fromCamera.horizontalDistanceSqr() < fromPlayer.horizontalDistanceSqr() ? fromCamera : fromPlayer;
    }
}
