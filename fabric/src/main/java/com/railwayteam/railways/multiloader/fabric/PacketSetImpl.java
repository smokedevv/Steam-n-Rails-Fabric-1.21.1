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

package com.railwayteam.railways.multiloader.fabric;

import com.railwayteam.railways.multiloader.C2SPacket;
import com.railwayteam.railways.multiloader.PacketSet;
import com.railwayteam.railways.multiloader.PlayerSelection;
import com.railwayteam.railways.multiloader.S2CPacket;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.List;
import java.util.function.Function;

public class PacketSetImpl extends PacketSet {
	private record Payload<T>(Type<Payload<T>> type, T packet) implements CustomPacketPayload {}

	private final CustomPacketPayload.Type<Payload<C2SPacket>> serverbound;
	private final CustomPacketPayload.Type<Payload<S2CPacket>> clientbound;

	protected PacketSetImpl(String id, int version,
							List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets,
							Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
							List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets,
							Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
		super(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
		serverbound = new CustomPacketPayload.Type<>(c2sPacket);
		clientbound = new CustomPacketPayload.Type<>(s2cPacket);
	}

	@Override
	public void registerC2SListener() {
		// Fabric requires both codecs during common initialization, before client receivers.
		PayloadTypeRegistry.playC2S().register(serverbound, StreamCodec.of(
			(buf, payload) -> encodeC2S(buf, payload.packet()),
			buf -> new Payload<>(serverbound, decodeC2S(buf))));
		PayloadTypeRegistry.playS2C().register(clientbound, StreamCodec.of(
			(buf, payload) -> encodeS2C(buf, payload.packet()),
			buf -> new Payload<>(clientbound, decodeS2C(buf))));
		ServerPlayNetworking.registerGlobalReceiver(serverbound,
			(payload, context) -> payload.packet().handle(context.player()));
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void registerS2CListener() {
		ClientPlayNetworking.registerGlobalReceiver(clientbound,
			(payload, context) -> payload.packet().handle(context.client()));
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void send(C2SPacket packet) {
		send(new Payload<>(serverbound, packet));
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void send(CustomPacketPayload packet) {
		ClientPlayNetworking.send(packet);
	}

	@Override
	public void sendTo(PlayerSelection selection, S2CPacket packet) {
		selection.accept(new Payload<>(clientbound, packet));
	}

	@Override
	public void sendTo(ServerPlayer player, CustomPacketPayload packet) {
		ServerPlayNetworking.send(player, packet);
	}

	@Override
	public void sendTo(PlayerSelection selection, CustomPacketPayload packet) {
		selection.accept(packet);
	}

	@Internal
	public static PacketSet create(String id, int version,
								   List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets,
								   Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
								   List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets,
								   Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
		return new PacketSetImpl(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
	}
}
