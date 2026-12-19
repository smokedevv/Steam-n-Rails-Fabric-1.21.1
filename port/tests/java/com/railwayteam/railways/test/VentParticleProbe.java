package com.railwayteam.railways.test;

import com.railwayteam.railways.content.conductor.vent.VentBlock;
import com.railwayteam.railways.registry.CRBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.simibubi.create.foundation.item.ItemDescription;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class VentParticleProbe implements ClientModInitializer {
    private boolean checked;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (checked || client.getOverlay() != null) return;
            var models = client.getBlockRenderer().getBlockModelShaper();
            if (models.getBlockModel(CRBlocks.CONDUCTOR_VENT.getDefaultState()) == null) return;
            checked = true;
            var expected = ResourceLocation.fromNamespaceAndPath("railways", "block/copycat_vent_visible");
            for (boolean visible : new boolean[]{false, true}) {
                var state = CRBlocks.CONDUCTOR_VENT.getDefaultState().setValue(VentBlock.CONDUCTOR_VISIBLE, visible);
                var sprite = models.getParticleIcon(state).contents().name();
                if (!expected.equals(sprite))
                    throw new AssertionError("Vent particle " + state + " used " + sprite);
            }
            System.out.println("VENT PARTICLES PASS");
            checkTranslations();
        });
    }

    private static void checkTranslations() {
        List<String> missing = new ArrayList<>();
        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals("railways")) continue;
            String name = item.getDefaultInstance().getDescriptionId();
            String summary = ItemDescription.getTooltipTranslationKey(item) + ".summary";
            if (!I18n.exists(name)) missing.add(name);
            if (!I18n.exists(summary)) missing.add(id + " -> " + summary);
        }
        for (var block : BuiltInRegistries.BLOCK) {
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("railways")
                && !I18n.exists(block.getDescriptionId())) missing.add(block.getDescriptionId());
        }
        for (var entity : BuiltInRegistries.ENTITY_TYPE) {
            if (BuiltInRegistries.ENTITY_TYPE.getKey(entity).getNamespace().equals("railways")
                && !I18n.exists(entity.getDescriptionId())) missing.add(entity.getDescriptionId());
        }
        if (!missing.isEmpty()) throw new AssertionError("Missing names or descriptions " + missing);
        System.out.println("RAILWAYS TRANSLATIONS PASS");
    }
}
