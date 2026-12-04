package com.underworld.mod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A watcher: hangs in the air, never moves toward you, and is gone the moment you get close.
 *
 * <p>Shared by "the eyes" and "sky eye" - the two differ only in temperament and what
 * happens when you touch them.
 */
public abstract class AbstractWatcherEntity extends PathfinderMob {
    /** How long it may hang around before quietly fading, in ticks. */
    protected static final int DEFAULT_LIFE = 2400;

    private static final EntityDataAccessor<Integer> DATA_LIFE =
            SynchedEntityData.defineId(AbstractWatcherEntity.class, EntityDataSerializers.INT);

    protected AbstractWatcherEntity(EntityType<? extends AbstractWatcherEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder watcherAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_LIFE, 0);
    }

    @Override
    protected void registerGoals() {
        // Deliberately empty: he only watches. No walking, no attacking.
    }

    public int getLifeTicks() {
        return this.entityData.get(DATA_LIFE);
    }

    protected void setLifeTicks(int ticks) {
        this.entityData.set(DATA_LIFE, ticks);
    }

    protected int maxLifeTicks() {
        return DEFAULT_LIFE;
    }

    /** Distance under which this watcher gives up and disappears. */
    protected double fleeDistance() {
        return 24.0D;
    }

    /** Bobbing halo, so he breathes instead of hanging like a sprite. */
    protected double bobHeight() {
        return Math.sin(this.tickCount * 0.06D) * 0.22D;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        if (this.level().isClientSide) {
            return;
        }
        int life = this.getLifeTicks() + 1;
        this.setLifeTicks(life);
        if (life > this.maxLifeTicks() || this.getY() < this.level().getMinBuildHeight()) {
            this.vanish();
            return;
        }
        onServerTick(life);
    }

    protected void onServerTick(int life) {
        if (life % 4 != 0) {
            return;
        }
        for (Player player : this.level().players()) {
            if (player.isSpectator() || !player.isAlive() || player.isCreative()) {
                continue;
            }
            if (this.distanceToSqr(player) <= this.fleeDistance() * this.fleeDistance()) {
                this.onPlayerTooClose(player);
                return;
            }
        }
    }

    protected void onPlayerTooClose(Player player) {
        this.vanish();
    }

    protected void vanish() {
        this.discard();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity entity) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WatcherLife", this.getLifeTicks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setLifeTicks(tag.getInt("WatcherLife"));
    }

    /** Smooth face-the-player yaw for renderers. */
    public float faceYaw(float partialTick) {
        Player nearest = this.level().getNearestPlayer(this, 64.0D);
        if (nearest == null) {
            return this.getYRot();
        }
        double dx = nearest.getX() - this.getX();
        double dz = nearest.getZ() - this.getZ();
        return (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
    }
}
