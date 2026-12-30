package com.xevora.hand;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class SettingsScreen extends Screen {
    private static boolean editLeft;
    private static boolean editItem;
    private int row;

    public SettingsScreen() { super(Text.literal("XEVORA Hand")); }

    @Override
    protected void init() {
        row = 20;
        Config.HandSet s = editLeft ? Config.data.left : Config.data.right;
        button("Mengatur: tangan " + (editLeft ? "KIRI" : "KANAN"), () -> editLeft = !editLeft);
        button("Halaman: " + (editItem ? "ITEM" : "TANGAN"), () -> editItem = !editItem);
        if (editItem) {
            slider("Item Kiri / Kanan", s.itemX, -1, 1, v -> s.itemX = v);
            slider("Item Turun / Naik", s.itemY, -1, 1, v -> s.itemY = v);
            slider("Dekat / Jauh item", s.itemZ, -1, 1, v -> s.itemZ = -v);
        } else {
            slider("Kiri / Kanan", s.x, -1, 1, v -> s.x = v);
            slider("Turun / Naik", s.y, -1, 1, v -> s.y = v);
            slider("Dekat / Jauh", s.z, -1, 1, v -> s.z = -v);
            slider("Ukuran", s.size, 0.2f, 1.5f, v -> s.size = v);
            slider("Panjang lengan", s.length, 0.4f, 2f, v -> s.length = v);
            slider("Tebal lengan", s.width, 0.3f, 1.5f, v -> s.width = v);
        }
        button("Tangan saat pegang item: " + onOff(Config.data.armWithItem),
                () -> Config.data.armWithItem = !Config.data.armWithItem);
        button("Mod: " + onOff(Config.data.enabled), () -> Config.data.enabled = !Config.data.enabled);
        button("Reset tangan ini", () -> {
            if (editLeft) Config.data.left = new Config.HandSet();
            else Config.data.right = new Config.HandSet();
        });
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void button(String label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            clearAndInit();
        }).dimensions(8, row, 170, 20).build());
        row += 21;
    }

    private void slider(String name, float current, float min, float max, Consumer<Float> set) {
        // Untuk "Dekat / Jauh" nilai z disimpan negatif (menjauh).
        float shown = name.startsWith("Dekat") ? -current : current;
        addDrawableChild(new SliderWidget(8, row, 170, 20, Text.empty(), (shown - min) / (max - min)) {
            { updateMessage(); }
            private float get() { return min + (float) value * (max - min); }
            @Override protected void updateMessage() {
                setMessage(Text.literal(name + ": " + String.format("%.2f", get())));
            }
            @Override protected void applyValue() { set.accept(get()); }
        });
        row += 21;
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        // Tanpa latar gelap supaya perubahan tangan langsung terlihat.
        c.drawTextWithShadow(textRenderer, title, 8, 6, 0xFFFFFF);
        super.render(c, mouseX, mouseY, delta);
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
