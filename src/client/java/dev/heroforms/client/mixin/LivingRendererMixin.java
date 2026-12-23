package dev.heroforms.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.heroforms.HeroForms;
import dev.heroforms.client.HeroModel;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingRendererMixin {
    @Unique
    private static final RenderStateDataKey<Boolean> HERO = RenderStateDataKey.create(() -> "heroforms");

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void heroforms$extract(LivingEntity entity, LivingEntityRenderState state, float delta, CallbackInfo ci) {
        state.setData(HERO, entity instanceof Player && entity.getAttachedOrElse(HeroForms.ACTIVE, false));
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void heroforms$submit(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if (Boolean.TRUE.equals(state.getData(HERO)) && !state.isInvisible) {
            HeroModel.render(state, pose, collector);
            ci.cancel();
        }
    }
}
