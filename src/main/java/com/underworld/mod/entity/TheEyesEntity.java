package com.underworld.mod.entity;

import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * "the eyes": a pair of eyes hanging in the sky, or far away over the horizon.
 *
 * <p>He watches. If you walk up to him he is simply gone - there is nothing to fight, and
 * hitting him does nothing but make him leave faster.
 */
public class TheEyesEntity extends AbstractWatcherEntity {

    public TheEyesEntity(EntityType<? extends TheEyesEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLifeTicks() {
        return 3600;
    }

    @Override
    protected double fleeDistance() {
        return 20.0D;
    }

    @Override
    protected void onPlayerTooClose(Player player) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + this.getBbHeight() * 0.5D,
                    this.getZ(), 24, 0.6D, 0.9D, 0.6D, 0.02D);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.EYES_OF_FUN_SPOT.get(),
                    SoundSource.AMBIENT, 0.9F, 0.55F);
        }
        this.discard();
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        // Nothing you can do to it. Being noticed is enough to make it leave.
        if (!this.level().isClientSide) {
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.8D, this.getZ(),
                        18, 0.5D, 0.7D, 0.5D, 0.02D);
            }
            this.discard();
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return true;
    }
}
