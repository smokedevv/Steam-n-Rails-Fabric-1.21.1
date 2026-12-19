/*
 * Steam 'n' Rails
 * Copyright (c) 2024-2025 The Railways Team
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

package com.railwayteam.railways.multiloader.fluid.fabric;

import com.mojang.serialization.Codec;
import com.railwayteam.railways.annotation.multiloader.ImplClass;
import com.railwayteam.railways.multiloader.fluid.MultiloaderFluidStack;
import com.simibubi.create.foundation.transfer.fluid.crafting.FluidIngredient;
import com.simibubi.create.foundation.transfer.fluid.FluidStack;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
@ImplClass
public class MultiloaderFluidStackImpl extends MultiloaderFluidStack {

    public static Codec<MultiloaderFluidStack> makeCodec() {
        return FluidStack.CODEC.xmap(MultiloaderFluidStackImpl::new, fs -> ((MultiloaderFluidStackImpl) fs).wrapped);
    }

    public static MultiloaderFluidStack makeEmpty() {
        return new MultiloaderFluidStackImpl(FluidStack.EMPTY);
    }

    private final FluidStack wrapped;

    public MultiloaderFluidStackImpl(FluidStack wrapped) {
        this.wrapped = wrapped;
    }

    public MultiloaderFluidStackImpl(FluidVariant type, long amount) {
        this(new FluidStack(type.getFluid().builtInRegistryHolder(),
                Math.toIntExact(amount / (FluidConstants.BUCKET / FluidStack.BUCKET_VOLUME)), type.getComponents()));
    }

    public MultiloaderFluidStackImpl(FluidVariant type, long amount, @Nullable CompoundTag tag) {
        this(type, amount);
        if (tag != null) setTag(tag);
    }

    public MultiloaderFluidStackImpl(StorageView<FluidVariant> view) {
        this(view.getResource(), view.getAmount());
    }

    public MultiloaderFluidStackImpl(ResourceAmount<FluidVariant> resource) {
        this(resource.resource(), resource.amount());
    }

    /**
     * Avoid this constructor when possible, may result in NBT loss
     */
    public MultiloaderFluidStackImpl(Fluid fluid, long amount) {
        this(new FluidStack(fluid, Math.toIntExact(amount)));
    }

    public MultiloaderFluidStackImpl(Fluid fluid, long amount, @Nullable CompoundTag nbt) {
        this(fluid, amount);
        if (nbt != null) setTag(nbt);
    }

    public MultiloaderFluidStackImpl(FluidStack copy, long amount) {
        this(copy.copyWithAmount(Math.toIntExact(amount)));
    }

    public MultiloaderFluidStackImpl(MultiloaderFluidStack copy, long amount) {
        this(((MultiloaderFluidStackImpl) copy).wrapped, amount);
    }

    @Override
    public MultiloaderFluidStack setAmount(long amount) {
        wrapped.setAmount(Math.toIntExact(amount));
        return this;
    }

    public FluidVariant getType() {
        return FluidVariant.of(wrapped.getFluid(), wrapped.getComponentsPatch());
    }

    @Override
    public Fluid getFluid() {
        return wrapped.getFluid();
    }

    @Override
    public long getAmount() {
        return wrapped.getAmount();
    }

    @Override
    public boolean isEmpty() {
        return wrapped.isEmpty();
    }

    @Override
    public boolean isFluidEqual(MultiloaderFluidStack other) {
        return FluidStack.isSameFluidSameComponents(wrapped, ((MultiloaderFluidStackImpl) other).wrapped);
    }

    public boolean isFluidEqual(FluidVariant other) {
        return getType().equals(other);
    }

    public static boolean isFluidEqual(FluidVariant mine, FluidVariant other) {
        return mine.equals(other);
    }

    public boolean canFill(FluidVariant var) {
        return isEmpty() || isFluidEqual(var);
    }

    @Override
    public CompoundTag writeToNBT(HolderLookup.Provider registries, CompoundTag nbt) {
        return nbt.merge((CompoundTag) wrapped.saveOptional(registries));
    }

    public static MultiloaderFluidStack loadFluidStackFromNBT(HolderLookup.Provider registries, CompoundTag tag) {
        return new MultiloaderFluidStackImpl(FluidStack.parseOptional(registries, tag));
    }

    @Override
    public void setTag(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) wrapped.remove(DataComponents.CUSTOM_DATA);
        else wrapped.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public @Nullable CompoundTag getTag() {
        CustomData data = wrapped.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    @Override
    public Component getDisplayName() {
        return wrapped.getHoverName();
    }

    public static MultiloaderFluidStack readFromPacket(RegistryFriendlyByteBuf buffer) {
        return new MultiloaderFluidStackImpl(FluidStack.OPTIONAL_STREAM_CODEC.decode(buffer));
    }

    @Override
    public RegistryFriendlyByteBuf writeToPacket(RegistryFriendlyByteBuf buffer) {
        FluidStack.OPTIONAL_STREAM_CODEC.encode(buffer, wrapped);
        return buffer;
    }

    @Override
    public MultiloaderFluidStack copy() {
        return new MultiloaderFluidStackImpl(wrapped.copy());
    }

    @Override
    public boolean containsFluid(@NotNull MultiloaderFluidStack other) {
        return getAmount() >= other.getAmount() && isFluidEqual(other);
    }

    @Override
    public boolean isFluidStackIdentical(MultiloaderFluidStack other) {
        return FluidStack.matches(wrapped, ((MultiloaderFluidStackImpl) other).wrapped);
    }

    @Override
    public boolean isFluidEqual(@NotNull ItemStack other) {
        var storage = ContainerItemContext.withConstant(other).find(FluidStorage.ITEM);
        if (storage == null) return false;
        for (var view : storage.nonEmptyViews())
            if (getType().equals(view.getResource())) return true;
        return false;
    }

    @Override
    public boolean isLighterThanAir() {
        return FluidVariantAttributes.isLighterThanAir(getType());
    }

    @Override
    public FluidIngredient asFluidIngredient() {
        return FluidIngredient.single(getWrapped());
    }

    public FluidStack getWrapped() {
        return wrapped;
    }

    @Override
    public final int hashCode() {
        return FluidStack.hashFluidAndComponents(wrapped);
    }

    /**
     * Default equality comparison for a FluidStack. Same functionality as isFluidEqual().
     *
     * This is included for use in data structures.
     */
    @Override
    public final boolean equals(Object obj) {
        if (!(obj instanceof MultiloaderFluidStack fs))
            return false;

        return isFluidEqual(fs);
    }

    public static MultiloaderFluidStack create(Fluid fluid, long amount, @Nullable CompoundTag nbt) {
        return new MultiloaderFluidStackImpl(fluid, amount, nbt);
    }
}
