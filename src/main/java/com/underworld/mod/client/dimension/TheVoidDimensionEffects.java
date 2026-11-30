package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Random;

/**
 * Pure pitch-black starry void sky for "the void" dimension matching the reference aesthetic.
 */
public class TheVoidDimensionEffects extends DimensionSpecialEffects {
    private static final int STAR_COUNT = 650;
    private static final float[][] STARS = new float[STAR_COUNT][7];

    static {
        Random rng = new Random(0x746865766F6964L);
        for (int i = 0; i < STAR_COUNT; i++) {
            float u = rng.nextFloat() * 2.0F - 1.0F;
            float theta = rng.nextFloat() * Mth.TWO_PI;
            float s = Mth.sqrt(Math.max(0.0F, 1.0F - u * u));
            // Keep stars mostly above and slightly below horizon in pitch-black space
            float vx = s * Mth.cos(theta);
            float vy = Math.abs(u) * 0.92F + 0.04F;
            if (rng.nextFloat() < 0.14F) {
                vy = -vy * 0.35F;
            }
            float vz = s * Mth.sin(theta);
            float size = 0.25F + rng.nextFloat() * 0.55F;
            float tint = rng.nextFloat();
            float r = tint < 0.15F ? 0.72F : (tint > 0.88F ? 1.00F : 0.96F);
            float g = tint < 0.15F ? 0.85F : (tint > 0.88F ? 0.92F : 0.97F);
            float b = tint < 0.15F ? 1.00F : (tint > 0.88F ? 0.78F : 1.00F);
            STARS[i] = new float[]{vx, vy, vz, size, r, g, b};
        }
    }

    public TheVoidDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.01D, 0.01D, 0.015D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture,
                                     double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        RenderSystem.clearColor(0.005F, 0.005F, 0.010F, 1.0F);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f mat = poseStack.last().pose();
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // Full closed pitch-black void sky sphere (no gap at zenith)
        int slices = 16;
        int stacks = 8;
        float rad = 135.0F;
        for (int st = 0; st < stacks; st++) {
            float phi0 = -Mth.HALF_PI + ((float) st / stacks) * Mth.PI;
            float phi1 = -Mth.HALF_PI + ((float) (st + 1) / stacks) * Mth.PI;
            float y0 = Mth.sin(phi0) * rad, r0 = Mth.cos(phi0) * rad;
            float y1 = Mth.sin(phi1) * rad, r1 = Mth.cos(phi1) * rad;
            for (int sl = 0; sl < slices; sl++) {
                float a0 = (float) sl / slices * Mth.TWO_PI;
                float a1 = (float) (sl + 1) / slices * Mth.TWO_PI;
                float x00 = Mth.cos(a0) * r0, z00 = Mth.sin(a0) * r0;
                float x10 = Mth.cos(a1) * r0, z10 = Mth.sin(a1) * r0;
                float x01 = Mth.cos(a0) * r1, z01 = Mth.sin(a0) * r1;
                float x11 = Mth.cos(a1) * r1, z11 = Mth.sin(a1) * r1;
                builder.vertex(mat, x00, y0, z00).color(0.005F, 0.005F, 0.010F, 1.0F).endVertex();
                builder.vertex(mat, x10, y0, z10).color(0.005F, 0.005F, 0.010F, 1.0F).endVertex();
                builder.vertex(mat, x11, y1, z11).color(0.005F, 0.005F, 0.010F, 1.0F).endVertex();
                builder.vertex(mat, x01, y1, z01).color(0.005F, 0.005F, 0.010F, 1.0F).endVertex();
            }
        }

        // Sharp pinpoint stars across the black sky
        float dist = 105.0F;
        for (float[] star : STARS) {
            Vector3f dir = new Vector3f(star[0], star[1], star[2]).normalize();
            Vector3f up = Math.abs(dir.y) > 0.9F ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
            Vector3f right = new Vector3f(dir).cross(up).normalize().mul(star[3]);
            Vector3f perpUp = new Vector3f(right).cross(dir).normalize().mul(star[3]);
            Vector3f center = new Vector3f(dir).mul(dist);

            float r = star[4], g = star[5], b = star[6];
            builder.vertex(mat, center.x - right.x - perpUp.x, center.y - right.y - perpUp.y, center.z - right.z - perpUp.z)
                    .color(r, g, b, 0.95F).endVertex();
            builder.vertex(mat, center.x + right.x - perpUp.x, center.y + right.y - perpUp.y, center.z + right.z - perpUp.z)
                    .color(r, g, b, 0.95F).endVertex();
            builder.vertex(mat, center.x + right.x + perpUp.x, center.y + right.y + perpUp.y, center.z + right.z + perpUp.z)
                    .color(r, g, b, 0.95F).endVertex();
            builder.vertex(mat, center.x - right.x + perpUp.x, center.y - right.y + perpUp.y, center.z - right.z + perpUp.z)
                    .color(r, g, b, 0.95F).endVertex();
        }
        BufferUploader.drawWithShader(builder.end());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        return true;
    }
}
