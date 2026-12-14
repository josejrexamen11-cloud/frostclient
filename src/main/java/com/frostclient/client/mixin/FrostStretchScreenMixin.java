package com.frostclient.client.mixin;

import com.frostclient.client.FrostClient;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Widens the rendered game view without changing the window or HUD layout.
 * The module is opt-in and leaves vanilla projection untouched when disabled.
 */
@Mixin(GameRenderer.class)
public abstract class FrostStretchScreenMixin {
    private static final float FROST_STRETCH_FACTOR = 0.80F;

    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void frostclient$stretchProjection(float fov,
            CallbackInfoReturnable<Matrix4f> cir) {
        if (!FrostClient.isModuleEnabled(8)) {
            return;
        }

        Matrix4f stretched = new Matrix4f(cir.getReturnValue());
        stretched.m00(stretched.m00() * FROST_STRETCH_FACTOR);
        cir.setReturnValue(stretched);
    }
}
