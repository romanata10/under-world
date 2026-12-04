package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * A hand-painted sky dome for the four reference dimensions.
 *
 * <p>Vanilla draws its sky with the sun, moon and stars attached to it, which is wrong for every
 * one of these places: the field of image-55 has no sun at all, the corridor of image-56 has no
 * sky at all, the staircase of image-60 hangs in flat over-exposed cloud, and the hills of
 * image-15 sit under a violet-grey bank of haze. So each of them gets its own vertical gradient,
 * painted band by band from a handful of stops taken from the reference photographs.
 */
public final class GradientSky {

    /** A sky is a list of these: height (0 = horizon, 1 = zenith) and colour. */
    public record Stop(float at, float r, float g, float b) {
    }

    private GradientSky() {
    }

    public static void render(PoseStack poseStack, Stop[] stops, int slices, int stacks, float radius) {
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f mat = poseStack.last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int st = 0; st < stacks; st++) {
            float v0 = (float) st / stacks;
            float v1 = (float) (st + 1) / stacks;
            float phi0 = (v0 - 0.5F) * Mth.PI;
            float phi1 = (v1 - 0.5F) * Mth.PI;
            float y0 = Mth.sin(phi0) * radius;
            float y1 = Mth.sin(phi1) * radius;
            float r0 = Mth.cos(phi0) * radius;
            float r1 = Mth.cos(phi1) * radius;
            // 0 at the horizon, 1 straight up
            float t0 = Mth.clamp((y0 / radius + 0.12F) / 1.12F, 0.0F, 1.0F);
            float t1 = Mth.clamp((y1 / radius + 0.12F) / 1.12F, 0.0F, 1.0F);
            float[] c0 = sample(stops, t0);
            float[] c1 = sample(stops, t1);
            for (int sl = 0; sl < slices; sl++) {
                float a0 = (float) sl / slices * Mth.TWO_PI;
                float a1 = (float) (sl + 1) / slices * Mth.TWO_PI;
                float x00 = Mth.cos(a0) * r0;
                float z00 = Mth.sin(a0) * r0;
                float x10 = Mth.cos(a1) * r0;
                float z10 = Mth.sin(a1) * r0;
                float x01 = Mth.cos(a0) * r1;
                float z01 = Mth.sin(a0) * r1;
                float x11 = Mth.cos(a1) * r1;
                float z11 = Mth.sin(a1) * r1;
                b.vertex(mat, x00, y0, z00).color(c0[0], c0[1], c0[2], 1.0F).endVertex();
                b.vertex(mat, x10, y0, z10).color(c0[0], c0[1], c0[2], 1.0F).endVertex();
                b.vertex(mat, x11, y1, z11).color(c1[0], c1[1], c1[2], 1.0F).endVertex();
                b.vertex(mat, x01, y1, z01).color(c1[0], c1[1], c1[2], 1.0F).endVertex();
            }
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    /** Sample the stop list at {@code t}, interpolating between the two nearest stops. */
    public static float[] sample(Stop[] stops, float t) {
        if (t <= stops[0].at()) {
            return new float[]{stops[0].r(), stops[0].g(), stops[0].b()};
        }
        for (int i = 1; i < stops.length; i++) {
            Stop lo = stops[i - 1];
            Stop hi = stops[i];
            if (t <= hi.at()) {
                float f = (t - lo.at()) / Math.max(1.0E-5F, hi.at() - lo.at());
                return new float[]{Mth.lerp(f, lo.r(), hi.r()), Mth.lerp(f, lo.g(), hi.g()),
                        Mth.lerp(f, lo.b(), hi.b())};
            }
        }
        Stop last = stops[stops.length - 1];
        return new float[]{last.r(), last.g(), last.b()};
    }
}
