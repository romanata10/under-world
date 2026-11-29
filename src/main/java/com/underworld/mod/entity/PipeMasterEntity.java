package com.underworld.mod.entity;

import com.underworld.mod.registry.ModDimensions;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PipeMasterEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Boolean> DATA_GRABBING =
            SynchedEntityData.defineId(PipeMasterEntity.class, EntityDataSerializers.BOOLEAN);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("animation.pipe_master_200.idle");
    private static final RawAnimation ANIM_CHASE = RawAnimation.begin().thenLoop("animation.pipe_master_200.chase");
    private static final RawAnimation ANIM_GRAB = RawAnimation.begin().thenPlay("animation.pipe_master_200.grab");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int grabCooldown = 0;
    private int grabAnimTicks = 0;
    private int chatCooldown = 45;
    private int jumpCooldown = 0;
    private int chaseTicks = 0;

    public PipeMasterEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 25;
        this.setMaxUpStep(1.6F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_GRABBING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.18D, true));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 48.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.PIPE_MASTER_WARN.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HANDS_GLITCH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GrabCooldown", this.grabCooldown);
        tag.putInt("ChaseTicks", this.chaseTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.grabCooldown = tag.getInt("GrabCooldown");
        this.chaseTicks = tag.getInt("ChaseTicks");
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.tickCount % 5 == 0) {
                this.level().addParticle(
                        this.random.nextBoolean() ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.ELECTRIC_SPARK,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        this.getY() + 0.5D + this.random.nextDouble() * 1.5D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.7D,
                        0.0D, 0.02D, 0.0D
                );
            }
            return;
        }

        ServerLevel serverLevel = (ServerLevel) this.level();
        if (this.grabCooldown > 0) this.grabCooldown--;
        if (this.jumpCooldown > 0) this.jumpCooldown--;
        if (this.grabAnimTicks > 0) {
            this.grabAnimTicks--;
            if (this.grabAnimTicks == 0) {
                this.entityData.set(DATA_GRABBING, false);
            }
        }

        // If fallen into the deep void inside The Pipes Dreams, warp back up near the nearest player
        if (ModDimensions.isPipesDreams(serverLevel) && this.getY() < 16.0D) {
            Player nearest = serverLevel.getNearestPlayer(this, 128.0D);
            if (nearest != null) {
                this.teleportTo(nearest.getX(), nearest.getY() + 1.0D, nearest.getZ());
                this.setDeltaMovement(Vec3.ZERO);
            } else {
                this.discard();
                return;
            }
        }

        LivingEntity target = this.getTarget();
        ServerPlayer sp = null;
        if (target instanceof ServerPlayer cand && cand.isAlive() && !cand.isCreative() && !cand.isSpectator()) {
            sp = cand;
        } else {
            Player nearest = serverLevel.getNearestPlayer(this, 80.0D);
            if (nearest instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
                this.setTarget(player);
                sp = player;
            }
        }

        if (sp != null) {
            this.chaseTicks++;
            // Navigate aggressively across pipe gaps
            Vec3 toTarget = sp.position().subtract(this.position());
            double horizDist = Math.hypot(toTarget.x, toTarget.z);
            if (horizDist > 2.2D && this.jumpCooldown <= 0) {
                if (!this.onGround() && this.getDeltaMovement().y < -0.1D) {
                    // Air nudge toward player's pipe so he leaps between pipes instead of dropping straight down
                    Vec3 dir = new Vec3(toTarget.x, 0.0D, toTarget.z).normalize();
                    this.setDeltaMovement(dir.x * 0.42D, Math.max(0.28D, toTarget.y > 0.5D ? 0.55D : 0.25D), dir.z * 0.42D);
                    this.jumpCooldown = 18;
                } else if (this.onGround() && (this.horizontalCollision || (toTarget.y > 0.8D && horizDist < 10.0D))) {
                    Vec3 dir = new Vec3(toTarget.x, 0.0D, toTarget.z).normalize();
                    this.setDeltaMovement(dir.x * 0.45D, 0.54D, dir.z * 0.45D);
                    this.jumpCooldown = 16;
                }
            }

            // Dual-personality chat during chase (red insults vs blue desperate warnings)
            if (--this.chatCooldown <= 0) {
                this.chatCooldown = 70 + this.random.nextInt(55);
                sendChaseLine(sp);
            }

            // Catch with the long red arm: remove 50% HP, throw downward off the pipes, and apologize in blue
            double reachSq = 3.4D * 3.4D;
            if (this.grabCooldown <= 0 && this.distanceToSqr(sp) <= reachSq) {
                performGrabAndThrow(serverLevel, sp);
            }
        }
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity entity) {
        if (!this.level().isClientSide && entity instanceof ServerPlayer sp && this.grabCooldown <= 0) {
            performGrabAndThrow((ServerLevel) this.level(), sp);
            return true;
        }
        return false;
    }

    private void performGrabAndThrow(ServerLevel serverLevel, ServerPlayer player) {
        this.grabCooldown = 80;
        this.grabAnimTicks = 18;
        this.entityData.set(DATA_GRABBING, true);
        this.getNavigation().stop();

        // Remove 50% of max HP (leaving at least 1.0F so the downward throw sends the player falling)
        float halfMax = player.getMaxHealth() * 0.5F;
        float targetHealth = Math.max(1.0F, player.getHealth() - halfMax);
        player.setHealth(targetHealth);
        player.hurtTime = 10;
        player.hurtDuration = 10;
        player.hurtMarked = true;

        // Nudge off solid pipe edge if standing directly above pipe blocks so the player falls downward into the void
        BlockPos pPos = player.blockPosition();
        double dropX = player.getX();
        double dropZ = player.getZ();
        boolean foundVoidGap = false;
        for (int r = 1; r <= 4 && !foundVoidGap; r++) {
            int[][] offsets = {{r, 0}, {-r, 0}, {0, r}, {0, -r}, {r, r}, {-r, r}, {r, -r}, {-r, -r}};
            for (int[] off : offsets) {
                BlockPos check = pPos.offset(off[0], -1, off[1]);
                if (serverLevel.getBlockState(check).isAir() && serverLevel.getBlockState(check.above()).isAir()) {
                    dropX = check.getX() + 0.5D;
                    dropZ = check.getZ() + 0.5D;
                    foundVoidGap = true;
                    break;
                }
            }
        }
        if (foundVoidGap) {
            player.teleportTo(dropX, Math.max(player.getY() - 0.5D, 20.0D), dropZ);
        }

        Vec3 away = player.position().subtract(this.position());
        Vec3 horiz = new Vec3(away.x, 0.0D, away.z);
        if (horiz.lengthSqr() < 0.01D) {
            horiz = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            horiz = horiz.normalize();
        }
        player.setDeltaMovement(horiz.x * 0.55D, -1.95D, horiz.z * 0.55D);
        player.hurtMarked = true;

        serverLevel.playSound(null, player.blockPosition(), ModSounds.PIPE_MASTER_GRAB.get(), SoundSource.HOSTILE, 1.8F, 0.88F);
        serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0D, player.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.1D);

        player.displayClientMessage(
                Component.literal("<pipe_master_200> ").withStyle(ChatFormatting.BLUE)
                        .append(Component.translatable("message.under_world.pipe_master.sorry").withStyle(ChatFormatting.BLUE)),
                false
        );
    }

    private void sendChaseLine(ServerPlayer player) {
        boolean redTurn = this.random.nextBoolean();
        int idx = 1 + this.random.nextInt(6);
        if (redTurn) {
            player.displayClientMessage(
                    Component.literal("<pipe_master_200> ").withStyle(ChatFormatting.RED)
                            .append(Component.translatable("message.under_world.pipe_master.red." + idx).withStyle(ChatFormatting.RED)),
                    false
            );
        } else {
            player.displayClientMessage(
                    Component.literal("<pipe_master_200> ").withStyle(ChatFormatting.BLUE)
                            .append(Component.translatable("message.under_world.pipe_master.blue." + idx).withStyle(ChatFormatting.BLUE)),
                    false
            );
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 3, state -> {
            if (this.entityData.get(DATA_GRABBING)) {
                return state.setAndContinue(ANIM_GRAB);
            }
            if (state.isMoving() || this.getDeltaMovement().horizontalDistanceSqr() > 0.002D) {
                return state.setAndContinue(ANIM_CHASE);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
