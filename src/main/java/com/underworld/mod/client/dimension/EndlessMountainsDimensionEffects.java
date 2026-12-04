package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Endless Mountains: the light of image-15 - a clear deep blue overhead, a violet band low
 * down, and a washed silvery haze where the hills meet the sky, which is the whole mood of that
 * photograph. The fog is that same haze colour, so distance simply dissolves into it.
 */
public class EndlessMountainsDimensionEffects extends DimensionSpecialEffects {
    private static final GradientSky.Stop[] SKY = {
            new GradientSky.Stop(0.00F, 0.80F, 0.82F, 0.88F),
            new GradientSky.Stop(0.12F, 0.72F, 0.70F, 0.84F),
            new GradientSky.Stop(0.28F, 0.56F, 0.58F, 0.82F),
            new GradientSky.Stop(0.55F, 0.34F, 0.44F, 0.78F),
            new GradientSky.Stop(1.00F, 0.16F, 0.28F, 0.66F)
    };

    public EndlessMountainsDimensionEffects() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.76D, 0.78D, 0.86D);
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
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        GradientSky.render(poseStack, SKY, 28, 16, 150.0F);
        return true;
    }
}
