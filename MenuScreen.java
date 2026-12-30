package xevora.craft;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"HUD", "Tampilan", "Tentang"};
    private static int tab = 0;

    public MenuScreen() { super(Text.literal("Xevora Craft")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 100; }

    private String[] items() {
        if (tab == 0) return new String[]{"Tampilkan HUD", "FPS", "Jam", "Koordinat", "Ping"};
        if (tab == 1) return new String[]{"Outline blok", "Foto menu", "Warna: " + Config.NAMES[Config.color]};
        return new String[0];
    }

    private boolean value(int i) {
        if (tab == 0) return new boolean[]{Config.hud, Config.fps, Config.clock, Config.coords, Config.ping}[i];
        return i == 0 ? Config.outline : i == 1 ? Config.background : true;
    }

    private void click(int i) {
        if (tab == 0) {
            switch (i) {
                case 0 -> Config.hud = !Config.hud;
                case 1 -> Config.fps = !Config.fps;
                case 2 -> Config.clock = !Config.clock;
                case 3 -> Config.coords = !Config.coords;
                default -> Config.ping = !Config.ping;
            }
        } else if (i == 0) Config.outline = !Config.outline;
        else if (i == 1) Config.background = !Config.background;
        else Config.color = (Config.color + 1) % Config.COLORS.length;
        Config.save();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++)
            if (mx >= x + 6 && mx < x + 90 && my >= y + 44 + i * 22 && my < y + 62 + i * 22) { tab = i; return true; }
        for (int i = 0; i < items().length; i++)
            if (mx >= x + 108 && mx < x + 310 && my >= y + 34 + i * 28 && my < y + 58 + i * 28) { click(i); return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int x = left(), y = top(), accent = 0xFF000000 | Config.rgb();
        ctx.fill(x, y, x + 96, y + 200, 0xE0181820);
        ctx.drawBorder(x, y, 96, 200, 0x60FFFFFF);
        ctx.fill(x + 100, y, x + 320, y + 200, 0xE0181820);
        ctx.drawBorder(x + 100, y, 220, 200, 0x60FFFFFF);
        ctx.drawTextWithShadow(textRenderer, "XEVORA", x + 10, y + 12, accent);
        ctx.drawTextWithShadow(textRenderer, "Craft", x + 10, y + 24, 0xAAAAAA);
        for (int i = 0; i < TABS.length; i++) {
            if (i == tab) ctx.fill(x + 6, y + 44 + i * 22, x + 90, y + 62 + i * 22, 0x50FFFFFF);
            ctx.drawTextWithShadow(textRenderer, TABS[i], x + 14, y + 49 + i * 22, 0xFFFFFF);
        }
        ctx.drawTextWithShadow(textRenderer, TABS[tab], x + 108, y + 14, 0xFFFFFF);
        String[] items = items();
        for (int i = 0; i < items.length; i++) {
            int ry = y + 34 + i * 28;
            ctx.fill(x + 108, ry, x + 310, ry + 24, 0x30FFFFFF);
            ctx.drawTextWithShadow(textRenderer, items[i], x + 116, ry + 8, 0xFFFFFF);
            boolean on = value(i);
            ctx.fill(x + 280, ry + 6, x + 302, ry + 18, on ? accent : 0xFF555560);
            int knob = x + (on ? 291 : 281);
            ctx.fill(knob, ry + 7, knob + 10, ry + 17, 0xFFFFFFFF);
        }
        if (tab == 2) ctx.drawTextWithShadow(textRenderer, "Xevora Craft 1.0.0 - Fabric 1.20.1", x + 108, y + 40, 0xAAAAAA);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
