package com.underworld.mod.client.dimension;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

public class OldCityDimensionEffects extends DimensionSpecialEffects {
    public OldCityDimensionEffects() {
        super(Float.NaN, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.84D, 0.87D, 0.90D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }
}
