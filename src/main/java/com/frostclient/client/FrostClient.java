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
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();

        // Center module panel: deliberately text-only, with no client logo.
        int panelW = 164;
        int panelH = 92;
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2 - 10;
        fillPanel(graphics, panelX, panelY, panelW, panelH);
        graphics.drawCenteredString(client.font, "FROST CLIENT", width / 2, panelY + 12, 0xFFEAF7FF);
        drawButton(graphics, panelX + 10, panelY + 52, 24, 22, "H");
        drawButton(graphics, panelX + 39, panelY + 52, 86, 22, "MODS");
        drawButton(graphics, panelX + 130, panelY + 52, 24, 22, "C");

        // Compact right-side player panel.
        int rightW = 104;
        int rightX = width - rightW - 4;
        int rightY = height / 2 - 28;
        graphics.fill(rightX, rightY, rightX + rightW, rightY + 52, 0x990A111B);
        graphics.fill(rightX, rightY, rightX + 2, rightY + 52, 0xFF55D8FF);
        graphics.drawString(client.font, "Frost Client", rightX + 7, rightY + 5, 0xFF55D8FF, false);
        String playerName = client.player == null ? "Player" : client.player.getName().getString();
        graphics.drawString(client.font, playerName, rightX + 7, rightY + 20, 0xFFFFFFFF, false);
        graphics.drawString(client.font, preview ? "HUD PREVIEW" : (sprintEnabled ? "Sprint: ON" : "Sprint: OFF"),
                rightX + 7, rightY + 34, 0xFFB8C8D8, false);

        // Keystrokes and mouse buttons, anchored to the bottom-left.
        int keyX = 8;
        int keyY = height - 98;
        drawKey(graphics, keyX + 26, keyY, 24, 22, "W", 0x88303B4B);
        drawKey(graphics, keyX, keyY + 24, 24, 22, "A", 0x88303B4B);
        drawKey(graphics, keyX + 26, keyY + 24, 24, 22, "S", 0x88303B4B);
        drawKey(graphics, keyX + 52, keyY + 24, 24, 22, "D", 0x88303B4B);
        drawKey(graphics, keyX, keyY + 48, 37, 22, "LMB", 0x88303B4B);
        drawKey(graphics, keyX + 39, keyY + 48, 37, 22, "RMB", 0x88303B4B);
        graphics.drawString(client.font, leftCps + " CPS", keyX, keyY + 74, 0xFFDDEBFA, false);
        graphics.drawString(client.font, rightCps + " CPS", keyX + 42, keyY + 74, 0xFFDDEBFA, false);

        // Small utility tabs in the lower-left corner.
        graphics.fill(8, height - 25, 30, height - 4, 0x990A111B);
        graphics.fill(33, height - 25, 55, height - 4, 0x990A111B);
        graphics.drawCenteredString(client.font, "?", 19, height - 20, 0xFFEAF7FF);
        graphics.drawCenteredString(client.font, "O", 44, height - 20, 0xFFEAF7FF);
    }

    private static void fillPanel(GuiGraphics graphics, int x, int y, int w, int h) {
        graphics.fill(x, y, x + w, y + h, 0x55202A3A);
        graphics.fill(x, y, x + w, y + 1, 0xAA8D7BFF);
        graphics.fill(x, y + h - 1, x + w, y + h, 0xAA8D7BFF);
        graphics.fill(x, y, x + 1, y + h, 0xAA8D7BFF);
        graphics.fill(x + w - 1, y, x + w, y + h, 0xAA8D7BFF);
    }

    private static void drawButton(GuiGraphics graphics, int x, int y, int w, int h, String label) {
        graphics.fill(x, y, x + w, y + h, 0x88303B4B);
        graphics.fill(x, y, x + w, y + 1, 0xAA7E91A8);
        graphics.fill(x, y + h - 1, x + w, y + h, 0xAA7E91A8);
        graphics.fill(x, y, x + 1, y + h, 0xAA7E91A8);
        graphics.fill(x + w - 1, y, x + w, y + h, 0xAA7E91A8);
        graphics.drawCenteredString(Minecraft.getInstance().font, label, x + w / 2, y + 7, 0xFFEAF7FF);
    }

    private static void drawKey(GuiGraphics graphics, int x, int y, int w, int h, String label, int background) {
        graphics.fill(x, y, x + w, y + h, background);
        graphics.fill(x, y, x + w, y + 1, 0x667F91A5);
        graphics.fill(x, y + h - 1, x + w, y + h, 0x667F91A5);
        graphics.drawCenteredString(Minecraft.getInstance().font, label, x + w / 2, y + 7, 0xFFFFFFFF);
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
