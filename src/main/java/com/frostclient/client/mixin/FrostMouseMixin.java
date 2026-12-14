package com.frostclient.client.mixin;

import com.frostclient.client.FrostFreeLook;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Routes mouse movement to the detached camera while freelook is held. */
@Mixin(MouseHandler.class)
public abstract class FrostMouseMixin {
    @Redirect(
        method = "turnPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
        )
    )
    private void frostclient$redirectPlayerLook(LocalPlayer player, double deltaX, double deltaY) {
        if (FrostFreeLook.isActive()) {
            FrostFreeLook.rotateCamera(deltaX, deltaY);
        } else {
            player.turn(deltaX, deltaY);
        }
    }
}
