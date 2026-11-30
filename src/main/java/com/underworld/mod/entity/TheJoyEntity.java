package com.underworld.mod.entity;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.registry.ModDamageTypes;
import com.underworld.mod.registry.ModEffects;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class TheJoyEntity extends Monster {
    private int lifeTicks = 0;
    private int catchCooldown = 0;

    public TheJoyEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 22;
        this.setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.18D, true));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl
                && target instanceof ServerPlayer sp) {
            if (sp.isCreative() || sp.isSpectator()) {
                return false;
            }
            handleCatch(sl, sp);
            return true;
        }
        return false;
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl
                && player instanceof ServerPlayer sp && this.isAlive()) {
            if (sp.isCreative() || sp.isSpectator()) {
                return;
            }
            if (this.catchCooldown <= 0) {
                handleCatch(sl, sp);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;
        if (this.catchCooldown > 0) {
            this.catchCooldown--;
        }

        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }

        if (this.lifeTicks > 3600) {
            this.discard();
            return;
        }

        if (this.getTarget() instanceof Player p && (p.isCreative() || p.isSpectator() || !p.isAlive())) {
            this.setTarget(null);
        }

        if (this.getTarget() == null) {
            ServerPlayer nearest = findNearestSurvivalPlayer(sl, 44.0D);
            if (nearest != null) {
                this.setTarget(nearest);
            }
        }

        if (this.getTarget() instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
            if (this.horizontalCollision && this.onGround()) {
                this.jumpFromGround();
            }
            if (this.catchCooldown <= 0 && this.distanceToSqr(sp) <= 2.25D * 2.25D) {
                handleCatch(sl, sp);
                return;
            }
        }

        if (this.lifeTicks % 48 == 0) {
            sl.playSound(null, this.blockPosition(), ModSounds.THE_JOY_HUM.get(), SoundSource.HOSTILE, 1.35F, 1.0F);
        }
        if (this.lifeTicks % 6 == 0) {
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.9D, this.getZ(),
                    2, 0.45D, 0.45D, 0.45D, 0.02D);
        }
    }

    private void handleCatch(ServerLevel level, ServerPlayer victim) {
        if (!this.isAlive() || victim.isCreative() || victim.isSpectator()) {
            return;
        }
        this.catchCooldown = 40;

        level.sendParticles(ParticleTypes.FIREWORK, this.getX(), this.getY() + 0.9D, this.getZ(),
                26, 0.55D, 0.55D, 0.55D, 0.14D);
        level.playSound(null, victim.blockPosition(), ModSounds.THE_JOY_CATCH.get(), SoundSource.HOSTILE, 1.85F, 1.0F);

        // Can either kill outright (35% or if already under Joy / low health) OR inflict the Joy effect
        if (victim.hasEffect(ModEffects.JOY.get()) || this.random.nextFloat() < 0.35F || victim.getHealth() <= 6.0F) {
            victim.hurt(ModDamageTypes.joy(level), 99999.0F);
            this.discard();
        } else {
            int duration = UnderWorldConfigHolder.getJoyDurationTicks();
            victim.addEffect(new MobEffectInstance(ModEffects.JOY.get(), duration, 0, false, true, true));
            level.playSound(null, victim.blockPosition(), ModSounds.JOY_LAUGH.get(), SoundSource.HOSTILE, 1.8F, 1.05F);
            this.discard();
        }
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
}
