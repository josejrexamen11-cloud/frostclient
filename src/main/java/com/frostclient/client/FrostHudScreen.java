package com.frostclient.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FrostHudScreen extends Screen {
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public FrostHudScreen() {
        this(null);
    }

    public FrostHudScreen(Screen parent) {
        super(Component.literal("Frost Client - Edit HUD"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99050B14);
        graphics.drawCenteredString(this.font, "FROST CLIENT  |  EDIT HUD", this.width / 2, 24, 0xFF79D9FF);
        graphics.drawCenteredString(this.font, "Drag the HUD panel to move it. Press ESC when finished.",
                this.width / 2, 42, 0xFFFFFFFF);
        FrostClient.drawHud(graphics, true);
        graphics.drawCenteredString(this.font, "Position: " + FrostClient.hudX + ", " + FrostClient.hudY,
                this.width / 2, this.height - 28, 0xFFB8C4D8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= FrostClient.hudX - 4 && mouseX <= FrostClient.hudX + 126
                && mouseY >= FrostClient.hudY - 4 && mouseY <= FrostClient.hudY + 62) {
            dragging = true;
            dragOffsetX = (int) mouseX - FrostClient.hudX;
            dragOffsetY = (int) mouseY - FrostClient.hudY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            FrostClient.hudX = Math.max(4, Math.min(this.width - 130, (int) mouseX - dragOffsetX));
            FrostClient.hudY = Math.max(4, Math.min(this.height - 66, (int) mouseY - dragOffsetY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
