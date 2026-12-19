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

package com.railwayteam.railways.config;

import net.createmod.catnip.config.ConfigBase;

@SuppressWarnings("unused")
public class CRealism extends ConfigBase {
    public final ConfigBool realisticTrains = b(false, "realisticTrains", Comments.realisticTrains);
    public final ConfigBool realisticFuelTanks = b(true, "realisticFuelTanks", Comments.realisticFuelTanks);
    public final ConfigInt solidFuelConsumptionMultiplier = i(1, 1, Integer.MAX_VALUE, "solidFuelConsumptionMultiplier",
        "Divide burn time per solid fuel item by this number, down to one tick. Liquid fuel is unaffected.");
    public final ConfigFloat narrowGaugeSpeedMultiplier = f(1, 0.01f, 10, "narrowGaugeSpeedMultiplier",
        "Multiplier for straight and turning speeds on narrow gauge track.");
    public final ConfigFloat standardGaugeSpeedMultiplier = f(1, 0.01f, 10, "standardGaugeSpeedMultiplier",
        "Multiplier for straight and turning speeds on standard gauge track.");
    public final ConfigFloat wideGaugeSpeedMultiplier = f(1, 0.01f, 10, "wideGaugeSpeedMultiplier",
        "Multiplier for straight and turning speeds on wide gauge track.");

    @Override
    public String getName() {
            return "realism";
    }

    private static class Comments {
        static String realisticTrains = "Make trains require fuel to run (either from fuel tanks or solid fuels in chests/barrels)";
        static String realisticFuelTanks = "Make fuel tanks only accept proper liquid fuels (so water etc can't go into them)";
    }
}
