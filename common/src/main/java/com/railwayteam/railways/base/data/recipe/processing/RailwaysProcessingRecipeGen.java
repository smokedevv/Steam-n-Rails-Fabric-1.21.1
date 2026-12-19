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

package com.railwayteam.railways.base.data.recipe.processing;

import com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public abstract class RailwaysProcessingRecipeGen extends RailwaysRecipeProvider {

    public static DataProvider registerAll(PackOutput output) {
        List<RailwaysProcessingRecipeGen> generators = new ArrayList<>();
        generators.add(new RailwaysMixingRecipeGen(output));
        generators.add(new RailwaysItemApplicationRecipeGen(output));

        return new DataProvider() {

            @Override
            public @NotNull String getName() {
                return "Railways' Processing Recipes";
            }

            @Override
            public @NotNull CompletableFuture<?> run(@NotNull CachedOutput dc) {
                return CompletableFuture.allOf(generators.stream()
                    .map(gen -> gen.run(dc))
                    .toArray(CompletableFuture[]::new));
            }
        };
    }

    public RailwaysProcessingRecipeGen(PackOutput generator) {
        super(generator);
    }

    protected abstract ProcessingRecipeBuilder<?, ?, ?> builder(ResourceLocation id);

    protected GeneratedRecipe createWithDeferredId(Supplier<ResourceLocation> name,
            UnaryOperator<ProcessingRecipeBuilder<?, ?, ?>> transform) {
        return register(output -> transform.apply(builder(name.get())).build(output));
    }

    @Override
    public @NotNull String getName() {
        return "Railways processing recipes " + getRecipeType().getId();
    }

    protected abstract IRecipeTypeInfo getRecipeType();
}
