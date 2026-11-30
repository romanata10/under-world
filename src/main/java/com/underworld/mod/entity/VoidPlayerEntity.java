package com.underworld.mod.entity;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import com.underworld.mod.world.UnderWorldSavedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class VoidPlayerEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_TRANSFORMED =
            SynchedEntityData.defineId(VoidPlayerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_STRETCH =
            SynchedEntityData.defineId(VoidPlayerEntity.class, EntityDataSerializers.FLOAT);

    private float prevStretch = 0.0F;
    private boolean kickHandled = false;
    private int chaseTimer = 0;

    public VoidPlayerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.255D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_TRANSFORMED, false);
        this.entityData.define(DATA_STRETCH, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_TRANSFORMED.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (this.isTransformed()) {
            return EntityDimensions.scalable(0.68F, 3.65F);
        }
        return super.getDimensions(pose);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.60D) {
            @Override
            public boolean canUse() {
                return !VoidPlayerEntity.this.isTransformed() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 24.0F) {
            @Override
            public boolean canUse() {
                return !VoidPlayerEntity.this.isTransformed() && super.canUse();
            }
        });
    }

    public boolean isTransformed() {
        return this.entityData.get(DATA_TRANSFORMED);
    }

    public void setTransformed(boolean transformed) {
        this.entityData.set(DATA_TRANSFORMED, transformed);
        this.refreshDimensions();
    }

    public float getStretchProgress() {
        return this.entityData.get(DATA_STRETCH);
    }

    public void setStretchProgress(float stretch) {
        this.entityData.set(DATA_STRETCH, Mth.clamp(stretch, 0.0F, 1.0F));
    }

    public float getInterpolatedStretch(float partialTick) {
        return Mth.lerp(partialTick, this.prevStretch, this.getStretchProgress());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("VoidTransformed", this.isTransformed());
        tag.putFloat("VoidStretch", this.getStretchProgress());
        tag.putInt("VoidChaseTimer", this.chaseTimer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setTransformed(tag.getBoolean("VoidTransformed"));
        this.setStretchProgress(tag.getFloat("VoidStretch"));
        this.chaseTimer = tag.getInt("VoidChaseTimer");
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && this.level() instanceof ServerLevel sl && !this.isTransformed()) {
            triggerTransform(sl);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl
                && target instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) {
            catchAndKickPlayer(sl, sp);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            this.prevStretch = this.getStretchProgress();
        }
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }

        if (!this.isTransformed()) {
            Player nearestAny = findNearestNonSpectator(sl, 36.0D);
            if (nearestAny != null) {
                this.getLookControl().setLookAt(nearestAny, 30.0F, 30.0F);
                if (this.distanceToSqr(nearestAny) <= 8.5D * 8.5D) {
                    triggerTransform(sl);
                }
            }
            return;
        }

        // Transformed state: stretch rapidly to pitch-black elongated form and sprint after survival players
        float stretch = this.getStretchProgress();
        if (stretch < 1.0F) {
            this.setStretchProgress(Math.min(1.0F, stretch + 0.12F));
        }

        this.chaseTimer++;
        if (this.chaseTimer > 1200) {
            sl.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.5D, this.getZ(),
                    22, 0.5D, 1.2D, 0.5D, 0.05D);
            this.discard();
            return;
        }

        ServerPlayer target = findNearestSurvivalPlayer(sl, 64.0D);
        if (target == null) {
            this.getNavigation().stop();
            return;
        }

        this.setTarget(target);
        this.getLookControl().setLookAt(target, 45.0F, 45.0F);
        this.getNavigation().moveTo(target, 1.75D);

        if (this.horizontalCollision && this.onGround()) {
            this.jumpFromGround();
        }

        if (this.tickCount % 22 == 0) {
            sl.playSound(null, this.blockPosition(), ModSounds.VOID_PLAYER_CHASE.get(), SoundSource.HOSTILE, 1.7F, 0.78F);
        }
        if (this.tickCount % 3 == 0) {
            sl.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.4D, this.getZ(),
                    2, 0.28D, 0.9D, 0.28D, 0.01D);
        }

        if (!this.kickHandled && this.distanceToSqr(target) <= 2.35D * 2.35D) {
            catchAndKickPlayer(sl, target);
        }
    }

    private void triggerTransform(ServerLevel level) {
        if (this.isTransformed()) {
            return;
        }
        this.setTransformed(true);
        this.setStretchProgress(0.08F);
        this.chaseTimer = 0;
        level.playSound(null, this.blockPosition(), ModSounds.VOID_PLAYER_TRANSFORM.get(), SoundSource.HOSTILE, 2.2F, 0.72F);
        level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.2D, this.getZ(),
                36, 0.55D, 1.1D, 0.55D, 0.08D);
    }

    private void catchAndKickPlayer(ServerLevel level, ServerPlayer victim) {
        if (this.kickHandled) {
            return;
        }
        this.kickHandled = true;
        level.playSound(null, victim.blockPosition(), ModSounds.VOID_PLAYER_KICK.get(), SoundSource.HOSTILE, 2.4F, 0.7F);
        UnderWorldSavedData.get(level).markPendingNetherWarp(victim.getUUID());

        boolean kickEnabled = UnderWorldConfigHolder.isVoidPlayerKickOnKill();
        if (kickEnabled) {
            UnderWorldEventDirector.schedulePlayerKick(
                    victim,
                    2,
                    Component.translatable("disconnect.under_world.void_player")
            );
        } else {
            ModDimensions.sendToNetherAfterVoidPlayer(victim);
        }
        this.discard();
    }

    @Nullable
    private Player findNearestNonSpectator(ServerLevel level, double radius) {
        double best = radius * radius;
        Player found = null;
        for (Player p : level.players()) {
            if (!p.isAlive() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < best) {
                best = d;
                found = p;
            }
        }
        return found;
    }

    @Nullable
    private ServerPlayer findNearestSurvivalPlayer(ServerLevel level, double radius) {
        double best = radius * radius;
        ServerPlayer found = null;
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < best) {
                best = d;
                found = p;
            }
        }
        return found;
    }
}
