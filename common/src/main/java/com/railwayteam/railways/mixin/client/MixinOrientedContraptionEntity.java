package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.custom_bogeys.special.monobogey.AbstractMonoBogeyBlock;
import com.railwayteam.railways.mixin.AccessorCarriageBogey;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = OrientedContraptionEntity.class, remap = false)
public abstract class MixinOrientedContraptionEntity {
    // Both the fallback renderer and Flywheel transform the body here. Bogeys use their own poses.
    @ModifyArg(method = "applyLocalTransforms", at = @At(value = "INVOKE",
        target = "Ldev/engine_room/flywheel/lib/transform/PoseTransformStack;rotateZDegrees(F)Ldev/engine_room/flywheel/lib/transform/Rotate;"),
        index = 0)
    private float railways$levelHangingMonorailCar(float pitch) {
        if (pitch == 0 || !((Object) this instanceof CarriageContraptionEntity entity)
            || !CRConfigs.client().levelHangingMonorailCars.get())
            return pitch;

        Carriage carriage = entity.getCarriage();
        // A second suspension point would detach visually if the body pivoted around the first.
        if (carriage == null || carriage.isOnTwoBogeys())
            return pitch;

        CarriageBogey bogey = carriage.leadingBogey();
        return bogey != null && bogey.isUpsideDown()
            && ((AccessorCarriageBogey) bogey).getType() instanceof AbstractMonoBogeyBlock<?> ? 0 : pitch;
    }
}
