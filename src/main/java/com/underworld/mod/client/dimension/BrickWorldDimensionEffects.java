package com.underworld.mod.client.dimension;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Classic bright daytime sky with white clouds for "the other brick world" matching old Roblox.
 */
public class BrickWorldDimensionEffects extends DimensionSpecialEffects {
    public BrickWorldDimensionEffects() {
        super(148.0F, true, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return new Vec3(0.76D, 0.88D, 0.99D);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }
}
