package com.underworld.mod.client.dimension;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CoralReefDimensionEffects extends DimensionSpecialEffects {
    public CoralReefDimensionEffects() {
        super(192.0F, true, SkyType.NORMAL, false, false);
    }

    public static float getNightFactor(ClientLevel level, float partialTick) {
        float sunAngle = level.getTimeOfDay(partialTick);
        float cos = Mth.cos(sunAngle * ((float) Math.PI * 2F));
        return Mth.clamp((-cos + 0.1F) * 2.5F, 0.0F, 1.0F);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 skyColor, float sunHeight) {
        return new Vec3(
                Mth.lerp(Mth.clamp(sunHeight, 0.0F, 1.0F), 0.02D, 0.42D),
                Mth.lerp(Mth.clamp(sunHeight, 0.0F, 1.0F), 0.06D, 0.78D),
                Mth.lerp(Mth.clamp(sunHeight, 0.0F, 1.0F), 0.12D, 0.92D)
        );
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }
}
