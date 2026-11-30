package com.underworld.mod.entity;

import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

public class CaveGiantSpiderEntity extends Monster implements GeoEntity {
    public static final int DISGUISE_NONE = -1;
    public static final int DISGUISE_COAL_ORE = 0;
    public static final int DISGUISE_IRON_ORE = 1;
    public static final int DISGUISE_DEEPSLATE_IRON_ORE = 2;
    public static final int DISGUISE_COPPER_ORE = 3;
    public static final int DISGUISE_DEEPSLATE_GOLD_ORE = 4;
    public static final int DISGUISE_CAVE_SPIDER = 5;
    public static final int DISGUISE_SPIDER = 6;

    private static final EntityDataAccessor<Integer> DATA_DISGUISE =
            SynchedEntityData.defineId(CaveGiantSpiderEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation ANIM_CHASE = RawAnimation.begin().thenLoop("move.chase");
    private static final RawAnimation ANIM_BITE = RawAnimation.begin().thenPlay("attack.bite");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int cobwebCooldown = 0;
    private int stareRevealTicks = 0;

    public CaveGiantSpiderEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 14;
        this.setMaxUpStep(1.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                // Killable even with a stone sword (~5-6 hits) while still threatening in early caves
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 4.5D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.15D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DISGUISE, DISGUISE_IRON_ORE);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_DISGUISE.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        int d = this.getDisguiseId();
        if (isOreDisguiseId(d)) {
            return EntityDimensions.scalable(0.98F, 0.98F);
        }
        if (d == DISGUISE_CAVE_SPIDER) {
            return EntityDimensions.scalable(0.75F, 0.55F);
        }
        if (d == DISGUISE_SPIDER) {
            return EntityDimensions.scalable(1.40F, 0.90F);
        }
        return super.getDimensions(pose);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true) {
            @Override
            public boolean canUse() {
                return !CaveGiantSpiderEntity.this.isDisguised() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !CaveGiantSpiderEntity.this.isDisguised() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.72D) {
            @Override
            public boolean canUse() {
                return !CaveGiantSpiderEntity.this.isOreDisguised() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24.0F) {
            @Override
            public boolean canUse() {
                return !CaveGiantSpiderEntity.this.isOreDisguised() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return !CaveGiantSpiderEntity.this.isOreDisguised() && super.canUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return !CaveGiantSpiderEntity.this.isDisguised() && super.canUse();
            }
        });
    }

    public int getDisguiseId() {
        return this.entityData.get(DATA_DISGUISE);
    }

    public void setDisguiseId(int id) {
        this.entityData.set(DATA_DISGUISE, id);
        this.refreshDimensions();
    }

    public boolean isDisguised() {
        return this.getDisguiseId() >= 0;
    }

    public boolean isOreDisguised() {
        return isOreDisguiseId(this.getDisguiseId());
    }

    public static boolean isOreDisguiseId(int id) {
        return id >= DISGUISE_COAL_ORE && id <= DISGUISE_DEEPSLATE_GOLD_ORE;
    }

    public BlockState getOreDisguiseBlockState() {
        return switch (this.getDisguiseId()) {
            case DISGUISE_COAL_ORE -> Blocks.COAL_ORE.defaultBlockState();
            case DISGUISE_IRON_ORE -> Blocks.IRON_ORE.defaultBlockState();
            case DISGUISE_DEEPSLATE_IRON_ORE -> Blocks.DEEPSLATE_IRON_ORE.defaultBlockState();
            case DISGUISE_COPPER_ORE -> Blocks.COPPER_ORE.defaultBlockState();
            case DISGUISE_DEEPSLATE_GOLD_ORE -> Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
            default -> Blocks.IRON_ORE.defaultBlockState();
        };
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (reason == MobSpawnType.SPAWN_EGG || reason == MobSpawnType.COMMAND) {
            // Pick any valid disguise (ore or spider) on spawn, leaning towards ores below Y=40
            int roll = level.getRandom().nextInt(10);
            if (roll < 6) {
                int ore = this.getY() < 0
                        ? (level.getRandom().nextBoolean() ? DISGUISE_DEEPSLATE_IRON_ORE : DISGUISE_DEEPSLATE_GOLD_ORE)
                        : level.getRandom().nextInt(4);
                this.setDisguiseId(ore);
            } else {
                this.setDisguiseId(level.getRandom().nextBoolean() ? DISGUISE_CAVE_SPIDER : DISGUISE_SPIDER);
            }
        } else {
            int roll = level.getRandom().nextInt(10);
            if (roll < 7) {
                int ore = this.getY() < 0
                        ? (level.getRandom().nextBoolean() ? DISGUISE_DEEPSLATE_IRON_ORE : DISGUISE_DEEPSLATE_GOLD_ORE)
                        : level.getRandom().nextInt(4);
                this.setDisguiseId(ore);
            } else {
                this.setDisguiseId(level.getRandom().nextBoolean() ? DISGUISE_CAVE_SPIDER : DISGUISE_SPIDER);
            }
        }
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SpiderDisguise", this.getDisguiseId());
        tag.putInt("CobwebCooldown", this.cobwebCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SpiderDisguise")) {
            this.setDisguiseId(tag.getInt("SpiderDisguise"));
        }
        this.cobwebCooldown = tag.getInt("CobwebCooldown");
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.COBWEB)) {
            return; // Moves freely through its own cobwebs
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && this.isDisguised()) {
            Player attacker = source.getEntity() instanceof Player p ? p : null;
            revealFromDisguise(attacker);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.triggerAnim("Actions", "bite");
        this.level().playSound(null, this.blockPosition(), SoundEvents.SPIDER_HURT, SoundSource.HOSTILE, 1.0F, 0.6F);
        return super.doHurtTarget(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (this.isDisguised()) {
            if (this.isOreDisguised()) {
                this.getNavigation().stop();
                this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
                // Snap cleanly to block grid so ore disguise looks completely natural
                double snappedX = Math.floor(this.getX()) + 0.5D;
                double snappedZ = Math.floor(this.getZ()) + 0.5D;
                if (Math.abs(this.getX() - snappedX) > 0.02D || Math.abs(this.getZ() - snappedZ) > 0.02D) {
                    this.setPos(snappedX, this.getY(), snappedZ);
                }
                this.setYRot(0.0F);
                this.yBodyRot = 0.0F;
                this.yHeadRot = 0.0F;
            }

            Player nearest = findNearestSurvivalPlayer(serverLevel, 14.0D);
            if (nearest != null) {
                double distSq = this.distanceToSqr(nearest);
                double triggerDist = this.isOreDisguised() ? 5.25D : 8.5D;
                if (distSq <= triggerDist * triggerDist) {
                    revealFromDisguise(nearest);
                    return;
                }
                if (isPlayerLookingAtMe(serverLevel, nearest)) {
                    this.stareRevealTicks++;
                    if (this.stareRevealTicks >= 22) {
                        revealFromDisguise(nearest);
                        return;
                    }
                } else if (this.stareRevealTicks > 0) {
                    this.stareRevealTicks--;
                }
            }
            return;
        }

        // Revealed state: actively chase and leave cobweb trail behind!
        if (this.cobwebCooldown > 0) {
            this.cobwebCooldown--;
        }

        Player target = this.getTarget() instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                ? p
                : findNearestSurvivalPlayer(serverLevel, 32.0D);
        if (target != null) {
            this.setTarget(target);
            if (this.horizontalCollision && this.onGround()) {
                this.jumpFromGround();
            }
            double horizMoveSq = this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z;
            if (this.cobwebCooldown <= 0 && (horizMoveSq > 0.0025D || this.tickCount % 22 == 0)) {
                placeTrailingCobweb(serverLevel);
                this.cobwebCooldown = 14;
            }
        }
    }

    private void revealFromDisguise(@Nullable Player target) {
        if (!this.isDisguised()) {
            return;
        }
        this.setDisguiseId(DISGUISE_NONE);
        this.stareRevealTicks = 0;

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), ModSounds.CAVE_SPIDER_REVEAL.get(), SoundSource.HOSTILE, 1.5F, 0.72F);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(),
                    16, 0.45D, 0.65D, 0.45D, 0.04D);
        }
        if (target != null && !target.isCreative() && !target.isSpectator()) {
            this.setTarget(target);
        }
    }

    private void placeTrailingCobweb(ServerLevel level) {
        Vec3 backDir = Vec3.directionFromRotation(0.0F, this.getYRot()).scale(-0.85D);
        BlockPos behindPos = BlockPos.containing(this.getX() + backDir.x, this.getY(), this.getZ() + backDir.z);
        BlockPos[] candidates = new BlockPos[]{behindPos, this.blockPosition()};
        for (BlockPos pos : candidates) {
            if (level.isEmptyBlock(pos) && !level.getBlockState(pos.below()).isAir()
                    && !level.getBlockState(pos.below()).is(Blocks.COBWEB)) {
                level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), 3);
                level.playSound(null, pos, SoundEvents.COBWEB_PLACE, SoundSource.HOSTILE, 0.45F, 0.85F);
                return;
            }
        }
    }

    private boolean isPlayerLookingAtMe(ServerLevel serverLevel, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 target = new Vec3(this.getX(), this.getY() + (this.isOreDisguised() ? 0.5D : 0.75D), this.getZ());
        if (eye.distanceToSqr(target) > 16.0D * 16.0D) {
            return false;
        }
        Vec3 look = player.getLookAngle().normalize();
        Vec3 toEntity = target.subtract(eye).normalize();
        if (look.dot(toEntity) < 0.90D) {
            return false;
        }
        ClipContext ctx = new ClipContext(eye, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player);
        return serverLevel.clip(ctx).getType() == HitResult.Type.MISS;
    }

    @Nullable
    private Player findNearestSurvivalPlayer(ServerLevel level, double range) {
        Player best = null;
        double bestSq = range * range;
        for (Player p : level.players()) {
            if (!p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestSq) {
                bestSq = d;
                best = p;
            }
        }
        return best;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            if (state.isMoving() || this.getTarget() != null) {
                return state.setAndContinue(ANIM_CHASE);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(DefaultAnimations.triggerOnlyController(this)
                .triggerableAnim("bite", ANIM_BITE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
