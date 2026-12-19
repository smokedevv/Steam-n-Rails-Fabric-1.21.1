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

package com.railwayteam.railways.fabric;

import com.mojang.brigadier.CommandDispatcher;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.RailwaysClient;
import com.railwayteam.railways.content.conductor.fabric.ConductorCapItemRenderer;
import com.railwayteam.railways.fabric.events.ClientEventsFabric;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.content.trains.track.TrackBlockItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class RailwaysClientImpl implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		RailwayObjModels.register();
		RailwaysClient.init();
		BuiltInRegistries.ITEM.forEach(item -> {
			var id = BuiltInRegistries.ITEM.getKey(item);
			if (!Railways.MOD_ID.equals(id.getNamespace())) return;
			String group = descriptionGroup(id.getPath(), item instanceof TrackBlockItem);
			if (group != null) ItemDescription.useKey(item, "railways.description." + group);
		});
		ClientEventsFabric.init();
		ConductorCapItemRenderer.register();
	}

	// Share functional descriptions across colours and track materials.
	private static String descriptionGroup(String path, boolean track) {
		if (path.startsWith("track_incomplete_") || path.endsWith("_incomplete_conductor_cap")) return "assembly";
		if (path.equals("track_monorail")) return "monorail";
		if (track && !path.equals("track_phantom")) {
			if (path.endsWith("_wide")) return "wide";
			if (path.endsWith("_narrow")) return "narrow";
			return "track";
		}
		if (path.equals("empty_paint_pitcher")) return "empty_pitcher";
		if (path.equals("paint_brush") || path.endsWith("_paint_pitcher")) return "painting";
		if (path.contains("hazard_stripes_")) return "hazard";
		if (path.endsWith("_wrapped_locometal")) return "wrapped";
		if (path.endsWith("_locometal_door")) return "door";
		if (path.endsWith("locometal_trapdoor")) return "trapdoor";
		if (path.endsWith("locometal_flywheel")) return "flywheel";
		if (path.endsWith("locometal_end_ladder") || path.endsWith("locometal_rung_ladder")) return "ladder";
		if (path.equals("smokestack_diesel")) return "diesel";
		return null;
	}

	@SuppressWarnings({"unchecked", "rawtypes"}) // jank!
	public static void registerClientCommands(Consumer<CommandDispatcher<SharedSuggestionProvider>> consumer) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			CommandDispatcher<SharedSuggestionProvider> casted = (CommandDispatcher) dispatcher;
			consumer.accept(casted);
		});
	}

	public static void registerModelLayer(ModelLayerLocation layer, Supplier<LayerDefinition> definition) {
		EntityModelLayerRegistry.registerModelLayer(layer, definition::get);
	}

	public static void registerBuiltinPack(String id, String name) {
		ModContainer mod = FabricLoader.getInstance().getModContainer(Railways.MOD_ID).orElseThrow();
		ResourceManagerHelper.registerBuiltinResourcePack(Railways.asResource(id), mod, Component.literal(name), ResourcePackActivationType.NORMAL);
	}
}
