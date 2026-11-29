package com.underworld.mod.entity;

import com.underworld.mod.registry.ModDimensions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class HumansEntity extends PathfinderMob {
    private static final String[] RANDOM_WORDS = {
            "chair", "window", "lamp", "stone", "bread", "cloud", "table", "mirror",
            "apple", "paper", "brick", "clock", "forest", "river", "fence", "grass",
            "floor", "water", "iron", "glass", "bottle", "pillow", "shadow", "carpet",
            "pencil", "button", "ladder", "bucket", "door", "roof", "flower", "street",
            "bridge", "island", "sky", "wool", "sand", "wire", "void", "plank",
            "house", "tower", "stair", "light", "stone", "leaf", "box", "shoe"
    };

    private String generatedName = "";

    public HumansEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    private String generateRandomWordNick(RandomSource rng) {
        String a = RANDOM_WORDS[rng.nextInt(RANDOM_WORDS.length)];
        String b = RANDOM_WORDS[rng.nextInt(RANDOM_WORDS.length)];
        int style = rng.nextInt(3);
        if (style == 0) {
            return a + "_" + b;
        } else if (style == 1) {
            return a + Character.toUpperCase(b.charAt(0)) + b.substring(1);
        } else {
            return a + b + (rng.nextInt(90) + 10);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (this.generatedName.isEmpty()) {
            this.generatedName = generateRandomWordNick(level.getRandom());
            this.setCustomName(Component.literal(this.generatedName));
            this.setCustomNameVisible(true);
        }
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!this.generatedName.isEmpty()) {
            tag.putString("HumanWordName", this.generatedName);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HumanWordName")) {
            this.generatedName = tag.getString("HumanWordName");
            if (!this.generatedName.isEmpty()) {
                this.setCustomName(Component.literal(this.generatedName));
                this.setCustomNameVisible(true);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.generatedName.isEmpty()) {
                this.generatedName = generateRandomWordNick(this.random);
                this.setCustomName(Component.literal(this.generatedName));
                this.setCustomNameVisible(true);
            }
            if (ModDimensions.isSkyCity(this.level()) && this.getY() < 32.0D) {
                this.discard();
            }
        }
    }

    // Zero collision with players or other entities
    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, amount);
    }
}
