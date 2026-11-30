package com.underworld.mod.entity;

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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

public class LoverGamesEntity extends Monster implements GeoEntity {
    public static final int STATE_WATCH = 0;
    public static final int STATE_RAGE = 1;

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(LoverGamesEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.lover_games_1337.idle");
    private static final RawAnimation ANIM_CHASE = RawAnimation.begin().thenLoop("animation.lover_games_1337.chase");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("animation.lover_games_1337.attack");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int watchTicks = 0;
    private int nextWarnChatTick = 40;
    private int warnLineIdx = 0;
    private int nextRageChatTick = 20;
    private int rageLineIdx = 0;
    private int idleNoTargetTicks = 0;

    public LoverGamesEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.setMaxUpStep(1.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 65.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 9.5D)
                .add(Attributes.FOLLOW_RANGE, 56.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_WATCH);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true) {
            @Override
            public boolean canUse() {
                return LoverGamesEntity.this.getState() == STATE_RAGE && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return LoverGamesEntity.this.getState() == STATE_RAGE && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 48.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false,
                target -> LoverGamesEntity.this.getState() == STATE_RAGE));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setState(STATE_WATCH);
        this.watchTicks = 0;
        this.nextWarnChatTick = 25;
        return data;
    }

    public int getState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setState(int state) {
        this.entityData.set(DATA_STATE, state);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("LoverState", this.getState());
        tag.putInt("WatchTicks", this.watchTicks);
        tag.putInt("WarnIdx", this.warnLineIdx);
        tag.putInt("RageIdx", this.rageLineIdx);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LoverState")) this.setState(tag.getInt("LoverState"));
        if (tag.contains("WatchTicks")) this.watchTicks = tag.getInt("WatchTicks");
        if (tag.contains("WarnIdx")) this.warnLineIdx = tag.getInt("WarnIdx");
        if (tag.contains("RageIdx")) this.rageLineIdx = tag.getInt("RageIdx");
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && this.getState() == STATE_WATCH && this.level() instanceof ServerLevel sl) {
            Player attacker = source.getEntity() instanceof Player p && !p.isCreative() && !p.isSpectator() ? p : null;
            triggerRage(sl, attacker);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Player nearest = serverLevel.getNearestPlayer(this, 56.0D);
        if (this.getState() == STATE_WATCH) {
            this.getNavigation().stop();
            this.setTarget(null);
            if (nearest != null) {
                this.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
                this.lookAt(EntityAnchorArgument.Anchor.EYES, nearest.getEyePosition());
            }

            this.watchTicks++;
            if (this.watchTicks == this.nextWarnChatTick && nearest != null) {
                sendChatLine(serverLevel, "chat.under_world.lover_games.warn_" + (this.warnLineIdx % 4), ChatFormatting.YELLOW);
                this.warnLineIdx++;
                this.nextWarnChatTick = this.watchTicks + 95 + this.random.nextInt(45);
                serverLevel.playSound(null, this.blockPosition(), ModSounds.LOVER_WARN.get(), SoundSource.HOSTILE, 1.3F, 0.95F);
            }

            boolean closeApproach = nearest != null && !nearest.isCreative() && !nearest.isSpectator()
                    && this.distanceToSqr(nearest) <= 6.5D * 6.5D && this.watchTicks >= 80;
            boolean stayedTooLong = nearest != null && !nearest.isCreative() && !nearest.isSpectator()
                    && this.watchTicks >= 420;
            if (closeApproach || stayedTooLong) {
                triggerRage(serverLevel, nearest);
            } else if (nearest == null && this.watchTicks > 900) {
                this.discard();
            }
            return;
        }

        // STATE_RAGE
        if (this.getTarget() == null || !this.getTarget().isAlive()) {
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator() && nearest.isAlive()) {
                this.setTarget(nearest);
                this.idleNoTargetTicks = 0;
            } else {
                this.idleNoTargetTicks++;
                if (this.idleNoTargetTicks > 400) {
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(),
                            12, 0.4D, 0.7D, 0.4D, 0.03D);
                    this.discard();
                }
                return;
            }
        } else {
            this.idleNoTargetTicks = 0;
        }

        if (this.horizontalCollision && this.onGround()) {
            this.jumpFromGround();
        }
        if (this.tickCount % 16 == 0) {
            serverLevel.playSound(null, this.blockPosition(), ModSounds.LOVER_STEP.get(), SoundSource.HOSTILE, 0.95F, 0.9F);
        }
        if (--this.nextRageChatTick <= 0) {
            sendChatLine(serverLevel, "chat.under_world.lover_games.rage_" + (this.rageLineIdx % 4), ChatFormatting.RED);
            this.rageLineIdx++;
            this.nextRageChatTick = 85 + this.random.nextInt(55);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.LOVER_RAGE.get(), SoundSource.HOSTILE, 1.6F, 0.92F);
        }
    }

    public void triggerRage(ServerLevel serverLevel, @Nullable Player target) {
        if (this.getState() == STATE_RAGE) {
            return;
        }
        this.setState(STATE_RAGE);
        if (target != null && !target.isCreative() && !target.isSpectator() && target.isAlive()) {
            this.setTarget(target);
        }
        this.nextRageChatTick = 12;
        serverLevel.playSound(null, this.blockPosition(), ModSounds.LOVER_RAGE.get(), SoundSource.HOSTILE, 1.9F, 0.85F);
        serverLevel.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.1D, this.getZ(),
                18, 0.45D, 0.7D, 0.45D, 0.05D);
    }

    private void sendChatLine(ServerLevel serverLevel, String key, ChatFormatting bodyColor) {
        Component msg = Component.literal("<lover_games_1337> ")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.translatable(key).withStyle(bodyColor));
        serverLevel.getServer().getPlayerList().broadcastSystemMessage(msg, false);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.triggerAnim("Actions", "attack");
        return super.doHurtTarget(target);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            if (this.getState() == STATE_RAGE || state.isMoving()) {
                return state.setAndContinue(ANIM_CHASE);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
        controllers.add(DefaultAnimations.triggerOnlyController(this)
                .triggerableAnim("attack", ANIM_ATTACK));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
