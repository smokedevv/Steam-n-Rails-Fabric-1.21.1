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
import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.graph.TrackGraphLocation;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.content.trains.station.StationEditPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = StationEditPacket.class, remap = false)
public abstract class MixinStationEditPacket implements ILimited {
    private Boolean limitEnabled;
    @Shadow @Final private boolean dropSchedule;
    @Shadow @Final private boolean assemblyMode;
    @Shadow @Final private Boolean tryAssemble;

    @Override
    public void setLimitEnabled(boolean limitEnabled) {
        this.limitEnabled = limitEnabled;
    }

    @Override
    public boolean isLimitEnabled() {
        return Boolean.TRUE.equals(limitEnabled);
    }

    @Shadow @Final @Mutable
    public static StreamCodec<ByteBuf, StationEditPacket> STREAM_CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void railways$extendStationCodec(CallbackInfo ci) {
        var original = STREAM_CODEC;
        STREAM_CODEC = StreamCodec.of((buffer, packet) -> {
            original.encode(buffer, packet);
            Boolean limit = ((MixinStationEditPacket) (Object) packet).limitEnabled;
            buffer.writeBoolean(limit != null);
            if (limit != null)
                buffer.writeBoolean(limit);
        }, buffer -> {
            StationEditPacket packet = original.decode(buffer);
            if (buffer.readBoolean())
                ((ILimited) packet).setLimitEnabled(buffer.readBoolean());
            return packet;
        });
    }

    @Inject(method = "applySettings(Lnet/minecraft/server/level/ServerPlayer;Lcom/simibubi/create/content/trains/station/StationBlockEntity;)V",
        at = @At("HEAD"), cancellable = true)
    private void applyLimit(ServerPlayer player, StationBlockEntity te, CallbackInfo ci) {
        if (limitEnabled == null && (dropSchedule || assemblyMode || Boolean.FALSE.equals(tryAssemble))) {
            GlobalStation station = te.getStation();
            if (station != null && !TrainPermissions.canModify(player, station.getPresentTrain())) {
                ci.cancel();
                return;
            }
        }
        if (limitEnabled != null) {
            ci.cancel();
            GlobalStation station = te.getStation();
            TrackGraphLocation graphLocation = te.edgePoint.determineGraphLocation();
            if (station != null && graphLocation != null) {
                ((ILimited) station).setLimitEnabled(limitEnabled);
                Create.RAILWAYS.sync.pointAdded(graphLocation.graph, station);
                Create.RAILWAYS.markTracksDirty();
            }
        }
    }
}
