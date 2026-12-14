package com.frostclient.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class FrostClient implements ClientModInitializer {
    private static final String MOD_ID = "frostclient";
    static boolean hudEnabled = true;
    static boolean sprintEnabled = false;
    static boolean zoomEnabled = false;
    static int hudX = 8;
    static int hudY = 8;
    private static KeyMapping.Category CATEGORY;
    private static KeyMapping toggleHud;
    private static KeyMapping toggleSprint;
    private static KeyMapping toggleZoom;
    private static KeyMapping editHud;
    private static long lastLeftClick;
    private static long lastRightClick;
    private static int leftCps;
    private static int rightCps;
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

    @Override
    public void onInitializeClient() {
        CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "general"));
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.toggle_hud", GLFW.GLFW_KEY_H, CATEGORY));
        toggleSprint = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.toggle_sprint", GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
        toggleZoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.zoom", GLFW.GLFW_KEY_C, CATEGORY));
        editHud = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.edit_hud", GLFW.GLFW_KEY_UNKNOWN, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.consumeClick()) hudEnabled = !hudEnabled;
            while (toggleSprint.consumeClick()) sprintEnabled = !sprintEnabled;
            while (toggleZoom.consumeClick()) zoomEnabled = !zoomEnabled;
            while (editHud.consumeClick()) client.setScreen(new FrostHudScreen());
            if (client.player != null && sprintEnabled && client.player.forwardSpeed > 0.0F) {
                client.player.setSprinting(true);
            }
            if (client.player != null && zoomEnabled) client.options.fov().set(30);
            else client.options.fov().set(70);
            updateClicks(client);
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "overlay"),
                (graphics, tickCounter) -> renderHud(graphics));
    }

    static void drawHud(GuiGraphics graphics, boolean preview) {
        Minecraft client = Minecraft.getInstance();
        int x = hudX;
        int y = hudY;
        graphics.fill(x - 4, y - 4, x + 126, y + 62, 0xB8101726);
        graphics.fill(x - 4, y - 4, x + 126, y - 2, 0xFF55CFFF);
        graphics.drawString(client.font, "FROST CLIENT", x, y, 0xFF79D9FF, false);
        graphics.drawString(client.font, "FPS: " + (client.getFps()), x, y + 13, 0xFFFFFFFF, false);
        graphics.drawString(client.font, "CPS: " + leftCps + " | " + rightCps, x, y + 25, 0xFFFFFFFF, false);
        graphics.drawString(client.font, "Sprint: " + (sprintEnabled ? "ON" : "OFF"), x, y + 37,
                sprintEnabled ? 0xFF70E6A2 : 0xFFB8C4D8, false);
        graphics.drawString(client.font, preview ? "DRAG TO MOVE" : "H HUD | C Zoom", x, y + 49, 0xFF9DB4CC, false);
    }

    private static void updateClicks(Minecraft client) {
        if (client.getWindow() == null) return;
        long window = client.getWindow().handle();
        boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (left && !wasLeftDown) { leftCps++; lastLeftClick = now; }
        if (right && !wasRightDown) { rightCps++; lastRightClick = now; }
        wasLeftDown = left;
        wasRightDown = right;
        if (now - lastLeftClick > 1000) leftCps = 0;
        if (now - lastRightClick > 1000) rightCps = 0;
    }

    private static void renderHud(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!hudEnabled || client.options.hideGui || client.player == null) return;
        drawHud(graphics, false);
    }
}
