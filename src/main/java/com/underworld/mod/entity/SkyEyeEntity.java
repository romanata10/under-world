package com.underworld.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * "sky eye": the resident of the Sky House.
 *
 * <p>Perfectly passive - he floats, watches and never lifts a wing. Hit him and he defends
 * himself, and he may drop an {@code Eye}, the one thing that can blind somebody.
 */
public class SkyEyeEntity extends AbstractWatcherEntity {

    public SkyEyeEntity(EntityType<? extends SkyEyeEntity> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractWatcherEntity.watcherAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D);
    }

    @Override
    protected int maxLifeTicks() {
        // he lives here; he does not fade out
        return Integer.MAX_VALUE / 2;
    }

    /** Never runs from a player - he has nowhere to run and no reason to. */
    @Override
    protected double fleeDistance() {
        return 0.0D;
    }

    @Override
    protected void onServerTick(int life) {
        // a slow, bored drift, and nothing else
        if (life % 20 == 0 && this.getTarget() != null && !this.getTarget().isAlive()) {
            this.setTarget(null);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide && source.getEntity() instanceof LivingEntity attacker) {
            // he only fights back against whoever started it
            this.setTarget(attacker);
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.6D, this.getZ(),
                    30, 0.6D, 0.6D, 0.6D, 0.03D);
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        // the Eye is meant to be a find, not a farm: one in three
        if (this.random.nextFloat() < 0.34F + looting * 0.06F) {
            this.spawnAtLocation(new ItemStack(
                    com.underworld.mod.registry.ModItems.EYE.get()));
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH,
                        SoundSource.NEUTRAL, 0.8F, 1.4F);
            }
        }
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }
}
