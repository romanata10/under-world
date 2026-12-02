package com.underworld.mod.entity;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * worker — the_computer_boy_: a former player wearing a skin whose face is a CRT
 * monitor. Down his back runs one long cable that ends in a wall plug — a cat tail,
 * except the tip can be driven into whatever he caught. He is completely blind but
 * hears almost everything, so The Office? has to be crossed in total silence.
 *
 * Screen states: dark when idle, "?" the moment he hears a sound (the tail snaps
 * straight up at the same time), and it flickers fast while he is sprinting you down.
 * Kills come in two flavours: a hand strike, or a tail-plug slam.
 */
public class WorkerEntity extends Monster implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("move.walk");
    private static final RawAnimation ANIM_LISTEN = RawAnimation.begin().thenLoop("misc.listen");
    private static final RawAnimation ANIM_RUN = RawAnimation.begin().thenLoop("move.run");
    private static final RawAnimation ANIM_STRIKE = RawAnimation.begin().thenPlay("misc.strike");
    private static final RawAnimation ANIM_STRIKE_PLUG = RawAnimation.begin().thenPlay("misc.strike_plug");

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);

    public static final int STATE_IDLE = 0;      // volume icon
    public static final int STATE_SEARCHING = 1; // question marks
    public static final int STATE_HUNTING = 2;   // sprinting at the noise

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HEARD =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_RUNNING =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.BOOLEAN);

    private final Map<UUID, Double> noiseLevels = new HashMap<>();
    @Nullable
    private Vec3 noiseTarget = null;
    private int noiseMemory = 0;
    private int attackCooldown = 0;
    private int huntTicks = 0;
    private boolean plugKillToggle = false;

    public WorkerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(1.2F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.29D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_IDLE);
        this.entityData.define(DATA_HEARD, false);
        this.entityData.define(DATA_RUNNING, false);
    }

    /** True while he is sprinting at a noise — the screen flickers and the tail whips. */
    public boolean isRunning() {
        return this.entityData.get(DATA_RUNNING);
    }

    public void setRunning(boolean running) {
        this.entityData.set(DATA_RUNNING, running);
    }

    /** Anything lit on the screen at all: the "?" texture swaps in. */
    public boolean isAlert() {
        return this.hasHeardSomething() || this.getWorkerState() != STATE_IDLE;
    }

    public int getWorkerState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setWorkerState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    public boolean hasHeardSomething() {
        return this.entityData.get(DATA_HEARD);
    }

    public void setHeard(boolean heard) {
        this.entityData.set(DATA_HEARD, heard);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WorkerState", this.getWorkerState());
        tag.putInt("WorkerHuntTicks", this.huntTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setWorkerState(tag.getInt("WorkerState"));
        this.huntTicks = tag.getInt("WorkerHuntTicks");
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    /**
     * Called from the global sound hook whenever anything loud happens nearby.
     */
    public void hearNoise(Vec3 pos, double strength) {
        if (this.level().isClientSide || strength <= 0.0D) {
            return;
        }
        double dist = this.position().distanceTo(pos);
        if (dist > 42.0D) {
            return;
        }
        double effective = strength * (1.0D - dist / 42.0D);
        if (effective <= 0.05D) {
            return;
        }
        if (this.noiseTarget == null || this.noiseTarget.distanceTo(pos) > 3.0D) {
            this.noiseTarget = pos;
        }
        this.noiseMemory = Math.max(this.noiseMemory, 120);
        this.setHeard(true);
        if (effective > 0.35D && this.getWorkerState() != STATE_HUNTING) {
            this.setWorkerState(STATE_SEARCHING);
        }
        if (this.level() instanceof ServerLevel sl) {
            this.alertAllWorkers(sl);
        }
        if (this.level() instanceof ServerLevel sl && this.tickCount % 40 == 0) {
            sl.playSound(null, this.blockPosition(), ModSounds.WORKER_LISTEN.get(), SoundSource.HOSTILE, 1.0F, 1.05F);
        }
    }

    /** He is blind, but every other worker in earshot knows exactly where the noise was. */
    private void alertAllWorkers(ServerLevel level) {
        for (WorkerEntity other : level.getEntitiesOfClass(WorkerEntity.class,
                this.getBoundingBox().inflate(36.0D))) {
            if (other == this) {
                continue;
            }
            if (this.noiseTarget != null) {
                other.noiseTarget = this.noiseTarget;
                other.noiseMemory = Math.max(other.noiseMemory, 80);
                other.setHeard(true);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (this.noiseMemory > 0) this.noiseMemory--;

        this.scanPlayerNoise(sl);

        if (this.noiseMemory <= 0) {
            this.noiseTarget = null;
            this.setHeard(false);
            this.setRunning(false);
            if (this.getWorkerState() != STATE_IDLE) {
                this.setWorkerState(STATE_IDLE);
                this.huntTicks = 0;
            }
            this.getNavigation().stop();
            return;
        }

        if (this.noiseTarget != null) {
            double dist = this.position().distanceTo(this.noiseTarget);
            this.setWorkerState(dist < 12.0D ? STATE_HUNTING : STATE_SEARCHING);
            this.huntTicks++;
            this.setRunning(dist < 18.0D);
            this.getNavigation().moveTo(this.noiseTarget.x, this.noiseTarget.y, this.noiseTarget.z, 1.55D);
            if (this.horizontalCollision && this.onGround()) {
                this.jumpFromGround();
            }
            if (dist < 2.1D && this.huntTicks > 8) {
                this.noiseTarget = null;
                this.noiseMemory = 0;
            }
        }

        for (ServerPlayer p : sl.players()) {
            if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            if (this.distanceToSqr(p) <= 2.35D * 2.35D && this.attackCooldown <= 0 && !p.isCrouching()) {
                this.attackCooldown = 24;
                // Alternate: every other catch he skips the hands entirely and drives the
                // plug on the end of his tail into them. Sparks, no fist.
                this.plugKillToggle = !this.plugKillToggle;
                if (this.plugKillToggle) {
                    this.triggerAnim("Actions", "strike_plug");
                    sl.playSound(null, p.blockPosition(), ModSounds.WORKER_STRIKE.get(), SoundSource.HOSTILE, 1.9F, 0.75F);
                    sl.playSound(null, p.blockPosition(), ModSounds.WORKER_TAIL.get(), SoundSource.HOSTILE, 1.6F, 1.5F);
                    p.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.25F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0D, p.getZ(),
                            26, 0.45D, 0.6D, 0.45D, 0.22D);
                } else {
                    this.triggerAnim("Actions", "strike");
                    sl.playSound(null, p.blockPosition(), ModSounds.WORKER_STRIKE.get(), SoundSource.HOSTILE, 1.9F, 1.1F);
                    p.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                    sl.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + 1.2D, p.getZ(), 14, 0.35D, 0.5D, 0.35D, 0.08D);
                }
            }
        }

        if (UnderWorldConfigHolder.isWorkerBreakBlocksEnabled() && this.noiseTarget != null
                && this.tickCount % 8 == 0) {
            this.smashTowardNoise(sl);
        }
        if (this.tickCount % 50 == 0) {
            sl.playSound(null, this.blockPosition(), ModSounds.WORKER_TAIL.get(), SoundSource.HOSTILE, 0.9F, 0.9F);
        }
        if (this.tickCount % 8 == 0 && (this.isRunning() || this.isAlert())) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.4D, this.getZ(),
                    1, 0.4D, 0.1D, 0.4D, 0.01D);
        }
    }

    private void smashTowardNoise(ServerLevel level) {
        if (this.noiseTarget == null) {
            return;
        }
        Vec3 dir = this.noiseTarget.subtract(this.position());
        if (dir.lengthSqr() < 0.01D) {
            return;
        }
        Vec3 norm = dir.normalize();
        BlockPos ahead = BlockPos.containing(this.getX() + norm.x * 1.2D, this.getY() + 1.0D,
                this.getZ() + norm.z * 1.2D);
        boolean broke = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos p = ahead.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir() || state.is(Blocks.BEDROCK) || state.is(Blocks.OBSIDIAN)
                            || state.is(Blocks.BARRIER)) {
                        continue;
                    }
                    float hardness = state.getDestroySpeed(level, p);
                    if (hardness < 0.0F || hardness > 20.0F) {
                        continue;
                    }
                    level.destroyBlock(p, false);
                    broke = true;
                }
            }
        }
        if (broke) {
            level.playSound(null, ahead, SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.2F, 1.15F);
        }
    }

    private void scanPlayerNoise(ServerLevel level) {
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator()) continue;
            double dist = this.position().distanceTo(p.position());
            if (dist > 40.0D) continue;

            double noise = 0.0D;
            double horizontal = p.getDeltaMovement().horizontalDistance();
            if (horizontal > 0.02D) {
                if (p.isCrouching() || p.isShiftKeyDown()) {
                    noise = 0.06D;
                } else if (p.isSprinting()) {
                    noise = 0.85D;
                } else if (p.isSwimming()) {
                    noise = 0.35D;
                } else {
                    noise = 0.34D;
                }
            }
            if (p.fallDistance > 1.5F) {
                noise = Math.max(noise, 0.9D);
            }
            if (p.isCreative()) {
                noise = 0.0D;
            }
            if (noise > 0.0D) {
                double falloff = 1.0D - dist / 40.0D;
                if (falloff > 0.0D && this.random.nextFloat() < 0.35F) {
                    hearNoise(p.position(), noise * falloff);
                }
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Blind but extremely sensitive: any damage instantly points him at the attacker
        Entity attacker = source.getEntity();
        if (!this.level().isClientSide && attacker != null) {
            hearNoise(attacker.position(), 1.0D);
            this.setWorkerState(STATE_HUNTING);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    /** Blind: never "sees" a target through vanilla AI. */
    @Nullable
    @Override
    public LivingEntity getTarget() {
        return null;
    }

    @Override
    public void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        // intentionally silent: his own footsteps never betray him
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            if (this.isRunning() && state.isMoving()) {
                return state.setAndContinue(ANIM_RUN);
            }
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            if (this.isAlert()) {
                return state.setAndContinue(ANIM_LISTEN);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(new AnimationController<>(this, "Actions", state -> software.bernie.geckolib.core.object.PlayState.STOP)
                .triggerableAnim("strike", ANIM_STRIKE)
                .triggerableAnim("strike_plug", ANIM_STRIKE_PLUG));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animCache;
    }

    public static boolean isHearingEnabled() {
        return UnderWorldConfigHolder.isWorkerEnabled();
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
            UnderWorldEventDirector.onWorkerDefeated(sl, this.blockPosition());
        }
    }
}
