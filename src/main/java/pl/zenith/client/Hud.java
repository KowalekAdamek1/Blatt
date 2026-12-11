package pl.zenith.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class Hud {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int ACCENT = 0xFFB66CFF;

    private Hud() { }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        ModuleManager m = ZenithClient.MODULES;
        var tr = mc.textRenderer;

        int y = 6;
        if (m.isOn(ModuleManager.FPS)) {
            line(ctx, mc, "FPS: " + mc.getCurrentFps(), 6, y); y += 12;
        }
        if (m.isOn(ModuleManager.CPS)) {
            line(ctx, mc, "CPS: " + m.cps(), 6, y); y += 12;
        }
        if (m.isOn(ModuleManager.PING)) {
            String ping = "-";
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (e != null) ping = e.getLatency() + " ms";
            }
            line(ctx, mc, "Ping: " + ping, 6, y); y += 12;
        }
        if (m.isOn(ModuleManager.COORDS)) {
            String xyz = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            line(ctx, mc, xyz, 6, y);
            line(ctx, mc, "Kierunek: " + mc.player.getHorizontalFacing().asString(), 6, y + 12);
        }

        if (m.isOn(ModuleManager.KEYS)) {
            int h = ctx.getScaledWindowHeight();
            int bx = 8, by = h - 66;
            key(ctx, mc, "W", mc.options.forwardKey.isPressed(), bx + 22, by);
            key(ctx, mc, "A", mc.options.leftKey.isPressed(), bx, by + 22);
            key(ctx, mc, "S", mc.options.backKey.isPressed(), bx + 22, by + 22);
            key(ctx, mc, "D", mc.options.rightKey.isPressed(), bx + 44, by + 22);
            boolean jump = mc.options.jumpKey.isPressed();
            ctx.fill(bx, by + 44, bx + 64, by + 56, jump ? 0xAAB66CFF : 0x88000000);
            ctx.drawText(tr, "SPACE", bx + 18, by + 46, WHITE, false);
        }

        if (m.isOn(ModuleManager.ARMOR)) {
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
            int ay = h / 2 - 36;
            for (EquipmentSlot s : slots) {
                ItemStack st = mc.player.getEquippedStack(s);
                if (!st.isEmpty()) ctx.drawItem(st, w - 22, ay);
                ay += 18;
            }
        }
    }

    private static void line(DrawContext ctx, MinecraftClient mc, String text, int x, int y) {
        int w = mc.textRenderer.getWidth(text);
        ctx.fill(x - 3, y - 2, x + w + 3, y + 10, 0x88000000);
        ctx.fill(x - 3, y - 2, x - 1, y + 10, ACCENT);
        ctx.drawText(mc.textRenderer, text, x + 2, y, WHITE, false);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String label, boolean down, int x, int y) {
        ctx.fill(x, y, x + 20, y + 20, down ? 0xAAB66CFF : 0x88000000);
        ctx.drawText(mc.textRenderer, label, x + 7, y + 6, WHITE, false);
    }
}
