package com.railwayteam.railways.content.custom_tracks.generic_crossing;

import com.railwayteam.railways.registry.CRBlockEntities;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public final class CrossingDropChecks {
    public static void run() {
        var block = CRBlocks.GENERIC_CROSSING.get();
        var state = block.defaultBlockState();
        if (!block.getRequiredItems(state, null).isInvalid()
            || !block.getDrops(state, new LootParams.Builder(null)).isEmpty())
            throw new AssertionError("Missing crossing data should not generate items");

        for (var material : List.of(TrackMaterial.ANDESITE, CRTrackMaterials.WIDE_GAUGE_ANDESITE)) {
            var crossing = new GenericCrossingBlockEntity(CRBlockEntities.GENERIC_CROSSING.get(), BlockPos.ZERO, state) {
                @Override
                public TrackMaterial getSecondary() {
                    return material;
                }
            };
            var required = block.getRequiredItems(state, crossing).getRequiredItems();
            var params = new LootParams.Builder(null).withParameter(LootContextParams.BLOCK_ENTITY, crossing);
            var drops = block.getDrops(state, params);
            var expected = material == TrackMaterial.ANDESITE
                ? List.of(material.asStack(2))
                : List.of(TrackMaterial.ANDESITE.asStack(), material.asStack());
            if (drops.size() != expected.size() || required.size() != expected.size())
                throw new AssertionError("Unexpected crossing stack count");
            for (int i = 0; i < expected.size(); i++) {
                if (required.get(i).usage != ItemUseType.CONSUME
                    || !ItemStack.matches(expected.get(i), required.get(i).stack)
                    || !ItemStack.matches(expected.get(i), drops.get(i)))
                    throw new AssertionError("Crossing cost and refund do not match");
            }
        }
        System.out.println("CROSSING DROPS PASS");
    }
}
