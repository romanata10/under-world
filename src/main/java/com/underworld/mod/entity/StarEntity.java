package com.underworld.mod.entity;

import com.underworld.mod.registry.ModEffects;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The star.
 *
 * <p>Not a block and not a light: a small living point of white light that hangs in the air,
 * drifts a little, spins slowly and waits. Somebody walks into it, the world turns white for
 * five seconds with one long piercing ring - and the star is gone.
 *
 * <p>It is a real {@link Mob} so that it can be spawned, saved, tracked by name tags and
 * found with {@code /underworld spawn star}; it never moves under its own power, never
 * fights, never takes damage, and cannot be pushed.
 */
public class StarEntity extends Mob {
    private static final int DEFAULT_LIFE = 2400;

    /** How long this star has existed, in ticks. */
    private int lifeTicks;
    private int touchedCooldown;

    public StarEntity(EntityType<? extends StarEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setPersistenceRequired();
        this.setInvulnerable(true);
        this.xpReward = 0;
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        // Nothing. A star does nothing at all.
    }

    /** A star that never fades, used when one is placed on purpose. */
    /** How close a player has to be for the star to fire. */
    public static final double TRIGGER_RADIUS = 2.6D;

    public StarEntity makePersistentStar() {
        this.lifeTicks = -1000000;
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        if (this.level().isClientSide) {
            this.spawnClientParticles();
            return;
        }
        if (this.touchedCooldown > 0) {
            this.touchedCooldown--;
        }
        this.lifeTicks++;
        if (this.lifeTicks > 1_000_000) {
            this.discard();
            return;
        }
        if (this.lifeTicks > DEFAULT_LIFE
                && this.level().getNearestPlayer(this, 128.0D) == null) {
            this.discard();
            return;
        }
        if (this.level() instanceof ServerLevel serverLevel && this.tickCount % 3 == 0) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.25D, this.getZ(),
                    3, 0.22D, 0.22D, 0.22D, 0.005D);
        }
        if (this.touchedCooldown == 0) {
            for (Player player : this.level().players()) {
                if (player.isSpectator() || !player.isAlive() || player.isCreative()) {
                    continue;
                }
                // "walk up to it": the star sits a couple of blocks above the ground, so the
                // check is reach, not a hitbox intersection - it used to need a jump.
                if (this.distanceTo(player) <= TRIGGER_RADIUS) {
                    this.touchedBy(player);
                    break;
                }
            }
        }
    }

    private void spawnClientParticles() {
        if (this.random.nextInt(4) != 0) {
            return;
        }
        this.level().addParticle(ParticleTypes.END_ROD,
                this.getX() + (this.random.nextDouble() - 0.5D) * 0.35D,
                this.getY() + 0.2D + (this.random.nextDouble() - 0.5D) * 0.35D,
                this.getZ() + (this.random.nextDouble() - 0.5D) * 0.35D,
                0.0D, 0.004D, 0.0D);
    }

    private void touchedBy(Player player) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.touchedCooldown = 40;
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.addEffect(new MobEffectInstance(ModEffects.FLASH.get(), 100, 0, false, false, true));
            serverLevel.playSound(null, serverPlayer.blockPosition(), ModSounds.FLASH_RING.get(),
                    SoundSource.PLAYERS, 1.0F, 2.0F);
        }
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(),
                40, 0.4D, 0.4D, 0.4D, 0.12D);
        serverLevel.sendParticles(ParticleTypes.FIREWORK, this.getX(), this.getY(), this.getZ(),
                18, 0.3D, 0.3D, 0.3D, 0.06D);
        this.discard();
    }

    /** A slow, permanent spin, plus a shallow bob. */
    public float renderSpin(float partialTick) {
        return (this.tickCount + partialTick) * 1.6F;
    }

    public float renderBob(float partialTick) {
        return (float) Math.sin((this.tickCount + partialTick) * 0.07D) * 0.12F;
    }

    public Vec3 renderOffset(float partialTick) {
        return new Vec3(0.0D, renderBob(partialTick), 0.0D);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Light does not take damage. Hitting it just makes it flicker and move on.
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(),
                    12, 0.25D, 0.25D, 0.25D, 0.02D);
        }
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StarLife", this.lifeTicks);
        tag.putBoolean("StarPersistent", this.isPersistenceRequired());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lifeTicks = tag.getInt("StarLife");
    }
}
