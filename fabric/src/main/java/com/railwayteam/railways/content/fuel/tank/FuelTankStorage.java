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

package com.railwayteam.railways.content.fuel.tank;

import com.simibubi.create.foundation.transfer.fluid.FluidStack;
import com.simibubi.create.foundation.transfer.fluid.FluidTank;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import java.util.Optional;

// One participant per physical tank, shared by all faces and interfaces. Staging
// immutable replacements lets subsequent transfers see reservations immediately
// while avoiding block updates and sync packets for aborted transactions.
final class FuelTankStorage extends SnapshotParticipant<Optional<FluidStack>> implements SingleSlotStorage<FluidVariant> {
    private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;
    private final FluidTank tank;
    private FluidStack pending;

    FuelTankStorage(FluidTank tank) {
        this.tank = tank;
    }

    private FluidStack contents() {
        return pending == null ? tank.getFluid() : pending;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext tx) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        FluidStack held = contents();
        if (!held.isEmpty() && !resource.equals(getResource())) return 0;
        int mb = (int) Math.min(maxAmount / DROPLETS_PER_MB, tank.getCapacity() - held.getAmount());
        if (mb <= 0) return 0;
        FluidStack next = new FluidStack(resource.getFluid().builtInRegistryHolder(),
            held.getAmount() + mb, resource.getComponents());
        if (!tank.isFluidValid(next)) return 0;
        updateSnapshots(tx);
        pending = next;
        return mb * DROPLETS_PER_MB;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext tx) {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        FluidStack held = contents();
        int mb = (int) Math.min(maxAmount / DROPLETS_PER_MB, held.getAmount());
        if (mb <= 0 || !resource.equals(getResource())) return 0;
        updateSnapshots(tx);
        pending = held.copyWithAmount(held.getAmount() - mb);
        return mb * DROPLETS_PER_MB;
    }

    @Override
    public boolean isResourceBlank() {
        return contents().isEmpty();
    }

    @Override
    public FluidVariant getResource() {
        FluidStack held = contents();
        return held.isEmpty() ? FluidVariant.blank() : FluidVariant.of(held.getFluid(), held.getComponentsPatch());
    }

    @Override
    public long getAmount() {
        return contents().getAmount() * DROPLETS_PER_MB;
    }

    @Override
    public long getCapacity() {
        return tank.getCapacity() * DROPLETS_PER_MB;
    }

    @Override
    protected Optional<FluidStack> createSnapshot() {
        return Optional.ofNullable(pending);
    }

    @Override
    protected void readSnapshot(Optional<FluidStack> snapshot) {
        pending = snapshot.orElse(null);
    }

    @Override
    protected void onFinalCommit() {
        FluidStack committed = pending;
        pending = null;
        tank.setFluid(committed);
    }
}
