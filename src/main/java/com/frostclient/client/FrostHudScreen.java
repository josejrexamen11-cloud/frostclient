package com.frostclient.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FrostHudScreen extends Screen {
    private int panelLeft() { return this.width / 2 - 123; }
    private int panelTop() { return this.height / 2 - 87; }

    public FrostHudScreen() {
        super(Component.literal("Frost Client"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Keep the live Minecraft world visible. This is a small in-game overlay,
        // not a full-screen menu.
        graphics.pose().pushPose();
        float cx = this.width / 2.0F;
        float cy = this.height / 2.0F;
        graphics.pose().translate(cx, cy, 0);
        graphics.pose().scale(FrostClient.hudScale, FrostClient.hudScale, 1.0F);
        graphics.pose().translate(-cx, -cy, 0);

        int x = panelLeft();
        int y = panelTop();
        int w = 246;
        int h = 174;
        graphics.fill(x, y, x + w, y + h, 0x33202A25);
        graphics.fill(x, y, x + w, y + 2, 0xAA8D7BFF);
        graphics.fill(x, y + h - 2, x + w, y + h, 0xAA8D7BFF);
        graphics.fill(x, y, x + 2, y + h, 0xAA8D7BFF);
        graphics.fill(x + w - 2, y, x + w, y + h, 0xAA8D7BFF);

        // Logo-free center launcher panel: two side controls and the MODS button.
        drawButton(graphics, x - 40, y + 112, 34, 34, "↗", mouseX, mouseY);
        drawButton(graphics, x + 8, y + 112, 118, 34, "MODS", mouseX, mouseY);
        drawButton(graphics, x + 132, y + 112, 34, 34, "✦", mouseX, mouseY);
        graphics.pose().popPose();

        graphics.drawCenteredString(this.font, "HUD SIZE  " + Math.round(FrostClient.hudScale * 100) + "%",
                this.width / 2, this.height / 2 + 105, 0xFFEAF7FF);
        graphics.drawCenteredString(this.font, "Scroll to resize  •  ESC to close",
                this.width / 2, this.height / 2 + 118, 0xFFB8C4D8);
        super.render(graphics, mouseX, mouseY, delta);
    }

    private void drawButton(GuiGraphics graphics, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        graphics.fill(x, y, x + w, y + h, hovered ? 0xAA52677D : 0x66303B4B);
        graphics.fill(x, y, x + w, y + 1, 0xAA7E91A8);
        graphics.fill(x, y + h - 1, x + w, y + h, 0xAA7E91A8);
        graphics.fill(x, y, x + 1, y + h, 0xAA7E91A8);
        graphics.fill(x + w - 1, y, x + w, y + h, 0xAA7E91A8);
        graphics.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2, 0xFFEAF7FF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x();
            double my = event.y();
            int x = panelLeft();
            int y = panelTop();
            if (inside(mx, my, x + 8, y + 112, 118, 34)) {
                this.minecraft.setScreen(new FrostModulesScreen());
                return true;
            }
            if (inside(mx, my, x - 40, y + 112, 34, 34)) {
                FrostClient.hudScale = Math.max(0.5F, FrostClient.hudScale - 0.1F);
                return true;
            }
            if (inside(mx, my, x + 132, y + 112, 34, 34)) {
                FrostClient.hudScale = Math.min(2.0F, FrostClient.hudScale + 0.1F);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        FrostClient.hudScale = Math.max(0.5F, Math.min(2.0F,
                FrostClient.hudScale + (scrollY > 0 ? 0.1F : -0.1F)));
        return true;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
