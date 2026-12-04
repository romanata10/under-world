package com.underworld.mod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * "flash" - the screen goes pure white and a piercing ring fills the ears.
 *
 * <p>Purely sensory: nothing happens to the body. The white-out and the tone live in
 * {@code FlashOverlay} on the client, this class only owns the timer and the icon.
 */
public class FlashEffect extends MobEffect {
    public FlashEffect() {
        super(MobEffectCategory.HARMFUL, 0xF5F5FF);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // nothing to do: the whole effect is the client-side white-out
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false;
    }
}
