package com.underworld.mod.effect;

import com.underworld.mod.registry.ModDamageTypes;
import com.underworld.mod.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class JoyEffect extends MobEffect {
    public JoyEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF42C8);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return;
        }
        if (entity instanceof ServerPlayer player) {
            // Only works in Survival/Adventure — never affects Creative or Spectator
            if (player.isCreative() || player.isSpectator()) {
                player.removeEffect(ModEffects.JOY.get());
                return;
            }
            MobEffectInstance instance = player.getEffect(ModEffects.JOY.get());
            if (instance == null) {
                return;
            }
            int remaining = instance.getDuration();
            if (remaining <= 2) {
                // Inevitable lethal climax once the screen is completely consumed by balls
                player.hurt(ModDamageTypes.joy(player.level()), 99999.0F);
                return;
            }
            if (remaining % 20 == 0) {
                float dmg = 1.5F + amplifier * 0.5F + (remaining < 100 ? 1.0F : 0.0F);
                player.hurt(ModDamageTypes.joy(player.level()), dmg);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
