package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Sky House: the reference corridor is lit by its ceiling panels and by the framed pictures of
 * sky on the walls, so the sky outside is a flat, soft blue with low cloud - the sky <em>of
 * those photographs</em>, not a real sky with a sun in it. The fog is the same pale blue.
 */
public class SkyHouseDimensionEffects extends DimensionSpecialEffects {
    private static final GradientSky.Stop[] SKY = {
            new GradientSky.Stop(0.00F, 0.90F, 0.95F, 1.00F),
            new GradientSky.Stop(0.18F, 0.72F, 0.86F, 0.99F),
            new GradientSky.Stop(0.42F, 0.46F, 0.70F, 0.96F),
            new GradientSky.Stop(0.72F, 0.30F, 0.56F, 0.92F),
            new GradientSky.Stop(1.00F, 0.22F, 0.44F, 0.86F)
    };

    public SkyHouseDimensionEffects() {
        super(192.0F, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.62D, 0.79D, 0.97D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        // through the missing ceiling panels you are looking at real cloud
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
        GradientSky.render(poseStack, SKY, 26, 14, 120.0F);
        return true;
    }
}
