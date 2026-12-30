package com.xevora.hand.mixin;

import com.xevora.hand.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow
    private void renderArmHoldingItem(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                                      float equipProgress, float swingProgress, Arm arm) {}

    @Unique private Config.HandSet xevora$set = new Config.HandSet();
    @Unique private int xevora$side = 1;

    // Posisi ujung tangan yang terakhir digambar (ruang kamera).
    @Unique private boolean xevora$capture;
    @Unique private Vector3f xevora$grip;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void xevora$start(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        xevora$side = arm == Arm.RIGHT ? 1 : -1;
        xevora$set = arm == Arm.RIGHT ? Config.data.right : Config.data.left;
        if (!Config.data.enabled) return;

        Config.HandSet s = xevora$set;
        float px = xevora$side * 0.56f, py = -0.52f, pz = -0.72f;
        matrices.translate(xevora$side * s.x, s.y, s.z);
        matrices.translate(px, py, pz);
        matrices.scale(s.size, s.size, s.size);
        matrices.translate(-px, -py, -pz);

        if (Config.data.armWithItem && !item.isEmpty() && !item.isOf(Items.FILLED_MAP)
                && !player.isInvisible() && !player.isUsingSpyglass()) {
            xevora$grip = null;
            xevora$capture = true;
            matrices.push();
            renderArmHoldingItem(matrices, consumers, light, equip, swing, arm);
            matrices.pop();
            xevora$capture = false;

            // Tempelkan item ke ujung tangan. Saat item sedang dipakai (makan, panah,
            // tameng) posisinya dibiarkan supaya animasinya tidak rusak.
            boolean using = player.isUsingItem() && player.getActiveHand() == hand;
            if (xevora$grip != null && !using) {
                float root = MathHelper.sqrt(swing);
                Vector3f anchor = matrices.peek().getPositionMatrix().transformPosition(new Vector3f(
                        px - xevora$side * 0.4f * MathHelper.sin(root * (float) Math.PI),
                        py - 0.6f * equip + 0.2f * MathHelper.sin(root * (float) Math.PI * 2),
                        pz - 0.2f * MathHelper.sin(swing * (float) Math.PI)));
                Vector3f d = new Vector3f(xevora$grip).sub(anchor);
                matrices.peek().getPositionMatrix().translateLocal(d.x, d.y, d.z);
            }
        }
        // Geseran tambahan khusus item.
        matrices.peek().getPositionMatrix().translateLocal(xevora$side * s.itemX, s.itemY, s.itemZ);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void xevora$end(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }

    // Panjang dan tebal lengan: diterapkan tepat sebelum model lengan digambar.
    @Inject(method = "renderArmHoldingItem", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderRightArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderLeftArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/client/network/AbstractClientPlayerEntity;)V")
    })
    private void xevora$arm(MatrixStack matrices, VertexConsumerProvider consumers, int light,
            float equip, float swing, Arm arm, CallbackInfo ci) {
        if (!Config.data.enabled) return;
        Config.HandSet s = arm == Arm.RIGHT ? Config.data.right : Config.data.left;
        float center = (arm == Arm.RIGHT ? -6f : 6f) / 16f;
        matrices.translate(center, 0, 0);
        matrices.scale(s.width, s.length, s.width);
        matrices.translate(-center, 0, 0);
        if (xevora$capture) {
            // 11/16 = daerah genggaman, ikut panjang dan tebal lengan.
            xevora$grip = matrices.peek().getPositionMatrix()
                    .transformPosition(new Vector3f(center, 11f / 16f, 0));
        }
    }
}
