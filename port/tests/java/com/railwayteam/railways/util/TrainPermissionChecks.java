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

import java.util.UUID;

public final class TrainPermissionChecks {
    public static void run() {
        UUID owner = UUID.randomUUID();
        UUID visitor = UUID.randomUUID();
        if (TrainPermissions.requiresOperator(false, owner, visitor, false)
            || TrainPermissions.requiresOperator(true, null, visitor, false)
            || TrainPermissions.requiresOperator(true, owner, UUID.fromString(owner.toString()), false)
            || TrainPermissions.requiresOperator(true, owner, visitor, true)
            || !TrainPermissions.requiresOperator(true, owner, visitor, false))
            throw new AssertionError("Unexpected train permission");
        System.out.println("TRAIN PERMISSIONS PASS");
    }
}
