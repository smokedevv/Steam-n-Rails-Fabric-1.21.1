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

import com.railwayteam.railways.content.conductor.ConductorEntity;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ChunkTrackingView;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * This mixin makes sure that chunks near cameras are properly sent to the player viewing it, as well as fixing block updates
 * not getting sent to chunks loaded by cameras
 */
@Mixin(value = ChunkMap.class, priority = 1200)
public abstract class ChunkMapMixin {
    @Shadow abstract int getPlayerViewDistance(ServerPlayer player);

    @Shadow private void markChunkPendingToSend(ServerPlayer player, ChunkPos pos) {
        throw new AssertionError();
    }

    @Shadow private static void dropChunk(ServerPlayer player, ChunkPos pos) {
        throw new AssertionError();
    }

    @ModifyExpressionValue(method = "isChunkTracked", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ChunkTrackingView;contains(II)Z"))
    private boolean railways$trackCamera(boolean tracked, ServerPlayer player, int x, int z) {
        return tracked || player.getCamera() instanceof ConductorEntity camera
            && ChunkTrackingView.of(camera.chunkPosition(), getPlayerViewDistance(player)).contains(x, z);
    }

    @Inject(method = "updateChunkTracking", at = @At("TAIL"))
    private void railways$sendCameraChunks(ServerPlayer player, CallbackInfo ci) {
        ChunkTrackingView body = player.getChunkTrackingView();
        if (!(player.getCamera() instanceof ConductorEntity camera)) {
            if (player.getCamera() == player && ConductorEntity.hasRecentlyDismounted(player))
                body.forEach(pos -> markChunkPendingToSend(player, pos));
            return;
        }

        int distance = getPlayerViewDistance(player);
        ChunkTrackingView previous = camera.oldSectionPos == null ? ChunkTrackingView.EMPTY
            : ChunkTrackingView.of(camera.oldSectionPos.chunk(), distance);
        SectionPos center = SectionPos.of(camera);
        if (camera.hasSentChunks() && center.equals(camera.oldSectionPos)) return;
        ChunkTrackingView.difference(previous, ChunkTrackingView.of(center.chunk(), distance),
            pos -> { if (!body.contains(pos)) markChunkPendingToSend(player, pos); },
            pos -> { if (!body.contains(pos)) dropChunk(player, pos); });
        camera.oldSectionPos = center;
        camera.setHasSentChunks(true);
    }
}
