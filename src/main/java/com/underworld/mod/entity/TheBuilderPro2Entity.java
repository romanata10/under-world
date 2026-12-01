package com.underworld.mod.entity;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * the_builder_pro2 — a former player left behind inside The House.
 *
 * <p>He silently watches visitors, occasionally drains two hearts and gives them back,
 * then screams {@code VOID VOID VOID VOID} into chat in pitch-black text, breaks through
 * the walls while sprinting at his victim and tears them apart on contact.
 */
public class TheBuilderPro2Entity extends Monster implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("move.walk");
    private static final RawAnimation ANIM_WATCH = RawAnimation.begin().thenLoop("misc.watch");
    private static final RawAnimation ANIM_SCREAM = RawAnimation.begin().thenPlay("misc.scream");

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private boolean screamAnimPending = false;
    public static final int PHASE_WATCHING = 0;
    public static final int PHASE_HUNTING = 1;

    private static final EntityDataAccessor<Integer> DATA_PHASE =
            SynchedEntityData.defineId(TheBuilderPro2Entity.class, EntityDataSerializers.INT);

    private int watchTicks = 0;
    private int siphonCooldown = 220;
    private int chatCooldown = 0;
    private int breakCooldown = 0;
    private boolean killHandled = false;

    @Nullable
    private UUID siphonTarget = null;
    private float pendingRestore = 0.0F;
    private int restoreTicks = 0;

    public TheBuilderPro2Entity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setMaxUpStep(1.25F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_PHASE, PHASE_WATCHING);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isHunting() ? EntityDimensions.scalable(0.72F, 2.15F) : super.getDimensions(pose);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_PHASE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BuilderPhase", this.entityData.get(DATA_PHASE));
        tag.putInt("BuilderWatchTicks", this.watchTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_PHASE, tag.getInt("BuilderPhase"));
        this.watchTicks = tag.getInt("BuilderWatchTicks");
    }

    public boolean isHunting() {
        return this.entityData.get(DATA_PHASE) == PHASE_HUNTING;
    }

    public void setHunting(boolean hunting) {
        this.entityData.set(DATA_PHASE, hunting ? PHASE_HUNTING : PHASE_WATCHING);
        this.refreshDimensions();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.55D) {
            @Override
            public boolean canUse() {
                return !TheBuilderPro2Entity.this.isHunting() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 64.0F) {
            @Override
            public boolean canUse() {
                return !TheBuilderPro2Entity.this.isHunting() && super.canUse();
            }
        });
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && !this.isHunting()
                && this.level() instanceof ServerLevel sl && source.getEntity() != null) {
            beginHunt(sl, source.getEntity() instanceof ServerPlayer sp ? sp : null);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl
                && target instanceof ServerPlayer sp) {
            killPlayer(sl, sp);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.chatCooldown > 0) this.chatCooldown--;
        if (this.breakCooldown > 0) this.breakCooldown--;
        if (this.siphonCooldown > 0) this.siphonCooldown--;

        this.tickPendingRestore(sl);

        ServerPlayer target = findNearestSurvivalPlayer(sl, 96.0D);
        if (target == null) {
            if (this.isHunting()) {
                this.getNavigation().stop();
            }
            return;
        }

        if (!this.isHunting()) {
            this.watchTicks++;
            this.getLookControl().setLookAt(target, 40.0F, 40.0F);
            this.getNavigation().stop();

            if (this.siphonCooldown <= 0 && this.distanceToSqr(target) <= 40.0D * 40.0D) {
                siphonHealth(sl, target);
                this.siphonCooldown = 240 + this.random.nextInt(160);
            }

            if (this.watchTicks == 60 && this.distanceToSqr(target) <= 48.0D * 48.0D) {
                sl.playSound(null, this.blockPosition(), ModSounds.BUILDER_WATCH.get(), SoundSource.HOSTILE, 1.2F, 0.8F);
            }
            if (this.distanceToSqr(target) <= 7.0D * 7.0D || this.watchTicks > 900) {
                beginHunt(sl, target);
            }
            return;
        }

        // Hunting: scream the void chant, sprint after the victim and smash through walls
        if (this.chatCooldown <= 0) {
            broadcastVoidChant(sl);
            this.chatCooldown = 90;
        }
        this.setTarget(target);
        this.getLookControl().setLookAt(target, 60.0F, 60.0F);
        this.getNavigation().moveTo(target, 1.9D);
        if (this.horizontalCollision && this.onGround()) {
            this.jumpFromGround();
        }
        if (UnderWorldConfigHolder.isBuilderBreakBlocksEnabled() && this.breakCooldown <= 0) {
            if (smashBlocksToward(sl, target)) {
                this.breakCooldown = 5;
            }
        }
        if (this.tickCount % 24 == 0) {
            sl.playSound(null, this.blockPosition(), ModSounds.BUILDER_SCREAM.get(), SoundSource.HOSTILE, 1.9F, 0.72F);
        }
        if (this.tickCount % 3 == 0) {
            sl.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.2D, this.getZ(),
                    2, 0.3D, 0.9D, 0.3D, 0.01D);
        }

        if (!this.killHandled && this.distanceToSqr(target) <= 2.6D * 2.6D) {
            killPlayer(sl, target);
        }
    }

    private void tickPendingRestore(ServerLevel level) {
        if (this.restoreTicks > 0) {
            this.restoreTicks--;
            if (this.restoreTicks == 0 && this.siphonTarget != null) {
                ServerPlayer p = level.getServer().getPlayerList().getPlayer(this.siphonTarget);
                if (p != null && p.isAlive()) {
                    p.setHealth(Math.min(p.getMaxHealth(), p.getHealth() + this.pendingRestore));
                    p.sendSystemMessage(Component.translatable("message.under_world.builder_hp_returned")
                            .withStyle(ChatFormatting.DARK_GRAY));
                }
                this.siphonTarget = null;
                this.pendingRestore = 0.0F;
            }
        }
    }

    private void siphonHealth(ServerLevel level, ServerPlayer victim) {
        if (victim.isCreative() || victim.isSpectator() || victim.getHealth() <= 4.0F) {
            return;
        }
        float drain = Math.min(4.0F, victim.getHealth() - 2.0F);
        if (drain <= 0.0F) {
            return;
        }
        victim.setHealth(victim.getHealth() - drain);
        victim.hurt(this.damageSources().magic(), 0.0F);
        victim.sendSystemMessage(Component.translatable("message.under_world.builder_hp_taken")
                .withStyle(ChatFormatting.DARK_GRAY));
        level.playSound(null, victim.blockPosition(), ModSounds.BUILDER_SIPHON.get(), SoundSource.HOSTILE, 1.1F, 0.85F);
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, victim.getX(), victim.getY() + 1.2D, victim.getZ(),
                12, 0.4D, 0.6D, 0.4D, 0.02D);

        this.siphonTarget = victim.getUUID();
        this.pendingRestore = drain;
        this.restoreTicks = 60;
    }

    private void beginHunt(ServerLevel level, @Nullable ServerPlayer preferred) {
        if (this.isHunting()) {
            return;
        }
        this.setHunting(true);
        this.watchTicks = 0;
        this.chatCooldown = 0;
        level.playSound(null, this.blockPosition(), ModSounds.BUILDER_SCREAM.get(), SoundSource.HOSTILE, 2.6F, 0.6F);
        this.triggerAnim("Actions", "scream");
        level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 1.2D, this.getZ(),
                42, 0.6D, 1.2D, 0.6D, 0.08D);
        broadcastVoidChant(level);
        if (preferred != null) {
            this.setTarget(preferred);
        }
    }

    private void broadcastVoidChant(ServerLevel level) {
        Component chant = Component.literal("VOID VOID VOID VOID").withStyle(ChatFormatting.BLACK);
        for (ServerPlayer p : level.players()) {
            p.sendSystemMessage(chant);
        }
    }

    private boolean smashBlocksToward(ServerLevel level, ServerPlayer target) {
        var dir = target.position().subtract(this.position());
        if (dir.lengthSqr() < 0.01D) {
            return false;
        }
        var norm = dir.normalize();
        BlockPos ahead = BlockPos.containing(this.getX() + norm.x * 1.3D, this.getY() + 1.0D, this.getZ() + norm.z * 1.3D);
        boolean broke = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = ahead.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir() || !state.getFluidState().isEmpty()) {
                        continue;
                    }
                    float hardness = state.getDestroySpeed(level, p);
                    if (hardness < 0.0F || hardness > 30.0F
                            || state.is(Blocks.BEDROCK) || state.is(Blocks.OBSIDIAN)
                            || state.is(Blocks.END_PORTAL_FRAME) || state.is(Blocks.BARRIER)) {
                        continue;
                    }
                    level.destroyBlock(p, false);
                    broke = true;
                }
            }
        }
        if (broke) {
            level.playSound(null, ahead, SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.6F, 0.7F);
        }
        return broke;
    }

    private void killPlayer(ServerLevel level, ServerPlayer victim) {
        if (this.killHandled || victim.isCreative() || victim.isSpectator() || !victim.isAlive()) {
            return;
        }
        this.killHandled = true;
        level.playSound(null, victim.blockPosition(), ModSounds.BUILDER_KILL.get(), SoundSource.HOSTILE, 2.2F, 0.7F);
        victim.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE / 4.0F);
        this.discard();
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

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 3, state -> {
            if (this.isHunting()) {
                return state.setAndContinue(state.isMoving() ? ANIM_WALK : ANIM_WATCH);
            }
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_WATCH);
        }));
        controllers.add(new AnimationController<>(this, "Actions", state -> software.bernie.geckolib.core.object.PlayState.STOP)
                .triggerableAnim("scream", ANIM_SCREAM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animCache;
    }

    public float getWatchSway(float partialTick) {
        return Mth.sin((this.tickCount + partialTick) * 0.05F) * 0.035F;
    }
}
