package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * House in Plains: the sky of image-55 - a hard, saturated blue at the top of the frame,
 * washing out to a pale almost-white band where the field meets it, no sun, no cloud, and the
 * fog exactly that same horizon white.
 */
public class HouseInPlainsDimensionEffects extends DimensionSpecialEffects {
    /** Taken off the reference: pale band at the horizon, deep blue overhead. */
    private static final GradientSky.Stop[] SKY = {
            new GradientSky.Stop(0.00F, 0.86F, 0.91F, 0.97F),
            new GradientSky.Stop(0.10F, 0.66F, 0.80F, 0.95F),
            new GradientSky.Stop(0.30F, 0.36F, 0.60F, 0.90F),
            new GradientSky.Stop(0.60F, 0.20F, 0.44F, 0.82F),
            new GradientSky.Stop(1.00F, 0.13F, 0.35F, 0.74F)
    };

    public HouseInPlainsDimensionEffects() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.86D, 0.90D, 0.95D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        return false;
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
        GradientSky.render(poseStack, SKY, 28, 16, 140.0F);
        return true;
    }
}
