package com.frostclient.client.mixin;

import com.frostclient.client.FrostFreeLook;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Supplies the freelook angles before vanilla calculates the third-person orbit. */
@Mixin(Camera.class)
public abstract class FrostCameraMixin {
    @Redirect(
        method = "setup",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getYRot(F)F"
        )
    )
    private float frostclient$useFreelookYaw(Entity entity, float partialTick) {
        return FrostFreeLook.isActive()
            ? FrostFreeLook.cameraYaw()
            : entity.getYRot(partialTick);
    }

    @Redirect(
        method = "setup",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;getXRot(F)F"
        )
    )
    private float frostclient$useFreelookPitch(Entity entity, float partialTick) {
        return FrostFreeLook.isActive()
            ? FrostFreeLook.cameraPitch()
            : entity.getXRot(partialTick);
    }
}
