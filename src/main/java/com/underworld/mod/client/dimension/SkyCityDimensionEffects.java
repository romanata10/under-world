package com.underworld.mod.client.dimension;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

public class SkyCityDimensionEffects extends DimensionSpecialEffects {
    public SkyCityDimensionEffects() {
        super(192.0F, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.68D, 0.85D, 1.00D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }
}
