package com.orange;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class MenuScreen extends Screen {
    private static final int WIDTH = 260, ROW = 20, SUB = 18, HEADER = 52;
    private static final String[] ORANGE = {
        "....gg...",
        "...gg....",
        "..ooooo..",
        ".oyyoooo.",
        ".oyooooo.",
        ".ooooooo.",
        ".ooooooo.",
        "..ooooo..",
        "........."
    };

    private String query = "";
    private double scroll;
    private long lastFrame = System.nanoTime();

    public MenuScreen() { super(Component.literal("Orange client")); }

    private int left() { return (width - WIDTH) / 2; }
    private int listTop() { return 10 + HEADER; }
    private int listBottom() { return height - 10; }

    private boolean matches(Module m) {
        return m.name.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    private int subHeight(Module m) {
        float eased = m.anim * m.anim * (3 - 2 * m.anim);
        return Math.round(m.settings.size() * SUB * eased);
    }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, left() + WIDTH - 128, 40, 120, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search..."));
        search.setValue(query);
        search.setResponder(text -> { query = text; scroll = 0; });
        addRenderableWidget(search);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float step = (now - lastFrame) / 180_000_000f; // 180 ms slide
        lastFrame = now;

        int x = left();
        g.fill(x, 10, x + WIDTH, listBottom(), 0xF0E8761A);
        g.fill(x, 10, x + WIDTH, listTop() - 2, 0xF07A3A05);
        drawTitle(g, x + WIDTH - 8);

        int total = 0;
        for (Module m : Module.ALL) {
            m.anim = Math.max(0, Math.min(1, m.anim + (m.open ? step : -step)));
            if (matches(m)) total += ROW + subHeight(m);
        }
        scroll = Math.max(0, Math.min(scroll, total - (listBottom() - listTop())));

        g.enableScissor(x, listTop(), x + WIDTH, listBottom());
        int y = listTop() - (int) scroll;
        for (Module m : Module.ALL) {
            if (!matches(m)) continue;
            g.fill(x + 6, y + 1, x + WIDTH - 6, y + ROW - 1, m.enabled ? 0xFFB84F00 : 0x60000000);
            g.text(font, m.name, x + 12, y + 6, 0xFFFFFFFF, true);
            if (m.enabled && !m.settings.isEmpty()) {
                g.text(font, "\u2699", x + WIDTH - 20, y + 6, 0xFFFFFFFF, true);
            }
            y += ROW;

            int h = subHeight(m);
            if (h > 0) {
                g.enableScissor(x + 6, y, x + WIDTH - 6, y + h);
                int sy = y + h - m.settings.size() * SUB; // content slides down
                for (Module.Setting s : m.settings) {
                    g.fill(x + 12, sy, x + WIDTH - 6, sy + SUB - 1, 0x90000000);
                    g.text(font, s.name, x + 18, sy + 5, 0xFFFFE0BF, false);
                    g.text(font, s.value(), x + WIDTH - 12 - font.width(s.value()), sy + 5, 0xFFFFFFFF, false);
                    sy += SUB;
                }
                g.disableScissor();
                y += h;
            }
        }
        g.disableScissor();

        super.extractRenderState(g, mouseX, mouseY, delta); // draws the search box
    }

    // Big pixel "O" with an orange inside, followed by "range client"
    private void drawTitle(GuiGraphicsExtractor g, int right) {
        String rest = "range client";
        int x = right - font.width(rest) - 21;
        int y = 15;
        for (int py = 0; py < 19; py++) {
            for (int px = 0; px < 19; px++) {
                double d = Math.hypot(px - 9, py - 9);
                if (d <= 9.4 && d >= 6.6) g.fill(x + px, y + py, x + px + 1, y + py + 1, 0xFFFF9A1F);
            }
        }
        for (int py = 0; py < ORANGE.length; py++) {
            for (int px = 0; px < ORANGE[py].length(); px++) {
                int color = switch (ORANGE[py].charAt(px)) {
                    case 'o' -> 0xFFFF8C00;
                    case 'y' -> 0xFFFFD27A;
                    case 'g' -> 0xFF4CAF50;
                    default -> 0;
                };
                if (color != 0) g.fill(x + 5 + px, y + 5 + py, x + 6 + px, y + 6 + py, color);
            }
        }
        g.text(font, rest, x + 21, y + 6, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double mx = event.x(), my = event.y();
        int x = left();
        if (mx < x + 6 || mx > x + WIDTH - 6 || my < listTop() || my >= listBottom()) return false;

        boolean leftClick = event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        boolean rightClick = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        int y = listTop() - (int) scroll;
        for (Module m : Module.ALL) {
            if (!matches(m)) continue;
            if (my >= y && my < y + ROW) {
                if (leftClick) {
                    m.enabled = !m.enabled;
                    if (!m.enabled) m.open = false;
                } else if (rightClick && m.enabled && !m.settings.isEmpty()) {
                    m.open = !m.open;
                }
                return true;
            }
            y += ROW;
            int h = subHeight(m);
            if (my >= y && my < y + h) {
                int i = (int) ((my - (y + h - m.settings.size() * SUB)) / SUB);
                if (leftClick && i >= 0 && i < m.settings.size()) m.settings.get(i).next();
                return true;
            }
            y += h;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= scrollY * ROW;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (OrangeClient.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
