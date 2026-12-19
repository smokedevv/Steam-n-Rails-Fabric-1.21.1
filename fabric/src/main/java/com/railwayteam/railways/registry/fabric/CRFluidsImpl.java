/*
 * Steam 'n' Rails
 * Copyright (c) 2025 The Railways Team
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

package com.railwayteam.railways.registry.fabric;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.annotation.multiloader.ImplClass;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.foundation.client.extensions.IClientFluidTypeExtensions;
import com.simibubi.create.foundation.transfer.fluid.FluidStack;
import com.simibubi.create.foundation.transfer.fluid.FluidType;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;
import java.util.function.Consumer;

@ImplClass
public class CRFluidsImpl {
    public static FluidEntry<VirtualFluid> registerPaint() {
        return Railways.registrate().virtualFluid("paint", (properties, still, flow) -> new FluidType(properties) {
            @Override
            public Component getDescription(FluidStack stack) {
                return Component.translatable(color(stack).map(PalettesColor::getPaintNameId)
                    .orElse("fluid.railways.paint"));
            }

            @Override
            @Environment(EnvType.CLIENT)
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new PaintTextures());
            }
        }, VirtualFluid::createSource, VirtualFluid::createFlowing).lang("Paint").register();
    }

    private static Optional<PalettesColor> color(FluidStack stack) {
        return PaintFluid.getColor(stack.getComponents().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag());
    }

    @Environment(EnvType.CLIENT)
    public static void initRendering() {
        // Registrate installs PaintTextures through FluidType.initializeClient.
    }

    @Environment(EnvType.CLIENT)
    private static class PaintTextures implements IClientFluidTypeExtensions {
        private ResourceLocation texture(String kind, PalettesColor color) {
            return Railways.asResource("fluid/paint_" + kind + "/" + color.getSerializedName());
        }

        @Override public ResourceLocation getStillTexture() { return texture("still", PalettesColor.NETHERITE); }
        @Override public ResourceLocation getFlowingTexture() { return texture("flow", PalettesColor.NETHERITE); }
        @Override public ResourceLocation getStillTexture(FluidStack stack) {
            return texture("still", color(stack).orElse(PalettesColor.NETHERITE));
        }
        @Override public ResourceLocation getFlowingTexture(FluidStack stack) {
            return texture("flow", color(stack).orElse(PalettesColor.NETHERITE));
        }
    }
}
