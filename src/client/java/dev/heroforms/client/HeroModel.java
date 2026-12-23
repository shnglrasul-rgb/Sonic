package dev.heroforms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.heroforms.HeroForms;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class HeroModel {
    private record Part(int texture, int limb, float x, float y, float z, float[] data) {}
    private static final Identifier[] TEXTURES = {
            HeroForms.id("textures/entity/hero0.png"), HeroForms.id("textures/entity/hero1.png")
    };
    private static List<Part> parts;

    private static List<Part> parts() {
        if (parts != null) return parts;
        List<Part> list = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(
                Minecraft.getInstance().getResourceManager().open(HeroForms.id("model/hero.bin"))))) {
            for (int n = in.readInt(); n > 0; n--) {
                int texture = in.readInt(), limb = in.readInt();
                float x = in.readFloat(), y = in.readFloat(), z = in.readFloat();
                float[] data = new float[in.readInt() * 8];
                for (int i = 0; i < data.length; i++) data[i] = in.readFloat();
                list.add(new Part(texture, limb, x, y, z, data));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return parts = list;
    }

    public static void render(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector) {
        float run = Math.min(state.walkAnimationSpeed, 1.0F);
        float swing = Mth.sin(state.walkAnimationPos * 0.6662F) * run * 55.0F;
        int light = state.lightCoords;
        int overlay = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        pose.pushPose();
        pose.scale(state.scale, state.scale, state.scale);
        pose.mulPose(Axis.YP.rotationDegrees(-state.bodyRot));
        pose.mulPose(Axis.XP.rotationDegrees(run * 12.0F));
        for (Part part : parts()) {
            pose.pushPose();
            pose.translate(part.x, part.y, part.z);
            switch (part.limb) {
                case 1, 2 -> {
                    float side = part.limb == 1 ? 1.0F : -1.0F;
                    pose.mulPose(Axis.XP.rotationDegrees(swing * side));
                    pose.mulPose(Axis.ZP.rotationDegrees(-68.0F * side));
                }
                case 3 -> pose.mulPose(Axis.XP.rotationDegrees(-swing));
                case 4 -> pose.mulPose(Axis.XP.rotationDegrees(swing));
                case 5 -> {
                    pose.mulPose(Axis.YP.rotationDegrees(-state.yRot));
                    pose.mulPose(Axis.XP.rotationDegrees(Mth.clamp(state.xRot, -30.0F, 30.0F) - run * 12.0F));
                }
                default -> {}
            }
            pose.translate(-part.x, -part.y, -part.z);
            float[] v = part.data;
            collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(TEXTURES[part.texture]), (matrix, buffer) -> {
                for (int i = 0; i < v.length; i += 8) {
                    buffer.addVertex(matrix, v[i], v[i + 1], v[i + 2])
                            .setColor(-1).setUv(v[i + 6], v[i + 7])
                            .setOverlay(overlay).setLight(light)
                            .setNormal(matrix, v[i + 3], v[i + 4], v[i + 5]);
                }
            });
            pose.popPose();
        }
        pose.popPose();
    }
}
