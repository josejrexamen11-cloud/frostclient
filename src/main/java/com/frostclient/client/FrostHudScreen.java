package com.frostclient.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FrostHudScreen extends Screen {
    public FrostHudScreen() {
        super(Component.literal("Frost Client - Edit HUD"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, this.width, this.height, 0x99050B14);
        graphics.drawCenteredString(this.font, "FROST CLIENT  |  EDIT HUD", this.width / 2, 24, 0xFF79D9FF);
        graphics.drawCenteredString(this.font, "Resize your HUD below. Press ESC when finished.",
                this.width / 2, 42, 0xFFFFFFFF);

        graphics.pose().pushPose();
        float centerX = this.width / 2.0F;
        float centerY = this.height / 2.0F;
        graphics.pose().translate(centerX, centerY, 0);
        graphics.pose().scale(FrostClient.hudScale, FrostClient.hudScale, 1.0F);
        graphics.pose().translate(-centerX, -centerY, 0);
        FrostClient.drawHud(graphics, true);
        graphics.pose().popPose();

        int controlsY = this.height - 62;
        drawControl(graphics, this.width / 2 - 86, controlsY, 34, 28, "−", mouseX, mouseY);
        drawControl(graphics, this.width / 2 - 17, controlsY, 34, 28, "+", mouseX, mouseY);
        drawControl(graphics, this.width / 2 + 52, controlsY, 34, 28, "RESET", mouseX, mouseY);
        graphics.drawCenteredString(this.font, "HUD SIZE: " + Math.round(FrostClient.hudScale * 100) + "%",
                this.width / 2, controlsY - 17, 0xFFB8C4D8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawControl(GuiGraphics graphics, int x, int y, int w, int h,
                             String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        graphics.fill(x, y, x + w, y + h, hovered ? 0xCC277A98 : 0xAA172536);
        graphics.fill(x, y, x + w, y + 1, 0xFF79D9FF);
        graphics.drawCenteredString(this.font, label, x + w / 2, y + 9, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() == 0) {
            int panelX = this.width / 2 - 123;
            int panelY = this.height / 2 - 87 - 8;
            int modsX = panelX + 8;
            int modsY = panelY + 112;
            if (mouseX >= modsX && mouseX <= modsX + 118
                    && mouseY >= modsY && mouseY <= modsY + 34) {
                this.minecraft.setScreen(new FrostModulesScreen());
                return true;
            }

            int controlsY = this.height - 62;
            if (inside(mouseX, mouseY, this.width / 2 - 86, controlsY, 34, 28)) {
                FrostClient.hudScale = Math.max(0.5F, FrostClient.hudScale - 0.1F);
                return true;
            }
            if (inside(mouseX, mouseY, this.width / 2 - 17, controlsY, 34, 28)) {
                FrostClient.hudScale = Math.min(2.0F, FrostClient.hudScale + 0.1F);
                return true;
            }
            if (inside(mouseX, mouseY, this.width / 2 + 52, controlsY, 34, 28)) {
                FrostClient.hudScale = 1.0F;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
