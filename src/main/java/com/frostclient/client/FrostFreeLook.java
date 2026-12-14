package com.frostclient.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;

/**
 * Hold-to-look freelook. Mouse input is redirected into these camera angles
 * while the real player rotation is left unchanged.
 */
public final class FrostFreeLook {
    private static final float LOOK_SPEED = 0.15F;
    private static boolean active;
    private static CameraType previousCameraType = CameraType.FIRST_PERSON;
    private static float cameraYaw;
    private static float cameraPitch;

    private FrostFreeLook() {}

    public static boolean isActive() {
        return active;
    }

    public static float cameraYaw() {
        return cameraYaw;
    }

    public static float cameraPitch() {
        return cameraPitch;
    }

    public static void rotateCamera(double deltaX, double deltaY) {
        cameraYaw += (float) deltaX * LOOK_SPEED;
        cameraPitch = Mth.clamp(cameraPitch + (float) deltaY * LOOK_SPEED, -90.0F, 90.0F);
    }

    public static void tick(Minecraft client, boolean keyDown) {
        if (client.player == null || client.level == null) {
            if (active) {
                active = false;
            }
            return;
        }

        if (keyDown && !active) {
            active = true;
            cameraYaw = client.player.getYRot();
            cameraPitch = client.player.getXRot();
            previousCameraType = client.options.getCameraType();
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!keyDown && active) {
            active = false;
            client.options.setCameraType(previousCameraType);
        }
    }
}
