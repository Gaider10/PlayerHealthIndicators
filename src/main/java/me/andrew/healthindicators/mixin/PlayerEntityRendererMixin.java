package me.andrew.healthindicators.mixin;

import me.andrew.healthindicators.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    public PlayerEntityRendererMixin(EntityRendererFactory.Context ctx, PlayerEntityModel<AbstractClientPlayerEntity> model, float shadowRadius) {
        super(ctx, model, shadowRadius);
    }

    @Inject(
            method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("RETURN")
    )
    public void renderHealth(AbstractClientPlayerEntity abstractClientPlayerEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int light, CallbackInfo ci) {
        if (!Config.getRenderingEnabled()) return;

        if (!shouldRenderHeartsForEntity(abstractClientPlayerEntity)) return;

        matrixStack.push();

        double d = this.dispatcher.getSquaredDistanceToCamera(abstractClientPlayerEntity);

        matrixStack.translate(0, abstractClientPlayerEntity.getHeight() + 0.5f, 0);
        if (this.hasLabel(abstractClientPlayerEntity) && d <= 4096.0) {
            matrixStack.translate(0.0D, 9.0F * 1.15F * 0.025F, 0.0D);
            if (d < 100.0 && abstractClientPlayerEntity.getScoreboard().getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME) != null) {
                matrixStack.translate(0.0D, 9.0F * 1.15F * 0.025F, 0.0D);
            }
        }

        matrixStack.multiply(this.dispatcher.getRotation());
//            matrixStack.multiply(Vector3f.POSITIVE_X.getDegreesQuaternion(mc.gameRenderer.getCamera().getPitch()));

        float pixelSize = 0.025F;
        // Flip Y so the text is drawn right side up on the camera-facing billboard.
        matrixStack.scale(pixelSize, -pixelSize, pixelSize);
        matrixStack.translate(0, -Config.getHeartOffset(), 0);

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        String heartsText = formatHearts(abstractClientPlayerEntity.getHealth() / 2.0F);

        Matrix4f model = matrixStack.peek().getPositionMatrix();
        float x = -textRenderer.getWidth(heartsText) / 2.0F;
        textRenderer.draw(heartsText, x, 0, 0xFFFF5555, true, model, vertexConsumerProvider, TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);

        matrixStack.pop();
    }

    @Unique
    private static boolean shouldRenderHeartsForEntity(Entity entity) {
        if (entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
            return !abstractClientPlayerEntity.isMainPlayer();
        }

        return false;
    }

    @Unique
    private static String formatHearts(float hearts) {
        if (hearts == MathHelper.floor(hearts)) {
            int whole = (int) hearts;
            return whole + (whole == 1 ? " Heart" : " Hearts");
        }
        return String.format(Locale.ROOT, "%.1f Hearts", hearts);
    }
}
