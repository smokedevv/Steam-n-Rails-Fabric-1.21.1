package com.railwayteam.railways.test;

import com.railwayteam.railways.content.handcar.HandcarBlock;
import com.railwayteam.railways.content.coupling.coupler.TrackCoupler;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.mixin_interfaces.IOccupiedCouplers;
import com.railwayteam.railways.content.fuel.LiquidFuelType;
import com.simibubi.create.content.trains.entity.*;
import com.simibubi.create.content.trains.graph.*;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.fabricmc.api.DedicatedServerModInitializer;
import com.railwayteam.railways.registry.CRItems;
import com.railwayteam.railways.content.conductor.remote_lens.ResetRemoteLensRecipe;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.railwayteam.railways.mixin_interfaces.ILimited;
import com.simibubi.create.content.trains.station.StationEditPacket;
import io.netty.buffer.Unpooled;
import io.netty.buffer.ByteBufUtil;
import net.minecraft.core.BlockPos;
import com.railwayteam.railways.content.schedule.RedstoneLinkInstruction;
import com.simibubi.create.content.trains.schedule.destination.ScheduleInstruction;
import net.minecraft.world.item.Items;
import java.util.*;

public class RailwaysProbe implements DedicatedServerModInitializer {
    @Override
    public void onInitializeServer() {
        checkHandcars();
        com.railwayteam.railways.content.custom_tracks.generic_crossing.CrossingDropChecks.run();
        checkFuel();
        com.railwayteam.railways.content.fuel.tank.FuelTransferChecks.run();
        checkLens();
        checkStationPackets();
        checkSchedule();
        com.railwayteam.railways.util.TrainPermissionChecks.run();
        System.out.println("RAILWAYS SMOKE PASS");
    }

    private static void checkHandcars() {
        for (var material : List.of(TrackMaterial.ANDESITE, CRTrackMaterials.NARROW_GAUGE_ANDESITE, CRTrackMaterials.WIDE_GAUGE_ANDESITE)) {
            if (!HandcarBlock.supportsTrack(material.trackType)) throw new AssertionError(material.id);
            var up = new Vec3(0,1,0);
            var a = new TrackNode(new TrackNodeLocation(0,0,0).in(Level.OVERWORLD), 1, up);
            var b = new TrackNode(new TrackNodeLocation(16,0,0).in(Level.OVERWORLD), 2, up);
            var e = new TrackEdge(a,b,null,material);
            var front = new TravellingPoint(a,b,e,9,false);
            var rear = new TravellingPoint(a,b,e,7,false);
            var bogey = new CarriageBogey(CRBlocks.HANDCAR.get(),false,null,front,rear);
            var graph = new TrackGraph();
            graph.addNode(a);
            graph.addNode(b);
            graph.putConnection(a, b, e);
            graph.putConnection(b, a, new TrackEdge(b, a, null, material));
            var train = new Train(UUID.randomUUID(), UUID.randomUUID(), graph,
                List.of(new Carriage(bogey, null, 0)), new ArrayList<>(), true, 0);
            ((IHandcarTrain) train).railways$setHandcar(true);
            train.collectInitiallyOccupiedSignalBlocks();
            var ids=((IOccupiedCouplers) train).railways$getOccupiedCouplers();
            ids.add(UUID.randomUUID());
            train.collectInitiallyOccupiedSignalBlocks();
            if (!ids.isEmpty()) throw new AssertionError("Stale couplers");
            var coupler = UUID.randomUUID();
            var marker = new TrackCoupler();
            marker.setId(coupler);
            if (train.frontSignalListener().test(0d, Pair.of(marker, Couple.create(a, b))) || !ids.contains(coupler))
                throw new AssertionError("Front listener missed a coupler");
            if (train.backSignalListener().test(0d, Pair.of(marker, Couple.create(a, b))) || ids.contains(coupler))
                throw new AssertionError("Rear listener did not release a coupler");
            train.frontSignalListener().test(0d, Pair.of(marker, Couple.create(a, b)));
            train.fuelTicks = 300;
            var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            var palette = new DimensionPalette();
            var tag = train.write(palette, registries);
            tag.putFloat("RailwaysFuelSpeed", 1.25f);
            tag.putFloat("RailwaysFuelAcceleration", 0.8f);
            var restored = Train.read(tag, registries, Map.of(graph.id, graph), palette);
            var saved = restored.write(palette, registries);
            if (!train.id.equals(restored.id) || !train.owner.equals(restored.owner)
                || !((IHandcarTrain) restored).railways$isHandcar()
                || !((IOccupiedCouplers) restored).railways$getOccupiedCouplers().contains(coupler)
                || restored.carriages.getFirst().getLeadingPoint().edge.getTrackMaterial() != material
                || saved.getFloat("RailwaysFuelSpeed") != 1.25f || saved.getFloat("RailwaysFuelAcceleration") != 0.8f)
                throw new AssertionError("Train data did not survive save and restore");
            System.out.println("HANDCAR PASS " + material.id);
        }
    }

    private static void checkFuel() {
        var config = new com.google.gson.JsonObject();
        var fluids = new com.google.gson.JsonArray();
        fluids.add("minecraft:lava");
        fluids.add("#minecraft:water");
        fluids.add("invalid id");
        config.add("fluids", fluids);
        config.addProperty("speed_multiplier",1.5f);
        config.addProperty("acceleration_multiplier",0.75f);
        var fuel=LiquidFuelType.fromJson(config);
        if (fuel.getSpeedMultiplier() != 1.5f || fuel.getAccelerationMultiplier() != 0.75f
            || fuel.getFluids().size() != 1 || fuel.getFluidTags().size() != 1
            || fuel.getFluids().getFirst().get() != net.minecraft.world.level.material.Fluids.LAVA
            || !fuel.getFluidTags().getFirst().get().equals(net.minecraft.tags.FluidTags.WATER))
            throw new AssertionError("Fuel selectors or multipliers changed");
        config.addProperty("speed_multiplier", 0);
        config.addProperty("acceleration_multiplier", 11);
        fuel = LiquidFuelType.fromJson(config);
        if (fuel.getSpeedMultiplier() != 1 || fuel.getAccelerationMultiplier() != 1)
            throw new AssertionError("Invalid fuel multipliers accepted");
        System.out.println("FUEL CONFIG PASS");
    }

    private static void checkSchedule() {
        var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        for (int slots = 0; slots <= 2; slots++) {
            var instruction = new RedstoneLinkInstruction();
            instruction.getData().putInt("Power", 9);
            if (slots > 0) instruction.setItem(0, new ItemStack(Items.DIAMOND));
            if (slots > 1) instruction.setItem(1, new ItemStack(Items.REDSTONE));
            var copy = ScheduleInstruction.fromTag(registries, instruction.write(registries));
            if (!(copy instanceof RedstoneLinkInstruction) || copy.getData().getInt("Power") != 9
                || !ItemStack.matches(copy.getItem(0), instruction.getItem(0))
                || !ItemStack.matches(copy.getItem(1), instruction.getItem(1)))
                throw new AssertionError("Redstone Link lost its settings or frequency");
        }
        System.out.println("REDSTONE SCHEDULE PASS");
    }

    private static void checkStationPackets() {
        var pos = new BlockPos(-21, 75, 982);
        for (Boolean limit : new Boolean[]{null, false, true}) {
            var packet = StationEditPacket.configure(pos, false, "Київ", null);
            if (limit != null) ((ILimited) packet).setLimitEnabled(limit);
            var buffer = Unpooled.buffer();
            try {
                StationEditPacket.STREAM_CODEC.encode(buffer, packet);
                byte[] original = ByteBufUtil.getBytes(buffer);
                var decoded = StationEditPacket.STREAM_CODEC.decode(buffer);
                if (buffer.isReadable() || ((ILimited) decoded).isLimitEnabled() != Boolean.TRUE.equals(limit))
                    throw new AssertionError("Incorrect station limit " + limit);
                StationEditPacket.STREAM_CODEC.encode(buffer.clear(), decoded);
                if (!Arrays.equals(original, ByteBufUtil.getBytes(buffer)))
                    throw new AssertionError("Station fields changed during round trip");
            } finally {
                buffer.release();
            }
        }
        System.out.println("STATION PACKET PASS");
    }

    private static void checkLens() {
        var recipe = new ResetRemoteLensRecipe(CraftingBookCategory.MISC);
        ItemStack lens = CRItems.REMOTE_LENS.asStack();
        var name = Component.literal("Lens test");
        lens.set(DataComponents.CUSTOM_NAME, name);
        var unbound = CraftingInput.of(1, 1, List.of(lens.copy()));
        if (recipe.matches(unbound, null)) throw new AssertionError("Unbound lens accepted");
        UUID id = UUID.randomUUID();
        CustomData.update(DataComponents.CUSTOM_DATA, lens, tag -> {
            tag.putUUID("SelectedConductor", id);
            tag.putInt("Unrelated", 42);
        });
        var input = CraftingInput.of(2, 2, List.of(ItemStack.EMPTY, lens, ItemStack.EMPTY, ItemStack.EMPTY));
        if (!recipe.matches(input, null)) throw new AssertionError("Bound lens rejected");
        if (recipe.matches(CraftingInput.of(2, 1, List.of(lens, lens.copy())), null))
            throw new AssertionError("Two input slots accepted");
        var result = recipe.assemble(input, null);
        var data = result.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!CRItems.REMOTE_LENS.isIn(result) || result.getCount() != 1
            || !name.equals(result.get(DataComponents.CUSTOM_NAME))
            || data.contains("SelectedConductor") || data.getInt("Unrelated") != 42
            || !id.equals(lens.get(DataComponents.CUSTOM_DATA).copyTag().getUUID("SelectedConductor")))
            throw new AssertionError("Reset changed unrelated data or modified input");
        System.out.println("REMOTE LENS PASS");
    }
}
