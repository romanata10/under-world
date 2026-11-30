package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public final class ModDamageTypes {
    public static final ResourceKey<DamageType> JOY =
            ResourceKey.create(Registries.DAMAGE_TYPE, UnderWorldMod.id("joy"));

    private ModDamageTypes() {}

    public static DamageSource joy(Level level) {
        return new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(JOY)
        );
    }
}
