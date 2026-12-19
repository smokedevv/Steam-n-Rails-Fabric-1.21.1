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

package com.railwayteam.railways.content.fuel.psi;

import com.railwayteam.railways.content.fuel.tank.FuelTankMountedStorage;
import com.railwayteam.railways.mixin_interfaces.IContraptionFuel;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import com.simibubi.create.foundation.transfer.capability.bridge.StorageFluidHandler;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;

public class PortableFuelInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity implements SidedStorageBlockEntity {

    protected final InterfaceFluidHandler capability;
    private final StorageFluidHandler createHandler;

    public StorageFluidHandler getCreateHandler() {
        return createHandler;
    }

    public PortableFuelInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        capability = createEmptyHandler();
        createHandler = new StorageFluidHandler(capability);
    }

    @Override
    public void startTransferringTo(Contraption contraption, float distance) {
        MountedFluidStorageWrapper fuels = ((IContraptionFuel) contraption).railways$getFluidFuels();
        capability.setWrapped(fuels == null ? Storage.empty() : new CombinedStorage<>(fuels.storages.values().stream()
            .filter(FuelTankMountedStorage.class::isInstance)
            .map(FuelTankMountedStorage.class::cast)
            .map(FuelTankMountedStorage::storage)
            .toList()));
        super.startTransferringTo(contraption, distance);
    }

    @Override
    protected void invalidateCapability() {
        capability.setWrapped(Storage.empty());
    }

    @Override
    protected void stopTransferring() {
        capability.setWrapped(Storage.empty());
        super.stopTransferring();
    }

    private InterfaceFluidHandler createEmptyHandler() {
        return new InterfaceFluidHandler(Storage.empty());
    }

    @Override
    public Storage<FluidVariant> getFluidStorage(@Nullable Direction face) {
        return capability;
    }

    boolean isConnected() {
        int timeUnit = getTransferTimeout();
        return transferTimer >= ANIMATION && transferTimer <= timeUnit + ANIMATION;
    }

    public class InterfaceFluidHandler implements Storage<FluidVariant> {
        private Storage<FluidVariant> wrapped;

        public InterfaceFluidHandler(Storage<FluidVariant> wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (!isConnected())
                return 0;
            long fill = wrapped.insert(resource, maxAmount, transaction);
            if (fill > 0)
                transaction.addOuterCloseCallback(result -> { if (result.wasCommitted()) keepAlive(); });
            return fill;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
            if (!canTransfer())
                return 0;
            long drain = wrapped.extract(resource, maxAmount, transaction);
            if (drain != 0)
                transaction.addOuterCloseCallback(result -> { if (result.wasCommitted()) keepAlive(); });
            return drain;
        }

        @Override
        public Iterator<StorageView<FluidVariant>> iterator() {
            return com.google.common.collect.Iterators.transform(wrapped.iterator(), view -> new StorageView<FluidVariant>() {
                public FluidVariant getResource() { return view.getResource(); }
                public long getAmount() { return view.getAmount(); }
                public long getCapacity() { return view.getCapacity(); }
                public boolean isResourceBlank() { return view.isResourceBlank(); }
                public long extract(FluidVariant resource, long max, TransactionContext tx) {
                    if (!canTransfer()) return 0;
                    long drained = view.extract(resource, max, tx);
                    if (drained > 0) tx.addOuterCloseCallback(result -> { if (result.wasCommitted()) keepAlive(); });
                    return drained;
                }
            });
        }

        public void keepAlive() {
            onContentTransferred();
        }

        private void setWrapped(Storage<FluidVariant> wrapped) {
            this.wrapped = wrapped;
        }
    }
}