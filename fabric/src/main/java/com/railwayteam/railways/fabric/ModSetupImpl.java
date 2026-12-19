package com.railwayteam.railways.fabric;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRCreativeModeTabs;

public class ModSetupImpl {
    private static final java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab>,
        com.simibubi.create.foundation.registry.DeferredHolder<net.minecraft.world.item.CreativeModeTab, net.minecraft.world.item.CreativeModeTab>> TABS = new java.util.HashMap<>();

    public static com.simibubi.create.foundation.registry.DeferredHolder<net.minecraft.world.item.CreativeModeTab, net.minecraft.world.item.CreativeModeTab> tab(net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab> key) {
        return TABS.computeIfAbsent(key, com.simibubi.create.foundation.registry.DeferredHolder::create);
    }

    public static void useBaseTab() {
        Railways.registrate().setCreativeTab(tab(CRCreativeModeTabs.getBaseTabKey()));
    }

    public static void useTracksTab() {
        Railways.registrate().setCreativeTab(tab(CRCreativeModeTabs.getTracksTabKey()));
    }

    public static void usePalettesTab() {
        Railways.registrate().setCreativeTab(tab(CRCreativeModeTabs.getPalettesTabKey()));
    }
}
