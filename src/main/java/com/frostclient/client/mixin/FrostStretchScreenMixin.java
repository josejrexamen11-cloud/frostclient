package com.frostclient.client.mixin;

import com.frostclient.client.FrostClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies a true 4:3 stretched projection to the 3D world while leaving the
 * Minecraft window and 2D HUD at their native resolution.
 */
@Mixin(GameRenderer.class)
public abstract class FrostStretchScreenMixin {
    private static final float TARGET_ASPECT_RATIO = 4.0F / 3.0F;

    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void frostclient$stretchProjection(float fov,
            CallbackInfoReturnable<Matrix4f> cir) {
        if (!FrostClient.isModuleEnabled(8)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getWindow() == null) {
            return;
        }

        int screenWidth = minecraft.getWindow().getWidth();
        int screenHeight = minecraft.getWindow().getHeight();
        if (screenWidth <= 0 || screenHeight <= 0) {
            return;
        }

        float screenAspectRatio = (float) screenWidth / (float) screenHeight;
        if (screenAspectRatio <= TARGET_ASPECT_RATIO) {
            return;
        }

        // Force the 3D projection to 4:3, then let it fill the native-width
        // viewport. This stretches models horizontally instead of widening FOV.
        float stretchFactor = screenAspectRatio / TARGET_ASPECT_RATIO;
        Matrix4f stretched = new Matrix4f(cir.getReturnValue());
        stretched.m00(stretched.m00() * stretchFactor);
        cir.setReturnValue(stretched);
    }
}
