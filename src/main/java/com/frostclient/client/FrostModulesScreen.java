package com.frostclient.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FrostModulesScreen extends Screen {
    private static final String[] MODULES = {
            "FPS Counter", "CPS Counter", "Ping", "Keystrokes",
            "Armor HUD", "Potion Effects", "Totem Counter", "Coordinates", "Stretch Screen"
    };

    public FrostModulesScreen() {
        super(Component.literal("Frost Client - Modules"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xCC07101C);
        graphics.drawCenteredString(font, "FROST CLIENT  /  MODULES", width / 2, 24, 0xFF65D9FF);
        graphics.drawCenteredString(font, "Click a module to enable or disable it", width / 2, 42, 0xFFD8E6F5);

        int x = width / 2 - 105;
        int y = height / 2 - 90;
        for (int i = 0; i < MODULES.length; i++) {
            int rowY = y + i * 23;
            boolean enabled = FrostClient.isModuleEnabled(i);
            boolean hovered = mouseX >= x && mouseX <= x + 210 && mouseY >= rowY && mouseY <= rowY + 19;
            graphics.fill(x, rowY, x + 210, rowY + 19, hovered ? 0xCC34475B : 0xAA172536);
            graphics.drawString(font, MODULES[i], x + 9, rowY + 6, 0xFFFFFFFF, false);
            graphics.drawString(font, enabled ? "ON" : "OFF", x + 179, rowY + 6,
                    enabled ? 0xFF70E6A2 : 0xFFFF7B83, false);
        }
        graphics.drawCenteredString(font, "ESC to close", width / 2, height - 24, 0xFF9FB2C8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button == 0) {
            int x = width / 2 - 105;
            int y = height / 2 - 90;
            for (int i = 0; i < MODULES.length; i++) {
                int rowY = y + i * 23;
                if (mouseX >= x && mouseX <= x + 210 && mouseY >= rowY && mouseY <= rowY + 19) {
                    FrostClient.toggleModule(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
