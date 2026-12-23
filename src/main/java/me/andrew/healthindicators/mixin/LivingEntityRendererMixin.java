package me.andrew.healthindicators.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.andrew.healthindicators.Config;
import me.andrew.healthindicators.HealthRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("RETURN")
    )
    private void renderHealthText(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (!Config.getRenderingEnabled()) return;
        if (!(state instanceof AvatarRenderState avatarState)) return;

        float health = ((HealthRenderState) avatarState).healthindicators$getHealth();
        if (Float.isNaN(health)) return;

        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer != null && avatarState.id == localPlayer.getId()) return;

        poseStack.pushPose();
        poseStack.translate(0.0F, avatarState.boundingBoxHeight + 0.5F, 0.0F);
        if (avatarState.nameTag != null || avatarState.scoreText != null) {
            poseStack.translate(0.0F, 9.0F * 1.15F * 0.025F, 0.0F);
        }

        poseStack.rotate(camera.orientation);
        poseStack.scale(0.025F, -0.025F, 0.025F);
        poseStack.translate(0.0F, -Config.getHeartOffset(), 0.0F);

        Font font = Minecraft.getInstance().font;
        String text = formatHearts(health / 2.0F);
        FormattedCharSequence sequence = FormattedCharSequence.forward(text, Style.EMPTY);
        float x = -font.width(sequence) / 2.0F;

        collector.submitText(poseStack, x, 0.0F, sequence, true, Font.DisplayMode.NORMAL, 15728880, 0xFFFF5555, 0, 0);
        poseStack.popPose();
    }

    @Unique
    private static String formatHearts(float hearts) {
        if (hearts == (int) hearts) {
            int whole = (int) hearts;
            return whole + (whole == 1 ? " Heart" : " Hearts");
        }
        return String.format(Locale.ROOT, "%.1f Hearts", hearts);
    }
}
