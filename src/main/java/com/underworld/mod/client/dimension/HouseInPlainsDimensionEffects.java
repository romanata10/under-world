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

/**
 * House in Plains: the reference photograph's sky - a hard, saturated blue at the top of the
 * frame fading to a pale, almost white band at the horizon, no visible sun, no visible cloud
 * except a few flat streaks. The fog is that same horizon white.
 */
public class HouseInPlainsDimensionEffects extends DimensionSpecialEffects {
    public HouseInPlainsDimensionEffects() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        // the horizon band of the photograph
        return new Vec3(0.86D, 0.92D, 0.98D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        // the reference has three thin streaks of cloud and nothing else
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture,
                                     double camX, double camY, double camZ) {
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f mat = poseStack.last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        int slices = 24;
        int stacks = 12;
        float radius = 140.0F;
        for (int st = 0; st < stacks; st++) {
            float v0 = (float) st / stacks;
            float v1 = (float) (st + 1) / stacks;
            float phi0 = (v0 - 0.5F) * Mth.PI;
            float phi1 = (v1 - 0.5F) * Mth.PI;
            float y0 = Mth.sin(phi0) * radius;
            float y1 = Mth.sin(phi1) * radius;
            float r0 = Mth.cos(phi0) * radius;
            float r1 = Mth.cos(phi1) * radius;
            // zenith deep blue, horizon pale
            float t0 = Mth.clamp((y0 / radius + 0.15F) / 1.15F, 0.0F, 1.0F);
            float t1 = Mth.clamp((y1 / radius + 0.15F) / 1.15F, 0.0F, 1.0F);
            float[] c0 = skyColor(t0);
            float[] c1 = skyColor(t1);
            for (int sl = 0; sl < slices; sl++) {
                float a0 = (float) sl / slices * Mth.TWO_PI;
                float a1 = (float) (sl + 1) / slices * Mth.TWO_PI;
                float x00 = Mth.cos(a0) * r0, z00 = Mth.sin(a0) * r0;
                float x10 = Mth.cos(a1) * r0, z10 = Mth.sin(a1) * r0;
                float x01 = Mth.cos(a0) * r1, z01 = Mth.sin(a0) * r1;
                float x11 = Mth.cos(a1) * r1, z11 = Mth.sin(a1) * r1;
                b.vertex(mat, x00, y0, z00).color(c0[0], c0[1], c0[2], 1.0F).endVertex();
                b.vertex(mat, x10, y0, z10).color(c0[0], c0[1], c0[2], 1.0F).endVertex();
                b.vertex(mat, x11, y1, z11).color(c1[0], c1[1], c1[2], 1.0F).endVertex();
                b.vertex(mat, x01, y1, z01).color(c1[0], c1[1], c1[2], 1.0F).endVertex();
            }
        }
        BufferUploader.drawWithShader(b.end());

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return true;
    }

    /** 0 = horizon, 1 = zenith, taken from the reference photo's own gradient. */
    private static float[] skyColor(float t) {
        float r = Mth.lerp(t, 0.90F, 0.13F);
        float g = Mth.lerp(t, 0.95F, 0.42F);
        float bl = Mth.lerp(t, 1.00F, 0.86F);
        return new float[]{r, g, bl};
    }
}
