package com.frostclient.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class FrostClient implements ClientModInitializer {
    private static final String MOD_ID = "frostclient";
    private static final boolean[] MODULES = {true, true, true, true, true, true, true, true};
    static boolean hudEnabled = true;
    static boolean sprintEnabled = false;
    static boolean zoomEnabled = false;
    static int hudX = 8;
    static int hudY = 8;
    private static KeyMapping toggleHud;
    private static KeyMapping toggleSprint;
    private static KeyMapping toggleZoom;
    private static KeyMapping editHud;
    private static KeyMapping openModules;
    private static long lastLeftClick;
    private static long lastRightClick;
    private static int leftCps;
    private static int rightCps;
    private static boolean wasLeftDown;
    private static boolean wasRightDown;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "general"));
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.toggle_hud", GLFW.GLFW_KEY_H, category));
        toggleSprint = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.toggle_sprint", GLFW.GLFW_KEY_UNKNOWN, category));
        toggleZoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.zoom", GLFW.GLFW_KEY_C, category));
        editHud = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.edit_hud", GLFW.GLFW_KEY_UNKNOWN, category));
        openModules = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostclient.modules", GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.consumeClick()) hudEnabled = !hudEnabled;
            while (toggleSprint.consumeClick()) sprintEnabled = !sprintEnabled;
            while (toggleZoom.consumeClick()) zoomEnabled = !zoomEnabled;
            while (editHud.consumeClick()) client.setScreen(new FrostHudScreen());
            while (openModules.consumeClick()) client.setScreen(new FrostModulesScreen());
            if (client.player != null && sprintEnabled && client.options.keyUp.isDown()) {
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

    static boolean isModuleEnabled(int index) {
        return index >= 0 && index < MODULES.length && MODULES[index];
    }

    static void toggleModule(int index) {
        if (index >= 0 && index < MODULES.length) MODULES[index] = !MODULES[index];
    }

    static void drawHud(GuiGraphics graphics, boolean preview) {
        Minecraft client = Minecraft.getInstance();
        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();

        // Compact, logo-free center panel inspired by the supplied reference.
        int panelW = 246;
        int panelH = 174;
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2 - 8;
        graphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0x33202A25);
        graphics.fill(panelX, panelY, panelX + panelW, panelY + 2, 0xAA8D7BFF);
        graphics.fill(panelX, panelY + panelH - 2, panelX + panelW, panelY + panelH, 0xAA8D7BFF);
        graphics.fill(panelX, panelY, panelX + 2, panelY + panelH, 0xAA8D7BFF);
        graphics.fill(panelX + panelW - 2, panelY, panelX + panelW, panelY + panelH, 0xAA8D7BFF);

        int buttonY = panelY + 112;
        drawButton(graphics, panelX - 40, buttonY, 34, 34, "↗");
        drawButton(graphics, panelX + 8, buttonY, 118, 34, "MODS");
        drawButton(graphics, panelX + 132, buttonY, 34, 34, "✦");

        // Compact right-edge player list, without a client logo.
        int boardW = 100;
        int boardX = width - boardW;
        int boardY = height / 2 - 26;
        graphics.fill(boardX, boardY, width, boardY + 57, 0x99070D12);
        graphics.drawString(client.font, "Frost", boardX + 3, boardY + 3, 0xFF55D8FF, false);
        graphics.drawString(client.font, "Client", boardX + 34, boardY + 3, 0xFFFFFFFF, false);
        String playerName = client.player == null ? "Player" : client.player.getName().getString();
        graphics.drawString(client.font, playerName, boardX + 3, boardY + 19, 0xFFFFFFFF, false);
        int ping = -1;
        if (client.player != null && client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(client.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        graphics.drawString(client.font, ping < 0 ? "-- ms" : ping + " ms",
                boardX + 3, boardY + 34, 0xFFFF7777, false);

        if (isModuleEnabled(0)) {
            drawWidget(graphics, 8, 8, "FPS", client.getFps() + " FPS");
        }
        if (isModuleEnabled(2)) {
            drawWidget(graphics, width - 82, 8, "PING", ping < 0 ? "-- ms" : ping + " ms");
        }
        if (isModuleEnabled(5) && client.player != null) {
            int potionY = 34;
            int shown = 0;
            for (MobEffectInstance effect : client.player.getActiveEffects()) {
                if (shown++ >= 5) break;
                String name = effect.getEffect().value().getDisplayName().getString();
                int seconds = Math.max(0, effect.getDuration() / 20);
                drawWidget(graphics, 8, potionY, name, seconds + "s");
                potionY += 25;
            }
        }

        if (isModuleEnabled(3)) {
            int keyX = 8;
            int keyY = height - 96;
            long window = client.getWindow().handle();
            drawKey(graphics, keyX + 28, keyY, 24, 22, "W", isDown(window, GLFW.GLFW_KEY_W));
            drawKey(graphics, keyX, keyY + 24, 24, 22, "A", isDown(window, GLFW.GLFW_KEY_A));
            drawKey(graphics, keyX + 28, keyY + 24, 24, 22, "S", isDown(window, GLFW.GLFW_KEY_S));
            drawKey(graphics, keyX + 56, keyY + 24, 24, 22, "D", isDown(window, GLFW.GLFW_KEY_D));
            drawKey(graphics, keyX, keyY + 48, 38, 22, "LMB",
                    GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS);
            drawKey(graphics, keyX + 40, keyY + 48, 38, 22, "RMB",
                    GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS);
        }

        if (isModuleEnabled(1)) {
            int cpsY = height - 15;
            graphics.drawString(client.font, "L " + leftCps + " CPS", 8, cpsY, 0xFFDDEBFA, false);
            graphics.drawString(client.font, "R " + rightCps + " CPS", 74, cpsY, 0xFFDDEBFA, false);
        }
        if (isModuleEnabled(4) && client.player != null) {
            int armorX = width - 100;
            int armorY = height - 26;
            for (int i = 3; i >= 0; i--) {
                EquipmentSlot slot = switch (i) {
                    case 3 -> EquipmentSlot.HEAD;
                    case 2 -> EquipmentSlot.CHEST;
                    case 1 -> EquipmentSlot.LEGS;
                    default -> EquipmentSlot.FEET;
                };
                ItemStack armor = client.player.getItemBySlot(slot);
                if (!armor.isEmpty()) graphics.renderItem(armor, armorX + (3 - i) * 20, armorY);
            }
        }
        if (isModuleEnabled(6) && client.player != null) {
            int totems = client.player.getInventory().countItem(Items.TOTEM_OF_UNDYING);
            drawWidget(graphics, width - 82, height - 52, "TOTEMS", String.valueOf(totems));
        }
        if (isModuleEnabled(7) && client.player != null) {
            var position = client.player.blockPosition();
            String coordinates = "X " + position.getX() + "  Y " + position.getY() + "  Z " + position.getZ();
            drawWidget(graphics, width / 2 - 78, height - 30, "COORDINATES", coordinates);
        }

        // Small utility controls at the lower-left, matching the reference layout.
        drawButton(graphics, 2, height - 29, 32, 27, "?");
        drawButton(graphics, 38, height - 29, 32, 27, "◉");
    }

    private static boolean isDown(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    private static void drawWidget(GuiGraphics graphics, int x, int y, String title, String value) {
        Minecraft client = Minecraft.getInstance();
        int w = Math.max(72, Math.max(client.font.width(title), client.font.width(value)) + 14);
        graphics.fill(x, y, x + w, y + 22, 0x990A111B);
        graphics.fill(x, y, x + 2, y + 22, 0xFF55D8FF);
        graphics.drawString(client.font, title, x + 7, y + 3, 0xFF55D8FF, false);
        graphics.drawString(client.font, value, x + 7, y + 12, 0xFFFFFFFF, false);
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

    private static void drawKey(GuiGraphics graphics, int x, int y, int w, int h, String label, boolean pressed) {
        int background = pressed ? 0xCC277A98 : 0x88303B4B;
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
