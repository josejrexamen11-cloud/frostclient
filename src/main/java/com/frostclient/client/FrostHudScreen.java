package com.frostclient.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FrostHudScreen extends Screen {
    private static final String[] NAMES = {
            "FPS", "CPS", "PING", "KEYSTROKES", "ARMOR", "POTIONS", "TOTEMS", "COORDINATES"
    };
    private int selected = 0;
    private boolean dragging = false;
    private boolean resizing = false;
    private double lastMouseX;
    private double lastMouseY;

    public FrostHudScreen() {
        super(Component.literal("Frost Client - HUD Editor"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Lunar-style editor: dimmed game, clean top bar, live draggable HUD preview.
        g.fill(0, 0, width, height, 0x99050A12);
        g.fill(0, 0, width, 34, 0xEE101722);
        g.fill(0, 33, width, 35, 0xFF8D7BFF);
        g.drawString(font, "FROST", 16, 12, 0xFFB9A8FF, false);
        g.drawString(font, "HUD EDITOR", 72, 12, 0xFFFFFFFF, false);
        g.drawString(font, "RIGHT SHIFT  •  ESC TO CLOSE", width - 190, 12, 0xFF9EACC0, false);

        int sideX = width - 166;
        g.fill(sideX, 35, width, height, 0xDD101722);
        g.fill(sideX, 35, sideX + 1, height, 0xFF39465A);
        g.drawString(font, "ELEMENTS", sideX + 12, 49, 0xFFB9A8FF, false);

        for (int i = 0; i < NAMES.length; i++) {
            int y = 69 + i * 25;
            boolean active = FrostClient.isModuleEnabled(i);
            boolean hover = mouseX >= sideX + 9 && mouseX <= width - 9 && mouseY >= y && mouseY <= y + 21;
            int bg = i == selected ? 0xFF34304D : hover ? 0xFF263244 : 0xAA1A2533;
            g.fill(sideX + 9, y, width - 9, y + 21, bg);
            if (i == selected) g.fill(sideX + 9, y, sideX + 11, y + 21, 0xFF9B86FF);
            g.drawString(font, NAMES[i], sideX + 16, y + 7, 0xFFE8EDF7, false);
            g.drawString(font, active ? "ON" : "OFF", width - 35, y + 7,
                    active ? 0xFF75E2A5 : 0xFF8792A2, false);
        }

        // Stretch Screen is a render option, not a movable HUD widget.
        int stretchY = 69 + NAMES.length * 25;
        boolean stretchOn = FrostClient.isModuleEnabled(8);
        boolean stretchHover = mouseX >= sideX + 9 && mouseX <= width - 9
                && mouseY >= stretchY && mouseY <= stretchY + 21;
        g.fill(sideX + 9, stretchY, width - 9, stretchY + 21,
                stretchHover ? 0xFF263244 : 0xAA1A2533);
        g.drawString(font, "STRETCH SCREEN", sideX + 16, stretchY + 7, 0xFFE8EDF7, false);
        g.drawString(font, stretchOn ? "ON" : "OFF", width - 35, stretchY + 7,
                stretchOn ? 0xFF75E2A5 : 0xFF8792A2, false);

        int controlY = 290;
        g.fill(sideX + 9, controlY, width - 9, controlY + 1, 0xFF39465A);
        g.drawString(font, "SELECTED", sideX + 12, controlY + 12, 0xFF9EACC0, false);
        g.drawString(font, NAMES[selected], sideX + 12, controlY + 27, 0xFFFFFFFF, false);
        g.drawString(font, "SIZE", sideX + 12, controlY + 48, 0xFF9EACC0, false);
        g.drawString(font, Math.round(FrostClient.hudScale * 100) + "%", sideX + 12, controlY + 62, 0xFFFFFFFF, false);
        g.drawString(font, "Drag corner to resize", sideX + 12, height - 48, 0xFFB8C4D8, false);
        g.drawString(font, "Drag body to move", sideX + 12, height - 35, 0xFFB8C4D8, false);

        // Draw the actual HUD modules in their live positions.
        FrostClient.drawHud(g, true);
        drawSelection(g);
        super.render(g, mouseX, mouseY, delta);
    }

    private void drawSelection(GuiGraphics g) {
        int[] b = bounds(selected);
        int x = b[0] + FrostClient.hudOffsetX[selected] - 3;
        int y = b[1] + FrostClient.hudOffsetY[selected] - 3;
        int w = b[2] + 6;
        int h = b[3] + 6;
        outline(g, x, y, w, h, 0xFFB9A8FF);
        // Lunar-style resize grip at the selected element's bottom-right corner.
        g.fill(x + w - 7, y + h - 7, x + w + 2, y + h + 2, 0xFFB9A8FF);
        g.fill(x + w - 5, y + h - 5, x + w, y + h, 0xFF25213A);
        g.fill(x + w - 2, y + h - 5, x + w, y + h - 2, 0xFFB9A8FF);
        g.fill(x + w - 5, y + h - 2, x + w - 2, y + h, 0xFFB9A8FF);
        g.fill(x, y - 12, x + font.width(NAMES[selected]) + 10, y, 0xFF8D7BFF);
        g.drawString(font, NAMES[selected], x + 5, y - 10, 0xFFFFFFFF, false);
    }

    private int[] bounds(int i) {
        return switch (i) {
            case 0 -> new int[]{8, 8, 90, 22};
            case 1 -> new int[]{8, 60, 135, 22};
            case 2 -> new int[]{8, 34, 90, 22};
            case 3 -> new int[]{8, height - 210, 80, 70};
            case 4 -> new int[]{width - 100, height - 26, 82, 20};
            case 5 -> new int[]{8, 86, 150, 120};
            case 6 -> new int[]{width - 88, height - 80, 82, 22};
            default -> new int[]{width - 174, height - 52, 170, 22};
        };
    }

    private void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        int sideX = width - 166;
        if (mx >= sideX + 9 && my >= 69 && my < 69 + NAMES.length * 25) {
            int index = (int) ((my - 69) / 25);
            if (index >= 0 && index < NAMES.length) {
                selected = index;
                FrostClient.toggleModule(index);
                return true;
            }
        }
        int stretchY = 69 + NAMES.length * 25;
        if (mx >= sideX + 9 && mx <= width - 9 && my >= stretchY && my <= stretchY + 21) {
            FrostClient.toggleModule(8);
            return true;
        }
        int[] selectedBounds = bounds(selected);
        int sx = selectedBounds[0] + FrostClient.hudOffsetX[selected] - 3;
        int sy = selectedBounds[1] + FrostClient.hudOffsetY[selected] - 3;
        int sw = selectedBounds[2] + 6;
        int sh = selectedBounds[3] + 6;
        if (mx >= sx + sw - 9 && mx <= sx + sw + 3 && my >= sy + sh - 9 && my <= sy + sh + 3) {
            resizing = true;
            dragging = false;
            lastMouseX = mx;
            lastMouseY = my;
            return true;
        }
        for (int i = 0; i < NAMES.length; i++) {
            int[] b = bounds(i);
            int x = b[0] + FrostClient.hudOffsetX[i] - 4;
            int y = b[1] + FrostClient.hudOffsetY[i] - 4;
            if (mx >= x && mx <= x + b[2] + 8 && my >= y && my <= y + b[3] + 8) {
                selected = i;
                dragging = true;
                lastMouseX = mx;
                lastMouseY = my;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (resizing && button == 0) {
            float change = (float) ((mouseX - lastMouseX + mouseY - lastMouseY) / 180.0);
            FrostClient.hudScale = Math.max(0.5F, Math.min(2.0F, FrostClient.hudScale + change));
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        if (dragging && button == 0) {
            FrostClient.hudOffsetX[selected] += (int) Math.round(mouseX - lastMouseX);
            FrostClient.hudOffsetY[selected] += (int) Math.round(mouseY - lastMouseY);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        resizing = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        FrostClient.hudScale = Math.max(0.5F, Math.min(2.0F,
                FrostClient.hudScale + (scrollY > 0 ? 0.05F : -0.05F)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
