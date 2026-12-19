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

package com.railwayteam.railways.content.fuel.fabric;

import com.railwayteam.railways.content.fuel.LiquidFuelTrainHandler;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class LiquidFuelTrainHandlerImpl {
    public static LiquidFuelTrainHandler.Dose handleFuelDraining(MountedFluidStorageWrapper fuelFluids) {
        var storage = new com.simibubi.create.foundation.transfer.capability.bridge.FluidHandlerStorage(fuelFluids);
        for (var view : storage.nonEmptyViews()) {
            var held = view.getResource();
            int burnTime = LiquidFuelTrainHandler.handleFuelChecking(held);
            if (burnTime <= 0) continue;
            long dose = net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants.BUCKET / 10;
            try (Transaction transaction = Transaction.openOuter()) {
                if (view.extract(held, dose, transaction) != dose) continue;
                transaction.commit();
                var type = LiquidFuelTrainHandler.getType(held.getFluid());
                return new LiquidFuelTrainHandler.Dose(burnTime, type == null ? 1 : type.getSpeedMultiplier(),
                    type == null ? 1 : type.getAccelerationMultiplier());
            }
        }
        return LiquidFuelTrainHandler.Dose.EMPTY;
    }
}
