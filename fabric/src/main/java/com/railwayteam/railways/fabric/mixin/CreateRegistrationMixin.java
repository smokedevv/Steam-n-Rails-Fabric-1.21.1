package com.railwayteam.railways.fabric.mixin;

import com.railwayteam.railways.fabric.RailwaysImpl;
import com.simibubi.create.Create;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Create.class, remap = false)
public abstract class CreateRegistrationMixin {
    @Inject(method = "onInitialize", at = @At("RETURN"))
    private void railways$afterCreateRegistration(CallbackInfo ci) {
        RailwaysImpl.afterCreateRegistration();
    }
}
