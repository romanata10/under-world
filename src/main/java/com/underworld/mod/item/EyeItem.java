package com.underworld.mod.item;

import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The Eye: a thrown eye that blinds whatever it touches.
 *
 * <p>Whoever it is - a player, a mob, a friend - stops dead for five seconds: blindness,
 * total darkness and a slowness that makes running away easy. Thrown by hand it flies
 * straight; right-clicked on nothing and it still flies, there is no aiming mode.
 */
public class EyeItem extends Item {
    /** The Eye needs two dozen seconds to become usable again. */
    public static final int COOLDOWN_TICKS = 20 * 24;
    private static final int BLIND_TICKS = 20 * 5;

    public EyeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.EYE_BLIND.get(), SoundSource.PLAYERS, 0.7F, 1.4F);
        if (!level.isClientSide) {
            ThrownEye eye = new ThrownEye(level, player);
            eye.setItem(stack.copyWithCount(1));
            eye.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.6F, 0.6F);
            level.addFreshEntity(eye);
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /** Applies the blinding darkness. Shared by the projectile and any direct hit. */
    public static void blind(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, BLIND_TICKS, 4, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, BLIND_TICKS, 0, false, false, true));
        target.setDeltaMovement(Vec3.ZERO);
        target.hurtMarked = true;
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SQUID_INK, target.getX(), target.getY() + 1.0D,
                    target.getZ(), 24, 0.4D, 0.6D, 0.4D, 0.03D);
            serverLevel.playSound(null, target.blockPosition(), ModSounds.EYE_BLIND.get(),
                    SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
    }

    /** Everything in a small bubble around the impact that can be blinded. */
    public static void blindAround(Level level, Vec3 at, LivingEntity source) {
        AABB box = AABB.ofSize(at, 4.0D, 4.0D, 4.0D);
        List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e.isAlive() && e != source);
        for (LivingEntity living : hit) {
            blind(living);
        }
    }

    /** A thrown egg that blinds instead of spawning a chicken. */
    public static class ThrownEye extends ThrownEgg {
        private boolean spent = false;

        public ThrownEye(Level level, LivingEntity thrower) {
            super(level, thrower);
        }

        public void setItem(ItemStack stack) {
            this.setItem(stack);
        }

        @Override
        protected void onHitEntity(net.minecraft.world.phys.EntityHitResult result) {
            if (spent) {
                return;
            }
            spent = true;
            if (result.getEntity() instanceof LivingEntity living) {
                blind(living);
            }
            blindAround(this.level(), this.position(), null);
            this.discard();
        }

        @Override
        protected void onHit(net.minecraft.world.phys.HitResult result) {
            if (result.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) {
                return;
            }
            if (spent) {
                return;
            }
            spent = true;
            blindAround(this.level(), this.position(), null);
            this.discard();
        }

        @Override
        public void tick() {
            super.tick();
            if (!this.level().isClientSide && this.tickCount > 100) {
                this.discard();
            }
        }
    }
}
