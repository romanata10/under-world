package com.underworld.mod.entity;

import com.underworld.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * "the older models": harmless floating white/black wireframe-like prototype entities
 * inside BETA_AI_TEST_01_VOID_UNDERINTERNET_404 that wander calmly and output fragments
 * of old source code or pleas for help into chat.
 */
public class OlderModelEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation ANIM_FLOAT = RawAnimation.begin().thenLoop("animation.the_older_models.float");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int chatTimer;

    public OlderModelEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 0;
        this.chatTimer = 90 + level.random.nextInt(150);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 24.0F));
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
        return ModSounds.OLDER_MODEL_CODE.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel) this.level();
        if (--this.chatTimer <= 0) {
            this.chatTimer = 180 + this.random.nextInt(180);
            Player nearest = serverLevel.getNearestPlayer(this, 48.0D);
            if (nearest instanceof ServerPlayer sp) {
                int line = 1 + this.random.nextInt(10);
                boolean isCode = (line % 2 == 0);
                ChatFormatting color = isCode ? ChatFormatting.GREEN : ChatFormatting.GRAY;
                sp.displayClientMessage(
                        Component.literal("<the older model> ").withStyle(ChatFormatting.WHITE)
                                .append(Component.translatable("message.under_world.older_model." + line).withStyle(color)),
                        false
                );
                serverLevel.playSound(null, this.blockPosition(), ModSounds.OLDER_MODEL_CODE.get(), SoundSource.NEUTRAL, 0.85F, 0.9F + this.random.nextFloat() * 0.3F);
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 6, state -> state.setAndContinue(ANIM_FLOAT)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
