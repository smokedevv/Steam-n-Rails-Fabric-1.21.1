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

package com.railwayteam.railways.fabric.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.switches.TrainHUDSwitchExtension;
import com.simibubi.create.content.trains.TrainHUD;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrainHUD.class, remap = false)
public class TrainHUDMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"))
    private static void renderOverlayHook(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        float partialTicks = delta.getGameTimeDeltaPartialTick(false);
        TrainHUDSwitchExtension.renderOverlay(graphics, partialTicks, graphics.guiWidth(), graphics.guiHeight());
    }

    // Create renders after vanilla chat on Fabric. Chat has already written to
    // the depth buffer, hiding the prompt text but leaving the backing visible.
    @ModifyExpressionValue(method = "renderOverlay", at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/animation/LerpedFloat;getValue(F)F", ordinal = 1))
    private static float railways$drawStationPrompt(float size, GuiGraphics graphics, DeltaTracker delta) {
        if (TrainHUD.currentPrompt == null || size <= 1) return 0;
        Font font = Minecraft.getInstance().font;
        int limit = Math.max(1, Math.min(graphics.guiWidth() - 36, 300));
        var lines = font.split(TrainHUD.currentPrompt, limit);
        if (lines.isEmpty()) return 0;
        int step = font.lineHeight + 2;
        int count = Math.min(lines.size(), Math.max(1, (graphics.guiHeight() - 82) / step));
        int width = 0;
        for (int i = 0; i < count; i++)
            width = Math.max(width, font.width(lines.get(i)));
        int height = 16 + step * (count - 1);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        try {
            // The origin is the left edge of the 182-pixel throttle bar.
            pose.translate(91, -36 - height, 500);
            railways$drawPanel(graphics, width + 16, height);
            pose.translate(0, 0, 1);
            for (int i = 0; i < count; i++) {
                var line = lines.get(i);
                graphics.drawString(font, line, -font.width(line) / 2, 4 + i * step, 0xFF544D45, TrainHUD.currentPromptShadow);
            }
        } finally {
            pose.popPose();
        }
        // Suppress the original single-line panel, including its oversized UVs.
        return 0;
    }

    @Unique
    private static void railways$drawPanel(GuiGraphics graphics, int width, int height) {
        int left = -width / 2;
        var panel = AllGuiTextures.TRAIN_PROMPT;
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.scale(1, height / (float) panel.getHeight(), 1);
            AllGuiTextures.TRAIN_PROMPT_L.render(graphics, left - 3, 0);
            AllGuiTextures.TRAIN_PROMPT_R.render(graphics, left + width, 0);
            graphics.blit(panel.location, left, 0, width, panel.getHeight(), (float) panel.getStartX(),
                (float) panel.getStartY(), panel.getWidth(), panel.getHeight(), 256, 256);
        } finally {
            pose.popPose();
        }
    }
}
