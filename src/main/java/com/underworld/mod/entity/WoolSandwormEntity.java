package com.underworld.mod.entity;

import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import com.underworld.mod.world.dimension.OldCityChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.List;

public class WoolSandwormEntity extends Monster implements GeoEntity {
    public static final int STATE_BURROWED = 0;
    public static final int STATE_WARN = 1;
    public static final int STATE_LUNGE = 2;

    private static final EntityDataAccessor<Integer> DATA_WORM_STATE =
            SynchedEntityData.defineId(WoolSandwormEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_BURROWED = RawAnimation.begin().thenLoop("misc.burrowed");
    private static final RawAnimation ANIM_WARN = RawAnimation.begin().thenLoop("misc.warn");
    private static final RawAnimation ANIM_LUNGE = RawAnimation.begin().thenLoop("attack.lunge");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int stateTicks = 0;
    private int attackCooldown = 30;
    private boolean hitInCurrentLunge = false;
    private Vec3 lungeVelocity = Vec3.ZERO;

    public WoolSandwormEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 11.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_WORM_STATE, STATE_BURROWED);
    }

    public int getWormState() {
        return this.entityData.get(DATA_WORM_STATE);
    }

    public void setWormState(int state) {
        this.entityData.set(DATA_WORM_STATE, state);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("WormState", this.getWormState());
        tag.putInt("StateTicks", this.stateTicks);
        tag.putInt("AttackCooldown", this.attackCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("WormState")) this.setWormState(tag.getInt("WormState"));
        this.stateTicks = tag.getInt("StateTicks");
        this.attackCooldown = tag.getInt("AttackCooldown");
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setWormState(STATE_BURROWED);
        double groundY = resolveGroundY(this.getBlockX(), this.getBlockZ());
        this.setPos(this.getX(), groundY - 3.6D, this.getZ());
        return data;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(4.5D, 5.0D, 4.5D);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL) || source.is(DamageTypeTags.IS_FALL)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !ModDimensions.isOldCity(this.level());
    }

    private double resolveGroundY(int wx, int wz) {
        if (ModDimensions.isOldCity(this.level())) {
            return OldCityChunkGenerator.FLOOR_Y + 1.0D;
        }
        int hy = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);
        if (hy <= this.level().getMinBuildHeight() + 2) {
            return 64.0D;
        }
        return hy;
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        this.setNoGravity(true);
        super.tick();

        double groundY = resolveGroundY(this.getBlockX(), this.getBlockZ());
        int state = this.getWormState();

        if (this.level().isClientSide) {
            if (state == STATE_BURROWED || state == STATE_WARN) {
                BlockPos surfPos = new BlockPos(this.getBlockX(), Mth.floor(groundY - 0.5D), this.getBlockZ());
                BlockState surf = this.level().getBlockState(surfPos);
                if (surf.isAir()) surf = Blocks.GRAY_WOOL.defaultBlockState();
                int count = state == STATE_WARN ? 5 : 2;
                for (int i = 0; i < count; i++) {
                    this.level().addParticle(
                            new BlockParticleOption(ParticleTypes.BLOCK, surf),
                            this.getX() + (this.random.nextDouble() - 0.5D) * 2.2D,
                            groundY + 0.1D,
                            this.getZ() + (this.random.nextDouble() - 0.5D) * 2.2D,
                            0.0D, 0.16D, 0.0D
                    );
                }
            }
            return;
        }

        ServerLevel serverLevel = (ServerLevel) this.level();
        Player nearest = serverLevel.getNearestPlayer(this, 64.0D);

        if (state == STATE_BURROWED) {
            if (this.attackCooldown > 0) this.attackCooldown--;
            double targetY = groundY - 3.6D;
            double newY = Mth.lerp(0.25D, this.getY(), targetY);

            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                double dx = nearest.getX() - this.getX();
                double dz = nearest.getZ() - this.getZ();
                double distHoriz = Math.hypot(dx, dz);
                if (distHoriz > 0.2D) {
                    double speed = 0.27D;
                    double vx = (dx / distHoriz) * speed;
                    double vz = (dz / distHoriz) * speed;
                    float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                    this.setYRot(yaw);
                    this.yBodyRot = yaw;
                    this.yHeadRot = yaw;
                    this.setPos(this.getX() + vx, newY, this.getZ() + vz);
                } else {
                    this.setPos(this.getX(), newY, this.getZ());
                }

                if (this.tickCount % 22 == 0) {
                    serverLevel.playSound(null, new BlockPos(this.getBlockX(), Mth.floor(groundY), this.getBlockZ()),
                            ModSounds.SANDWORM_BURROW.get(), SoundSource.HOSTILE, 1.3F, 0.85F);
                }

                if (this.attackCooldown <= 0 && distHoriz <= 8.5D) {
                    this.setWormState(STATE_WARN);
                    this.stateTicks = 14;
                    serverLevel.playSound(null, new BlockPos(this.getBlockX(), Mth.floor(groundY), this.getBlockZ()),
                            ModSounds.SANDWORM_BURROW.get(), SoundSource.HOSTILE, 1.8F, 1.15F);
                }
            } else {
                this.setPos(this.getX(), newY, this.getZ());
            }
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }

        if (state == STATE_WARN) {
            this.stateTicks--;
            this.setPos(this.getX(), groundY - 2.6D, this.getZ());
            if (this.stateTicks <= 0) {
                // Burst out of the wool carpet!
                double dx = nearest != null ? nearest.getX() - this.getX() : 0.0D;
                double dz = nearest != null ? nearest.getZ() - this.getZ() : 0.0D;
                double d = Math.max(0.5D, Math.hypot(dx, dz));
                double horizSpeed = nearest != null ? Math.min(0.45D, d / 18.0D) : 0.0D;
                this.lungeVelocity = new Vec3((dx / d) * horizSpeed, 0.92D, (dz / d) * horizSpeed);
                this.hitInCurrentLunge = false;
                this.stateTicks = 32;
                this.setWormState(STATE_LUNGE);
                this.setPos(this.getX(), groundY - 1.2D, this.getZ());
                serverLevel.playSound(null, this.blockPosition(),
                        ModSounds.SANDWORM_LUNGE.get(), SoundSource.HOSTILE, 2.2F, 1.05F);
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAY_WOOL.defaultBlockState()),
                        this.getX(), groundY + 0.4D, this.getZ(), 28, 1.4D, 0.8D, 1.4D, 0.2D);
            }
            return;
        }

        if (state == STATE_LUNGE) {
            this.stateTicks--;
            this.setPos(
                    this.getX() + this.lungeVelocity.x,
                    this.getY() + this.lungeVelocity.y,
                    this.getZ() + this.lungeVelocity.z
            );
            this.lungeVelocity = new Vec3(this.lungeVelocity.x * 0.96D, this.lungeVelocity.y - 0.082D, this.lungeVelocity.z * 0.96D);

            if (!this.hitInCurrentLunge) {
                AABB biteBox = this.getBoundingBox().inflate(1.6D, 1.8D, 1.6D);
                List<ServerPlayer> targets = serverLevel.getEntitiesOfClass(ServerPlayer.class, biteBox,
                        p -> !p.isCreative() && !p.isSpectator() && p.isAlive());
                if (!targets.isEmpty()) {
                    this.hitInCurrentLunge = true;
                    float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                    for (ServerPlayer victim : targets) {
                        victim.hurt(this.damageSources().mobAttack(this), dmg);
                        Vec3 knock = victim.position().subtract(this.position());
                        Vec3 h = new Vec3(knock.x, 0.0D, knock.z).normalize().scale(0.85D);
                        victim.push(h.x, 0.48D, h.z);
                        victim.hurtMarked = true;
                    }
                }
            }

            if (this.stateTicks <= 0 || (this.lungeVelocity.y < 0.0D && this.getY() <= groundY - 2.4D)) {
                this.setWormState(STATE_BURROWED);
                this.attackCooldown = 48 + this.random.nextInt(32);
                this.setPos(this.getX(), groundY - 3.6D, this.getZ());
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRAY_WOOL.defaultBlockState()),
                        this.getX(), groundY + 0.2D, this.getZ(), 18, 1.1D, 0.5D, 1.1D, 0.12D);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            int ws = this.getWormState();
            if (ws == STATE_LUNGE) {
                return state.setAndContinue(ANIM_LUNGE);
            }
            if (ws == STATE_WARN) {
                return state.setAndContinue(ANIM_WARN);
            }
            return state.setAndContinue(ANIM_BURROWED);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
