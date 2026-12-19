package com.railwayteam.railways.fabric;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.railwayteam.railways.Railways;
import com.simibubi.create.foundation.model.loader.ObjModel;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

final class RailwayObjModels {
    static void register() {
        PreparableModelLoadingPlugin.register(RailwayObjModels::load, (models, plugin) ->
            plugin.resolveModel().register(context -> {
                JsonObject json = models.get(context.id());
                return json == null ? null : new ObjModel.Unbaked(context.id(), json);
            }));
    }

    private static CompletableFuture<Map<ResourceLocation, JsonObject>> load(ResourceManager resources, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            Map<ResourceLocation, JsonObject> models = new HashMap<>();
            resources.listResources("models", id -> id.getNamespace().equals(Railways.MOD_ID)
                && id.getPath().endsWith(".json")).forEach((id, resource) -> {
                try (var reader = resource.openAsReader()) {
                    var json = JsonParser.parseReader(reader).getAsJsonObject();
                    if (!json.has("loader") || !json.get("loader").isJsonPrimitive()) return;
                    String loader = json.get("loader").getAsString();
                    if (!loader.equals("forge:obj") && !loader.equals("neoforge:obj")) return;
                    String path = id.getPath();
                    models.put(Railways.asResource(path.substring(7, path.length() - 5)), json);
                } catch (IOException | RuntimeException error) {
                    Railways.LOGGER.error("Cannot read model {}", id, error);
                }
            });
            return models;
        }, executor);
    }
}
