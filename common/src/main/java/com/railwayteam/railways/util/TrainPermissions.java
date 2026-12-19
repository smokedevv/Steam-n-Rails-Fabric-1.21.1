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

package com.railwayteam.railways.util;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.conductor.IConductorHoldingFakePlayer;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class TrainPermissions {
    private TrainPermissions() {}

    public static boolean canModify(@Nullable Player player, @Nullable Train train) {
        if (!(player instanceof ServerPlayer sender) || train == null)
            return true;
        return !requiresOperator(CRConfigs.server().protectOwnedTrains.get(), train.owner,
            sender.getUUID(), sender instanceof IConductorHoldingFakePlayer)
            || sender.server.getPlayerList().isOp(sender.getGameProfile());
    }

    static boolean requiresOperator(boolean enabled, @Nullable UUID owner, UUID player, boolean conductor) {
        return enabled && owner != null && !owner.equals(player) && !conductor;
    }

    public static boolean canInteractWithPassenger(Player player, Entity passenger) {
        if (!(passenger.getRootVehicle() instanceof CarriageContraptionEntity entity)
            || entity.getCarriage() == null)
            return true;
        return canModify(player, entity.getCarriage().train);
    }
}
