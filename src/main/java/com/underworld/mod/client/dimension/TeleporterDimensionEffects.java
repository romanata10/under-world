package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Teleporter: image-60 is an over-exposed photograph of a staircase floating in cumulus - a
 * hard electric blue at the very top, a blown-out white band around the horizon, and a warm
 * amber glow behind the clouds where the sun is hiding. The fog is that white.
 */
public class TeleporterDimensionEffects extends DimensionSpecialEffects {
    private static final GradientSky.Stop[] SKY = {
            new GradientSky.Stop(0.00F, 0.99F, 0.99F, 1.00F),
            new GradientSky.Stop(0.10F, 0.94F, 0.95F, 0.99F),
            new GradientSky.Stop(0.22F, 0.80F, 0.86F, 0.98F),
            new GradientSky.Stop(0.45F, 0.52F, 0.70F, 0.96F),
            new GradientSky.Stop(0.75F, 0.32F, 0.56F, 0.92F),
            new GradientSky.Stop(1.00F, 0.24F, 0.48F, 0.90F)
    };

    public TeleporterDimensionEffects() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.95D, 0.96D, 0.98D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        // the whole point of this dimension is that you are inside the clouds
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
        GradientSky.render(poseStack, SKY, 28, 18, 130.0F);
        return true;
    }
}
