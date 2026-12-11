package pl.zenith.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Zenith's redesigned client-side module browser. */
public final class ZenithScreen extends Screen {
    private Module.Category selected = Module.Category.COMBAT;
    private int theme = 0;
    private int panelX, panelY;
    private static final int PANEL_W = 760, PANEL_H = 430;
    private static final int[] ACCENTS = { 0xFFB66CFF, 0xFF7C8CFF, 0xFFFF72C6, 0xFF55D6C2 };
    private static final String[] THEME_NAMES = { "NEBULA PURPLE", "VIOLET BLUE", "CYBER PINK", "MINT GLOW" };

    public ZenithScreen() { super(Text.literal("Zenith Client")); }

    @Override protected void init() {
        panelX = (width - PANEL_W) / 2;
        panelY = (height - PANEL_H) / 2;
    }

    private int accent() { return ACCENTS[theme]; }
    private int mix(int color, int alpha) { return (alpha << 24) | (color & 0x00FFFFFF); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = panelX, y = panelY;
        int a = accent();
        ctx.fill(x - 1, y - 1, x + PANEL_W + 1, y + PANEL_H + 1, mix(a, 190));
        ctx.fill(x, y, x + PANEL_W, y + PANEL_H, 0xF00D0B13);
        ctx.fill(x, y, x + PANEL_W, y + 3, a);

        // Header
        ctx.drawText(textRenderer, "Z", x + 20, y + 15, a, false);
        ctx.drawText(textRenderer, "ZENITH", x + 38, y + 13, 0xFFF5EEFF, false);
        ctx.drawText(textRenderer, "CLIENT  /  1.21.11", x + 119, y + 16, 0xFF898195, false);
        ctx.drawText(textRenderer, "PLAY BETTER. BE STRONGER.", x + 20, y + 34, 0xFF71697D, false);

        int themeX = x + PANEL_W - 166;
        ctx.fill(themeX, y + 13, x + PANEL_W - 16, y + 38, 0xFF211A2B);
        ctx.drawText(textRenderer, "THEME  " + THEME_NAMES[theme], themeX + 9, y + 22, a, false);

        // Sidebar
        int sideX = x + 14, sideY = y + 61;
        ctx.fill(sideX, sideY, sideX + 150, y + PANEL_H - 17, 0xFF15111D);
        ctx.drawText(textRenderer, "NAVIGATION", sideX + 12, sideY + 13, 0xFF746B82, false);
        Module.Category[] categories = Module.Category.values();
        String[] labels = { "HUD", "Movement", "Render" };
        for (int i = 0; i < categories.length; i++) {
            int ty = sideY + 36 + i * 43;
            boolean active = selected == categories[i];
            if (active) {
                ctx.fill(sideX + 7, ty - 5, sideX + 143, ty + 29, 0xFF30213F);
                ctx.fill(sideX + 7, ty - 5, sideX + 10, ty + 29, a);
            }
            ctx.drawText(textRenderer, labels[i], sideX + 19, ty + 5, active ? 0xFFF4E9FF : 0xFFAAA2B5, false);
            ctx.drawText(textRenderer, String.format("%02d", ZenithClient.MODULES.in(categories[i]).size()), sideX + 112, ty + 5, 0xFF766D82, false);
        }
        ctx.drawText(textRenderer, "RIGHT SHIFT", sideX + 12, y + PANEL_H - 48, 0xFFB7A9C9, false);
        ctx.drawText(textRenderer, "OPEN / CLOSE MENU", sideX + 12, y + PANEL_H - 34, 0xFF6D6578, false);

        // Main content
        int contentX = x + 181;
        ctx.drawText(textRenderer, selected.name(), contentX, y + 68, 0xFFF4EEFC, false);
        ctx.drawText(textRenderer, "MODULY  /  KLIKNIJ KARTĘ ABY WŁĄCZYĆ", contentX, y + 84, 0xFF7D748B, false);
        ctx.fill(contentX, y + 103, x + PANEL_W - 16, y + 104, 0xFF30283A);

        var modules = ZenithClient.MODULES.in(selected);
        int cardW = 264, cardH = 61, gapX = 12, gapY = 10;
        int startY = y + 116;
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % 2, row = i / 2;
            int cx = contentX + col * (cardW + gapX);
            int cy = startY + row * (cardH + gapY);
            if (cy + cardH > y + PANEL_H - 47) break;
            boolean enabled = module.enabled();
            boolean hover = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            ctx.fill(cx, cy, cx + cardW, cy + cardH, enabled ? 0xFF251A32 : (hover ? 0xFF211B2A : 0xFF191520));
            ctx.fill(cx, cy, cx + 2, cy + cardH, enabled ? a : 0xFF393142);
            ctx.drawText(textRenderer, module.name(), cx + 12, cy + 10, 0xFFF0EAF7, false);
            ctx.drawText(textRenderer, module.description(), cx + 12, cy + 29, 0xFF92899F, false);
            int sx = cx + cardW - 48, sy = cy + 21;
            ctx.fill(sx, sy, sx + 34, sy + 17, enabled ? mix(a, 255) : 0xFF403A49);
            ctx.fill(enabled ? sx + 19 : sx + 2, sy + 2, enabled ? sx + 32 : sx + 15, sy + 15, 0xFFF8F2FF);
        }

        // Footer status strip
        ctx.fill(x + 181, y + PANEL_H - 42, x + PANEL_W - 16, y + PANEL_H - 17, 0xFF15111D);
        ctx.drawText(textRenderer, "ZENITH CLIENT 2.0", x + 193, y + PANEL_H - 33, a, false);
        ctx.drawText(textRenderer, "USTAWIENIA ZAPISUJĄ SIĘ AUTOMATYCZNIE", x + 410, y + PANEL_H - 33, 0xFF777083, false);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
        double mouseX = click.x(), mouseY = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        int x = panelX, y = panelY;
        int themeX = x + PANEL_W - 166;
        if (mouseX >= themeX && mouseX <= x + PANEL_W - 16 && mouseY >= y + 13 && mouseY <= y + 38) {
            theme = (theme + 1) % ACCENTS.length;
            return true;
        }
        int sideX = x + 14, sideY = y + 61;
        Module.Category[] categories = Module.Category.values();
        for (int i = 0; i < categories.length; i++) {
            int ty = sideY + 31 + i * 43;
            if (mouseX >= sideX + 7 && mouseX <= sideX + 143 && mouseY >= ty && mouseY <= ty + 34) {
                selected = categories[i]; return true;
            }
        }
        int contentX = x + 181, startY = y + 116;
        int cardW = 264, cardH = 61, gapX = 12, gapY = 10;
        var modules = ZenithClient.MODULES.in(selected);
        for (int i = 0; i < modules.size(); i++) {
            int cx = contentX + (i % 2) * (cardW + gapX);
            int cy = startY + (i / 2) * (cardH + gapY);
            if (cy + cardH > y + PANEL_H - 47) break;
            if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH) {
                modules.get(i).toggle(); return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public void removed() { ZenithClient.MODULES.save(); }

    @Override public boolean shouldPause() { return false; }
}
