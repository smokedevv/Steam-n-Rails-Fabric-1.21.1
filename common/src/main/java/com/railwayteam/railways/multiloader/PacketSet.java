/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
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

package com.railwayteam.railways.multiloader;

import com.railwayteam.railways.registry.CRPackets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import dev.architectury.injectables.annotations.ExpectPlatform;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Manages sending and receiving registered packets.
 * <pre>
 *     C2S -> Client-to-Server
 *     S2C -> Server-to-Client
 * </pre>
 */
public abstract class PacketSet {
	public final String id;
	public final int version;

	public final ResourceLocation c2sPacket;
	public final ResourceLocation s2cPacket;

	private final List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets;
	private final Object2IntMap<Class<? extends S2CPacket>> s2cTypes;
	private final List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets;
	private final Object2IntMap<Class<? extends C2SPacket>> c2sTypes;

	protected PacketSet(String id, int version,
						List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets,
						Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
						List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets,
						Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
		this.id = id;
		this.version = version;

		this.s2cPackets = s2cPackets;
		this.s2cTypes = s2cTypes;

		this.c2sPackets = c2sPackets;
		this.c2sTypes = c2sTypes;

		c2sPacket = ResourceLocation.fromNamespaceAndPath(id, "c2s");
		s2cPacket = ResourceLocation.fromNamespaceAndPath(id, "s2c");
	}

	/**
	 * Send the given C2S packet to the server.
	 */
	@Environment(EnvType.CLIENT)
	public abstract void send(C2SPacket packet);

	/**
	 * Send one of Create's packets to the server.
	 */
	@Environment(EnvType.CLIENT)
	public abstract void send(CustomPacketPayload packet);

	/**
	 * Send the given S2C packet to the given player.
	 */
	public void sendTo(ServerPlayer player, S2CPacket packet) {
		sendTo(PlayerSelection.of(player), packet);
	}

	/**
	 * Send the given Create packet to the given player.
	 */
	public abstract void sendTo(ServerPlayer player, CustomPacketPayload packet);

	/**
	 * Send the given S2C packet to the given players.
	 */
	public abstract void sendTo(PlayerSelection selection, S2CPacket packet);

	/**
	 * Send the given Create packet to the given players.
	 */
	public abstract void sendTo(PlayerSelection selection, CustomPacketPayload packet);

	@Environment(EnvType.CLIENT)
	public abstract void registerS2CListener();
	public abstract void registerC2SListener();

	protected C2SPacket decodeC2S(RegistryFriendlyByteBuf buffer) {
		return c2sPackets.get(buffer.readVarInt()).apply(buffer);
	}

	protected S2CPacket decodeS2C(RegistryFriendlyByteBuf buffer) {
		return s2cPackets.get(buffer.readVarInt()).apply(buffer);
	}

	protected void encodeC2S(RegistryFriendlyByteBuf buffer, C2SPacket packet) {
		int index = c2sTypes.getOrDefault(packet.getClass(), -1);
		if (index < 0) throw new IllegalArgumentException("Unregistered C2S packet " + packet);
		buffer.writeVarInt(index);
		packet.write(buffer);
	}

	protected void encodeS2C(RegistryFriendlyByteBuf buffer, S2CPacket packet) {
		int index = s2cTypes.getOrDefault(packet.getClass(), -1);
		if (index < 0) throw new IllegalArgumentException("Unregistered S2C packet " + packet);
		buffer.writeVarInt(index);
		packet.write(buffer);
	}

	@ExpectPlatform
	@Internal
	public static PacketSet create(String id, int version,
								   List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets,
								   Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
								   List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets,
								   Object2IntMap<Class<? extends C2SPacket>> c2sTypes) {
		throw new AssertionError();
	}

	/**
	 * Start building a new PacketSet. Starts with a version sync packet.
	 */
	public static Builder builder(String id, int version) {
		return new Builder(id, version).s2c(CheckVersionPacket.class, CheckVersionPacket::new);
	}

	/**
	 * Send the player a packet with the current network version. If they do not match, the player will disconnect.
	 */
	public void onPlayerJoin(ServerPlayer player) {
		sendTo(player, new CheckVersionPacket(version));
	}

	public record CheckVersionPacket(int serverVersion) implements S2CPacket {
		public CheckVersionPacket(RegistryFriendlyByteBuf buf) {
			this(buf.readVarInt());
		}

		@Override
		public void write(RegistryFriendlyByteBuf buffer) {
			buffer.writeVarInt(serverVersion);
		}

		@Override
		public void handle(Minecraft mc) {
			if (CRPackets.PACKETS.version == serverVersion)
				return;
			Component error = Component.translatable("railways.network.version_mismatch");
			mc.getConnection().getConnection().disconnect(error);
		}
	}

	public static class Builder {
		public final String id;
		public final int version;

		private final List<Function<RegistryFriendlyByteBuf, S2CPacket>> s2cPackets = new ArrayList<>();
		private final Object2IntMap<Class<? extends S2CPacket>> s2cTypes = new Object2IntOpenHashMap<>();
		private final List<Function<RegistryFriendlyByteBuf, C2SPacket>> c2sPackets = new ArrayList<>();
		private final Object2IntMap<Class<? extends C2SPacket>> c2sTypes = new Object2IntOpenHashMap<>();

		protected Builder(String id, int version) {
			this.id = id;
			this.version = version;
		}

		public Builder s2c(Class<? extends S2CPacket> clazz, Function<RegistryFriendlyByteBuf, S2CPacket> factory) {
			s2cPackets.add(factory);
			s2cTypes.put(clazz, s2cPackets.indexOf(factory));
			return this;
		}

		public Builder c2s(Class<? extends C2SPacket> clazz, Function<RegistryFriendlyByteBuf, C2SPacket> factory) {
			c2sPackets.add(factory);
			c2sTypes.put(clazz, c2sPackets.indexOf(factory));
			return this;
		}

		public PacketSet build() {
			return create(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
		}
	}
}
