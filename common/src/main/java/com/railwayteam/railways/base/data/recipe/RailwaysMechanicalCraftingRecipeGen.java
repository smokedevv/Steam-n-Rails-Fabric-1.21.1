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

package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.base.data.recipe.EnumRecipeList.PalettesRecipeList;
import com.railwayteam.railways.registry.CRPalettes.Styles;
import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import java.util.Map;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public class RailwaysMechanicalCraftingRecipeGen extends RailwaysRecipeProvider {
    PalettesRecipeList BOILERS = new PalettesRecipeList(color -> create(() -> Styles.BOILER.get(color).get())
        .returns(4)
        .setEmiDefault(color.isNetherite())
        .recipe(Styles.SLASHED.get(color).get()));

    PalettesRecipeList BRASS_WRAPPED_BOILERS = new PalettesRecipeList(color -> create(() -> Styles.BRASS_WRAPPED_BOILER.get(color).get())
        .returns(4)
        .setEmiDefault(color.isNetherite())
        .recipe(Styles.BRASS_WRAPPED_SLASHED.get(color).get()));

    PalettesRecipeList COPPER_WRAPPED_BOILERS = new PalettesRecipeList(color -> create(() -> Styles.COPPER_WRAPPED_BOILER.get(color).get())
        .returns(4)
        .setEmiDefault(color.isNetherite())
        .recipe(Styles.COPPER_WRAPPED_SLASHED.get(color).get()));

    PalettesRecipeList IRON_WRAPPED_BOILERS = new PalettesRecipeList(color -> create(() -> Styles.IRON_WRAPPED_BOILER.get(color).get())
        .returns(4)
        .setEmiDefault(color.isNetherite())
        .recipe(Styles.IRON_WRAPPED_SLASHED.get(color).get()));

    protected RailwaysMechanicalCraftingRecipeGen(PackOutput pPackoutput) {
        super(pPackoutput);
    }

    GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
        return new GeneratedRecipeBuilder(result);
    }

    class GeneratedRecipeBuilder {
        private String suffix;
        private Supplier<ItemLike> result;
        private int amount;
        private boolean addToEmiDefaults;

        public GeneratedRecipeBuilder(Supplier<ItemLike> result) {
            this.suffix = "";
            this.result = result;
            this.amount = 1;
        }

        GeneratedRecipeBuilder returns(int amount) {
            this.amount = amount;
            return this;
        }

        GeneratedRecipeBuilder withSuffix(String suffix) {
            this.suffix = suffix;
            return this;
        }

        GeneratedRecipeBuilder setEmiDefault() {
            return setEmiDefault(true);
        }

        GeneratedRecipeBuilder setEmiDefault(boolean addToEmiDefaults) {
            this.addToEmiDefaults = addToEmiDefaults;
            return this;
        }

        private static ResourceLocation clean(ResourceLocation loc) {
            String path = loc.getPath();
            while (path.contains("//"))
                path = path.replaceAll("//", "/");
            return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), path);
        }



        GeneratedRecipe recipe(ItemLike casing) {
            return register(consumer -> {
                ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of(
                    '#', Ingredient.of(casing),
                    'u', Ingredient.of(Items.BUCKET),
                    '/', Ingredient.of(Items.BLAZE_ROD)
                ), List.of("  #  ", " #u# ", "#///#", " #/# ", "  #  "));
                ResourceLocation location = clean(Railways.asResource("mechanical_crafting/" + BuiltInRegistries.ITEM.getKey(result.get()
                        .asItem())
                    .getPath() + suffix));
                if (addToEmiDefaults) {
                    EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(location);
                }
                consumer.accept(location, new MechanicalCraftingRecipe("", CraftingBookCategory.MISC,
                    pattern, new ItemStack(result.get(), amount), false), null);
            });
        }
    }

    public static RailwaysMechanicalCraftingRecipeGen create(PackOutput gen) {
        return new RailwaysMechanicalCraftingRecipeGen(gen);
    }

    @Override
    public @NotNull String getName() {
        return "Steam 'n' Rails Mechanical Crafting Recipes";
    }
}
