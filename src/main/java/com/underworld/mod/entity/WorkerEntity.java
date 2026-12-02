package com.underworld.mod.entity;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModSounds;
import com.underworld.mod.util.NoiseEvents;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
public class WorkerEntity extends TamableAnimal implements GeoEntity, Enemy {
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
    public static final int STATE_FRIENDLY = 3;  // tamed, following his owner

    /** Screen variants. Must stay in sync with the texture list in {@code WorkerModel}. */
    public static final int SCREEN_CALM = 0;
    public static final int SCREEN_ALERT = 1;      // "?"
    public static final int SCREEN_LISTEN = 2;     // sound waveform
    public static final int SCREEN_BANG = 3;       // "!" while chasing
    public static final int SCREEN_SMILE_D = 4;
    public static final int SCREEN_SMILE_3 = 5;
    public static final int SCREEN_SMILE_P = 6;
    public static final int SCREEN_SMILE_WINK = 7;
    public static final int SCREEN_SMILE_OWO = 8;
    public static final int SCREEN_SMILE_HEART = 9;
    public static final int SCREEN_SMILE_EYES = 10; // the very rare one

    private static final int[] RARE_SMILES = {
            SCREEN_SMILE_HEART, SCREEN_SMILE_OWO, SCREEN_SMILE_EYES,
    };
    private static final int[] COMMON_SMILES = {
            SCREEN_SMILE_D, SCREEN_SMILE_3, SCREEN_SMILE_P, SCREEN_SMILE_WINK,
    };

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_HEARD =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_RUNNING =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.BOOLEAN);
    /** Which of the little CRT faces is on the tube right now (see SCREEN_* constants). */
    private static final EntityDataAccessor<Integer> DATA_FACE =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.INT);
    /** Rare ":)" moments are timed server side; this is the countdown, synced for the renderer. */
    private static final EntityDataAccessor<Integer> DATA_SMILE_TICKS =
            SynchedEntityData.defineId(WorkerEntity.class, EntityDataSerializers.INT);

    @Nullable
    private Vec3 noiseTarget = null;
    private int noiseMemory = 0;
    private int attackCooldown = 0;
    private int huntTicks = 0;
    private boolean plugKillToggle = false;
    private int lastFace = -1;

    public WorkerEntity(EntityType<? extends WorkerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(1.2F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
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
        this.entityData.define(DATA_FACE, SCREEN_CALM);
        this.entityData.define(DATA_SMILE_TICKS, 0);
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

    /** Which CRT face is showing. See the SCREEN_* constants. */
    public int getScreenFace() {
        return this.entityData.get(DATA_FACE);
    }

    public void setScreenFace(int face) {
        this.entityData.set(DATA_FACE, face);
    }

    /** > 0 while one of the little smiley faces is held on the screen. */
    public int getSmileTicks() {
        return this.entityData.get(DATA_SMILE_TICKS);
    }

    public void setSmileTicks(int ticks) {
        this.entityData.set(DATA_SMILE_TICKS, ticks);
    }

    public boolean isSmiling() {
        return this.getScreenFace() >= SCREEN_SMILE_D;
    }

    public boolean isFriendly() {
        return this.getWorkerState() == STATE_FRIENDLY || this.getOwnerUUID() != null;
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
        // Tamed behaviour. Every one of these goals is inert until he actually has an
        // owner, so an untamed worker in The Office? still hunts purely by sound.
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.45D, true) {
            @Override
            public boolean canUse() {
                return WorkerEntity.this.isTame() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.35D, 6.0F, 3.0F, false));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F) {
            @Override
            public boolean canUse() {
                return WorkerEntity.this.isTame() && super.canUse();
            }
        });
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return WorkerEntity.this.isTame() && super.canUse();
            }
        });
        // Once tamed he goes after anything hostile that comes near his owner.
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                target -> this.isTame() && target instanceof Enemy && !(target instanceof WorkerEntity)));
    }

    /** The whole taming mechanic: right-click with redstone, but only if the secret option is on. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && UnderWorldConfigHolder.isWorkerTameableEnabled()
                && !this.isTame() && player.getItemInHand(hand).is(Items.REDSTONE)) {
            this.setOwnerUUID(player.getUUID());
            this.tame(player);
            this.setWorkerState(STATE_FRIENDLY);
            this.setHeard(false);
            this.noiseTarget = null;
            this.noiseMemory = 0;
            this.setScreenFace(SCREEN_SMILE_HEART);
            this.setSmileTicks(60);
            this.level().broadcastEntityEvent(this, (byte) 7); // hearts
            player.getItemInHand(hand).shrink(1);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void setTame(boolean tamed) {
        super.setTame(tamed);
        if (tamed) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(80.0D);
            this.setHealth(80.0F);
            this.setWorkerState(STATE_FRIENDLY);
            this.setPersistenceRequired();
            this.setTarget(null);
            // he may have been mid-hunt on the player who just adopted him
            this.noiseTarget = null;
            this.noiseMemory = 0;
        }
    }

    /** Pets never despawn, and never remember anything hostile about their owner. */
    @Override
    public void setOwnerUUID(@Nullable java.util.UUID uuid) {
        super.setOwnerUUID(uuid);
        if (uuid != null) {
            this.setPersistenceRequired();
            this.setWorkerState(STATE_FRIENDLY);
        }
    }


    @Override
    public boolean canAttack(@Nullable LivingEntity target) {
        // A tamed worker never turns on players, and never hurts his owner.
        if (target == null || target instanceof Player) {
            return false;
        }
        if (target instanceof WorkerEntity) {
            return false;
        }
        return super.canAttack(target);
    }

    /**
     * Called (through {@link NoiseEvents}) whenever anything loud happens within earshot.
     *
     * @param pos      where it happened
     * @param strength already faded by distance, 0..1
     */
    public void hearNoise(Vec3 pos, double strength) {
        if (this.level().isClientSide || strength <= 0.0D) {
            return;
        }
        // Tamed workers still listen, but only for things worth eating: they never
        // chase their owner and they do not care about quiet footsteps any more.
        boolean friendly = this.isFriendly();
        if (friendly && strength < 0.45D) {
            return;
        }
        if (this.noiseTarget == null || this.noiseTarget.distanceTo(pos) > 3.0D) {
            this.noiseTarget = pos;
        }
        // Loud things stay in his head for longer; a faint noise is forgotten quickly.
        this.noiseMemory = Math.max(this.noiseMemory, (int) (70 + 110 * strength));
        this.setHeard(true);
        if (!friendly) {
            if (strength > 0.30D) {
                this.setWorkerState(STATE_HUNTING);
            } else if (this.getWorkerState() == STATE_IDLE) {
                this.setWorkerState(STATE_SEARCHING);
            }
        }
        if (this.level() instanceof ServerLevel sl) {
            this.alertAllWorkers(sl);
            if (this.tickCount % 40 == 0) {
                sl.playSound(null, this.blockPosition(), ModSounds.WORKER_LISTEN.get(), SoundSource.HOSTILE, 1.0F, 1.05F);
            }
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
        this.tickScreen(sl);

        // Tamed: he leaves the hunting duty to the vanilla AI and just follows/bites.
        boolean friendly = this.isFriendly();

        if (this.noiseMemory <= 0) {
            this.noiseTarget = null;
            this.setHeard(false);
            this.setRunning(false);
            if (!friendly && this.getWorkerState() != STATE_IDLE) {
                this.setWorkerState(STATE_IDLE);
                this.huntTicks = 0;
            }
            if (!friendly) {
                this.getNavigation().stop();
            }
            return;
        }

        if (this.noiseTarget != null && !friendly) {
            double dist = this.position().distanceTo(this.noiseTarget);
            this.huntTicks++;
            this.setRunning(dist < 20.0D);
            this.setWorkerState(dist < 12.0D ? STATE_HUNTING : STATE_SEARCHING);
            this.getNavigation().moveTo(this.noiseTarget.x, this.noiseTarget.y, this.noiseTarget.z, 1.55D);
            if (this.horizontalCollision && this.onGround()) {
                this.jumpFromGround();
            }
            if (dist < 2.1D && this.huntTicks > 8) {
                this.noiseTarget = null;
                this.noiseMemory = 0;
            }
        } else if (friendly) {
            // A tamed worker only "runs" while he is actually chasing something down.
            this.setRunning(this.getTarget() != null && this.distanceToSqr(this.getTarget()) < 12.0D);
        }

        // He only grabs players while hostile. Once tamed his owner is safe, and any
        // other player is safe too: the secret pet is a friend, not a hazard.
        if (!friendly) {
            for (ServerPlayer p : sl.players()) {
                if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
                if (this.distanceToSqr(p) <= 2.35D * 2.35D && this.attackCooldown <= 0 && !p.isCrouching()) {
                    this.attackCooldown = 24;
                    this.grabPlayer(sl, p);
                }
            }
        }

        if (UnderWorldConfigHolder.isWorkerBreakBlocksEnabled() && this.noiseTarget != null
                && !friendly && this.tickCount % 8 == 0) {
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

    /**
     * The catch. Every other hit skips the hands entirely and drives the plug on the end of
     * his tail into whoever made the noise.
     */
    private void grabPlayer(ServerLevel sl, ServerPlayer p) {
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

    /**
     * Decides what the CRT shows. The tube is the only part of him that is expressive, so
     * states map straight onto textures: dark when idle, "?" when he hears something,
     * a waveform while he searches, "!" while he sprints, and - only once he has been
     * tamed - the occasional little smiley.
     */
    private void tickScreen(ServerLevel sl) {
        int smileTicks = Math.max(0, this.getSmileTicks() - 1);
        int face;
        if (smileTicks > 0) {
            face = this.getScreenFace();
        } else if (this.isFriendly()) {
            if (this.getTarget() != null) {
                face = SCREEN_BANG;
            } else if (this.random.nextInt(900) == 0) {
                // roughly once every 45 seconds he looks at you and does a face
                face = COMMON_SMILES[this.random.nextInt(COMMON_SMILES.length)];
                smileTicks = 50 + this.random.nextInt(50);
            } else if (this.random.nextInt(9000) == 0) {
                // and very rarely, the two big eyes
                face = SCREEN_SMILE_EYES;
                smileTicks = 70;
            } else {
                face = this.isRunning() ? SCREEN_BANG : SCREEN_CALM;
            }
        } else if (this.isRunning()) {
            face = SCREEN_BANG;
        } else if (this.getWorkerState() == STATE_HUNTING) {
            face = SCREEN_ALERT;
        } else if (this.getWorkerState() == STATE_SEARCHING) {
            face = SCREEN_LISTEN;
        } else if (this.hasHeardSomething()) {
            face = SCREEN_ALERT;
        } else {
            face = SCREEN_CALM;
        }
        if (face != this.getScreenFace()) {
            this.setScreenFace(face);
        }
        if (smileTicks != this.getSmileTicks()) {
            this.setSmileTicks(smileTicks);
        }
        // a quiet click from the tube whenever it changes picture
        if (this.tickCount > 1 && face != this.lastFace && this.lastFace != -1) {
            sl.playSound(null, this.blockPosition(), SoundEvents.UI_BUTTON_CLICK.get(),
                    SoundSource.HOSTILE, 0.35F, face >= SCREEN_SMILE_D ? 1.4F : 0.8F);
        }
        this.lastFace = face;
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

    /**
     * The "heartbeat" pass: even a player standing still breathes. This is deliberately
     * weaker and slower than real noise events, so block breaking and sprinting still
     * find you much faster than simply existing does.
     *
     * <p>Sneaking removes the player from this scan entirely - that is the whole hiding
     * mechanic of The Office?.
     */
    private void scanPlayerNoise(ServerLevel level) {
        if (this.tickCount % 10 != 0) {
            return;
        }
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
            if (p.isCrouching() || p.isShiftKeyDown()) continue;
            double dist = this.position().distanceTo(p.position());
            if (dist > NoiseEvents.EARSHOT) continue;

            double noise = 0.0D;
            double horizontal = p.getDeltaMovement().horizontalDistance();
            if (horizontal > 0.02D) {
                if (p.isSprinting()) {
                    noise = NoiseEvents.SPRINT;
                } else if (p.isSwimming()) {
                    noise = NoiseEvents.SWIM;
                } else {
                    noise = NoiseEvents.WALK;
                }
            }
            if (p.fallDistance > 1.5F) {
                noise = Math.max(noise, NoiseEvents.LAND);
            }
            if (noise <= 0.0D) continue;
            double falloff = 1.0D - dist / NoiseEvents.EARSHOT;
            if (falloff > 0.0D) {
                this.hearNoise(p.position(), noise * falloff);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Blind but extremely sensitive: any damage instantly points him at the attacker
        Entity attacker = source.getEntity();
        if (!this.level().isClientSide && attacker != null) {
            if (!this.isFriendly()) {
                hearNoise(attacker.position(), 1.0D);
                this.setWorkerState(STATE_HUNTING);
            }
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

    /**
     * Blind: while he is hostile he never "sees" a target, so vanilla AI cannot hand him one.
     * Once tamed he is allowed targets, because that is how he fights for his owner.
     */
    @Nullable
    @Override
    public LivingEntity getTarget() {
        if (this.isFriendly()) {
            return super.getTarget();
        }
        return null;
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

    /** He has no footsteps of his own: hearing him coming is not part of the game. */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) {
        return null;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return false;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        // the cables and the plug he was made of
        this.spawnAtLocation(Items.REDSTONE, 2 + this.random.nextInt(3));
        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
            UnderWorldEventDirector.onWorkerDefeated(sl, this.blockPosition());
        }
    }
}
