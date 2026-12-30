package xevora.craft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

public class XevoraCraft implements ClientModInitializer {
    public static KeyBinding zoom, menu;

    @Override
    public void onInitializeClient() {
        Config.load();
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.xevoracraft.zoom", GLFW.GLFW_KEY_C, "category.xevoracraft"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.xevoracraft.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "category.xevoracraft"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
        });
        HudRenderCallback.EVENT.register((ctx, delta) -> hud(ctx));
        WorldRenderEvents.BLOCK_OUTLINE.register((wc, o) -> {
            if (!Config.outline) return true;
            BlockPos pos = o.blockPos();
            int c = Config.rgb();
            for (Box b : o.blockState().getOutlineShape(wc.world(), pos, ShapeContext.of(o.entity())).getBoundingBoxes()) {
                WorldRenderer.drawBox(wc.matrixStack(), o.vertexConsumer(),
                        b.offset(pos.getX() - o.cameraX(), pos.getY() - o.cameraY(), pos.getZ() - o.cameraZ()),
                        (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f);
            }
            return false;
        });
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.hud || mc.player == null || mc.options.hudHidden || mc.options.debugEnabled) return;
        PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        BlockPos p = mc.player.getBlockPos();
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (Config.fps) lines.add("FPS " + mc.getCurrentFps());
        if (Config.clock) lines.add("Jam " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        if (Config.coords) {
            lines.add("XYZ " + p.getX() + " " + p.getY() + " " + p.getZ());
            lines.add("Arah " + mc.player.getHorizontalFacing().asString());
        }
        if (Config.ping) lines.add("Ping " + (e == null ? 0 : e.getLatency()) + " ms");
        if (lines.isEmpty()) return;
        ctx.fill(4, 4, 120, 8 + lines.size() * 11, 0x90000000);
        ctx.fill(4, 4, 6, 8 + lines.size() * 11, 0xFF000000 | Config.rgb());
        for (int i = 0; i < lines.size(); i++)
            ctx.drawTextWithShadow(mc.textRenderer, lines.get(i), 10, 8 + i * 11, 0xFFFFFF);
    }
}
