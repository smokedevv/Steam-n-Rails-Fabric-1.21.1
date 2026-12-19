package com.railwayteam.railways.content.fuel.tank;

import com.google.common.collect.ImmutableMap;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.railwayteam.railways.config.CRConfigs;
import net.neoforged.fml.config.IConfigSpec;
import com.railwayteam.railways.content.fuel.psi.PortableFuelInterfaceBlockEntity;
import com.railwayteam.railways.mixin_interfaces.IContraptionFuel;
import com.railwayteam.railways.registry.fabric.CRBlockEntitiesImpl;
import com.railwayteam.railways.registry.fabric.CRBlocksImpl;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.foundation.transfer.fluid.FluidStack;
import com.simibubi.create.foundation.transfer.fluid.FluidTank;
import com.simibubi.create.foundation.transfer.fluid.IFluidHandler.FluidAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.level.material.Fluids;

public final class FuelTransferChecks {
    public static void run() {
        var tank = new FluidTank(1000);
        var storage = new FuelTankStorage(tank);
        var lava = FluidVariant.of(Fluids.LAVA);
        long bucket = FluidConstants.BUCKET;
        try (var tx = Transaction.openOuter()) {
            if (storage.insert(lava, bucket + 1, tx) != bucket || storage.insert(lava, bucket, tx) != 0
                || !tank.isEmpty() || storage.getAmount() != bucket)
                throw new AssertionError("Fuel capacity double counted");
            tx.commit();
        }
        if (tank.getFluidAmount() != 1000) throw new AssertionError("Incorrect fuel units");
        try (var tx = Transaction.openOuter()) {
            if (storage.extract(lava, 80, tx) != 0 || storage.extract(lava, bucket / 10, tx) != bucket / 10)
                throw new AssertionError("Fuel dose rounded incorrectly");
            try (var nested = tx.openNested()) {
                if (storage.iterator().next().extract(lava, bucket, nested) != bucket * 9 / 10
                    || storage.extract(lava, bucket, nested) != 0)
                    throw new AssertionError("Fuel extracted twice");
            }
            if (storage.getAmount() != bucket * 9 / 10)
                throw new AssertionError("Aborted nested drain lost fuel");
            tx.commit();
        }
        try (var tx = Transaction.openOuter()) {
            storage.extract(lava, bucket, tx);
        }
        if (tank.getFluidAmount() != 900 || storage.getAmount() != bucket * 9 / 10)
            throw new AssertionError("Aborted drain lost fuel");
        System.out.println("FUEL TRANSFER PASS");
        // Server configs normally load after the dedicated initializer.
        var spec = CRConfigs.server().specification;
        boolean needsDefaults = !spec.isLoaded();
        if (needsDefaults) {
            var defaults = CommentedConfig.inMemory();
            spec.correct(defaults);
            spec.acceptConfig(new IConfigSpec.ILoadedConfig() {
                public CommentedConfig config() { return defaults; }
                public void save() {}
            });
        }
        try {
            checkLavaInterface();
        } finally {
            if (needsDefaults) spec.acceptConfig(null);
        }
    }

    private static void checkLavaInterface() {
        var mounted = new FuelTankMountedStorage(16000, FluidStack.EMPTY);
        class TestCarriage extends CarriageContraption implements IContraptionFuel {
            @Override
            public MountedFluidStorageWrapper railways$getFluidFuels() {
                return new MountedFluidStorageWrapper(ImmutableMap.of(BlockPos.ZERO, mounted));
            }
        }
        class TestInterface extends PortableFuelInterfaceBlockEntity {
            int transfers;
            TestInterface() {
                super(CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get(), BlockPos.ZERO,
                    CRBlocksImpl.PORTABLE_FUEL_INTERFACE.getDefaultState());
                transferTimer = ANIMATION + 1;
            }
            @Override protected Integer getTransferTimeout() { return 40; }
            @Override public void onContentTransferred() { transfers++; }
            void disconnect() { invalidateCapability(); }
        }
        var port = new TestInterface();
        var pipe = port.getCreateHandler();
        if (pipe != port.getCreateHandler() || pipe.storage() != port.getFluidStorage(Direction.WEST))
            throw new AssertionError("Pipe handler changed between lookups");
        var lava = new FluidStack(Fluids.LAVA, 1000);
        if (pipe.fill(lava, FluidAction.EXECUTE) != 0) throw new AssertionError("Unconnected port accepted lava");
        port.startTransferringTo(new TestCarriage(), 1);
        if (pipe.getTankCapacity(0) != 16000 || pipe.fill(lava, FluidAction.SIMULATE) != 1000
            || !mounted.getFluid().isEmpty() || port.transfers != 0)
            throw new AssertionError("Unexpected simulated lava transfer");
        if (pipe.fill(lava, FluidAction.EXECUTE) != 1000 || mounted.getFluid().getAmount() != 1000
            || mounted.getFluid().getFluid() != Fluids.LAVA || port.transfers != 1 || !mounted.isDirty())
            throw new AssertionError("Lava did not reach the mounted tank");
        port.disconnect();
        if (pipe.fill(lava, FluidAction.EXECUTE) != 0 || mounted.getFluid().getAmount() != 1000)
            throw new AssertionError("Disconnected port accepted lava");
        System.out.println("LAVA INTERFACE PASS");
    }
}
