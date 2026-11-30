package com.underworld.mod.entity;

import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class TheCubeEntity extends PathfinderMob implements GeoEntity {
    public static final int STATE_OBSERVE = 0;
    public static final int STATE_ANGRY = 1;
    public static final int STATE_GRAB = 2;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(TheCubeEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.the_cube.idle");
    private static final RawAnimation ANIM_CHASE = RawAnimation.begin().thenLoop("animation.the_cube.chase");
    private static final RawAnimation ANIM_GRAB = RawAnimation.begin().thenPlay("animation.the_cube.grab");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int observeTicks = 0;
    private int grabTicks = 0;
    private boolean didThrowImpact = false;
    @Nullable
    private UUID grabTargetUuid;

    public TheCubeEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(1.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_OBSERVE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 48.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setState(STATE_OBSERVE);
        return data;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    public boolean isCensored() {
        int s = this.getState();
        return s == STATE_OBSERVE || s == STATE_ANGRY;
    }

    public boolean isAngryCensor() {
        return this.getState() == STATE_ANGRY;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CubeState", this.getState());
        tag.putInt("ObserveTicks", this.observeTicks);
        tag.putInt("GrabTicks", this.grabTicks);
        tag.putBoolean("DidThrowImpact", this.didThrowImpact);
        if (this.grabTargetUuid != null) {
            tag.putUUID("GrabTarget", this.grabTargetUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("CubeState")) this.setState(tag.getInt("CubeState"));
        if (tag.contains("ObserveTicks")) this.observeTicks = tag.getInt("ObserveTicks");
        if (tag.contains("GrabTicks")) this.grabTicks = tag.getInt("GrabTicks");
        if (tag.contains("DidThrowImpact")) this.didThrowImpact = tag.getBoolean("DidThrowImpact");
        if (tag.hasUUID("GrabTarget")) this.grabTargetUuid = tag.getUUID("GrabTarget");
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (!this.level().isClientSide) {
            if (this.getState() == STATE_GRAB) {
                return false;
            }
            if (source.getEntity() instanceof Player player && !player.isCreative() && !player.isSpectator()) {
                this.setTarget(player);
                this.grabTargetUuid = player.getUUID();
            }
            if (this.getState() == STATE_OBSERVE) {
                this.setState(STATE_ANGRY);
                if (this.level() instanceof ServerLevel sl) {
                    sl.playSound(null, this.blockPosition(), ModSounds.CUBE_ANGRY.get(), SoundSource.HOSTILE, 2.0F, 0.85F);
                }
            }
        }
        boolean res = super.hurt(source, amount);
        if (!this.level().isClientSide && this.isAlive() && this.getHealth() < 20.0F) {
            this.setHealth(this.getMaxHealth());
        }
        return res;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int state = this.getState();
        if (state == STATE_OBSERVE) {
            this.getNavigation().stop();
            Player nearest = serverLevel.getNearestPlayer(this, 64.0D);
            if (nearest != null) {
                this.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
                this.lookAt(EntityAnchorArgument.Anchor.EYES, nearest.getEyePosition());
            }
            this.observeTicks++;
            if (this.observeTicks > 960 && (nearest == null || this.distanceToSqr(nearest) > 12.0D * 12.0D)) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.1D, this.getZ(),
                        16, 0.45D, 0.7D, 0.45D, 0.03D);
                this.discard();
            }
            return;
        }

        if (state == STATE_ANGRY) {
            Player target = resolveChaseTarget(serverLevel);
            if (target == null) {
                this.observeTicks++;
                if (this.observeTicks > 1200) {
                    this.discard();
                }
                return;
            }
            this.getLookControl().setLookAt(target, 35.0F, 35.0F);
            this.getNavigation().moveTo(target, 1.25D);
            if (this.horizontalCollision && this.onGround()) {
                this.jumpFromGround();
            }
            if (this.tickCount % 16 == 0) {
                serverLevel.playSound(null, this.blockPosition(), ModSounds.CUBE_STEP.get(), SoundSource.HOSTILE, 0.9F, 0.8F);
            }
            if (this.tickCount % 38 == 0) {
                serverLevel.playSound(null, this.blockPosition(), ModSounds.CUBE_ANGRY.get(), SoundSource.HOSTILE, 1.5F, 0.95F);
            }
            if (this.distanceToSqr(target) <= 2.7D * 2.7D && target instanceof ServerPlayer serverPlayer) {
                beginGrab(serverLevel, serverPlayer);
            }
            return;
        }

        if (state == STATE_GRAB) {
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.grabTicks++;

            ServerPlayer victim = getGrabVictim(serverLevel);
            if (victim == null || !victim.isAlive() || victim.level() != serverLevel) {
                this.discard();
                return;
            }

            this.getLookControl().setLookAt(victim, 45.0F, 45.0F);
            this.lookAt(EntityAnchorArgument.Anchor.EYES, victim.getEyePosition());

            if (this.grabTicks <= 22) {
                // Hold the player face-to-face in front of the uncensored entity so they clearly see its face & grab animation
                Vec3 forward = Vec3.directionFromRotation(0.0F, this.getYRot()).normalize();
                Vec3 holdPos = this.position().add(forward.scale(1.65D));
                double groundY = Math.max(this.getY(), victim.getY());
                victim.setDeltaMovement(Vec3.ZERO);
                victim.fallDistance = 0.0F;
                victim.hurtMarked = true;
                if (victim.distanceToSqr(holdPos.x, groundY, holdPos.z) > 0.35D) {
                    victim.teleportTo(holdPos.x, this.getY(), holdPos.z);
                }
                victim.lookAt(EntityAnchorArgument.Anchor.EYES, this.getEyePosition());
            } else if (!this.didThrowImpact && this.grabTicks == 24) {
                this.didThrowImpact = true;
                throwPlayerToGround(serverLevel, victim);
            } else if (this.grabTicks >= 44) {
                ModDimensions.sendToRandomDimension(victim);
                serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.1D, this.getZ(),
                        24, 0.5D, 0.8D, 0.5D, 0.06D);
                this.discard();
            }
        }
    }

    @Nullable
    private Player resolveChaseTarget(ServerLevel serverLevel) {
        if (this.getTarget() instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator() && p.level() == serverLevel) {
            return p;
        }
        if (this.grabTargetUuid != null) {
            Player byId = serverLevel.getPlayerByUUID(this.grabTargetUuid);
            if (byId != null && byId.isAlive() && !byId.isCreative() && !byId.isSpectator()) {
                this.setTarget(byId);
                return byId;
            }
        }
        Player nearest = serverLevel.getNearestPlayer(this, 64.0D);
        if (nearest != null && !nearest.isCreative() && !nearest.isSpectator() && nearest.isAlive()) {
            this.setTarget(nearest);
            this.grabTargetUuid = nearest.getUUID();
            return nearest;
        }
        return null;
    }

    @Nullable
    private ServerPlayer getGrabVictim(ServerLevel serverLevel) {
        if (this.grabTargetUuid != null && serverLevel.getPlayerByUUID(this.grabTargetUuid) instanceof ServerPlayer sp) {
            return sp;
        }
        if (this.getTarget() instanceof ServerPlayer sp) {
            return sp;
        }
        return null;
    }

    private void beginGrab(ServerLevel serverLevel, ServerPlayer victim) {
        this.setState(STATE_GRAB);
        this.grabTicks = 0;
        this.didThrowImpact = false;
        this.grabTargetUuid = victim.getUUID();
        this.getNavigation().stop();
        this.triggerAnim("Actions", "grab");
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 4, false, false, false));

        serverLevel.playSound(null, this.blockPosition(), ModSounds.CUBE_GRAB.get(), SoundSource.HOSTILE, 2.0F, 0.9F);
        Component msg = Component.literal("<the_tea_lover_1414> ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.translatable("chat.under_world.the_cube.grab").withStyle(ChatFormatting.WHITE));
        serverLevel.getServer().getPlayerList().broadcastSystemMessage(msg, false);
    }

    private void throwPlayerToGround(ServerLevel serverLevel, ServerPlayer victim) {
        Vec3 away = victim.position().subtract(this.position());
        double horizLen = Math.hypot(away.x, away.z);
        double vx = horizLen > 0.01D ? (away.x / horizLen) * 0.72D : 0.45D;
        double vz = horizLen > 0.01D ? (away.z / horizLen) * 0.72D : 0.45D;
        victim.setDeltaMovement(vx, -0.95D, vz);
        victim.hurtMarked = true;
        victim.fallDistance = 0.0F;

        float hp = victim.getHealth();
        if (hp > 1.25F) {
            float maxSafe = Math.max(0.5F, hp - 1.0F);
            float minDmg = Math.min(maxSafe, 3.0F);
            float upperDmg = Math.min(maxSafe, 11.0F);
            float dmg = upperDmg > minDmg
                    ? Mth.lerp(this.random.nextFloat(), minDmg, upperDmg)
                    : maxSafe;
            victim.setHealth(Math.max(1.0F, hp - dmg));
        }
        victim.hurtTime = 10;
        victim.hurtDuration = 10;
        serverLevel.playSound(null, victim.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1.2F, 0.85F);
        serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, victim.getX(), victim.getY() + 1.0D, victim.getZ(),
                10, 0.35D, 0.45D, 0.35D, 0.1D);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            if (this.getState() == STATE_GRAB) {
                return state.setAndContinue(ANIM_GRAB);
            }
            if (this.getState() == STATE_ANGRY || state.isMoving()) {
                return state.setAndContinue(ANIM_CHASE);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(DefaultAnimations.triggerOnlyController(this)
                .triggerableAnim("grab", ANIM_GRAB));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
