package com.underworld.mod.entity;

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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class TheInfectedEntity extends PathfinderMob implements GeoEntity {
    public static final String PLAYER_NICK = "saveli_muzikant";

    public static final int STAGE_HELLO = 0;
    public static final int STAGE_WHY_LOOKING = 1;
    public static final int STAGE_PEACE_GIFTED = 2;

    private static final int FIRST_STARE_THRESHOLD_TICKS = 100; // 5 seconds
    private static final int SECOND_STARE_THRESHOLD_TICKS = 55; // ~2.75 seconds continued stare

    private static final EntityDataAccessor<Integer> DATA_STAGE =
            SynchedEntityData.defineId(TheInfectedEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("move.walk");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean sentHello = false;
    private int stareTicks = 0;
    private int calmStayTicks = 0;
    @Nullable
    private UUID targetPlayerUuid;

    public TheInfectedEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setPersistenceRequired();
        this.setCustomName(Component.literal(PLAYER_NICK));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STAGE, STAGE_HELLO);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 48.0F, 1.0F));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.55D));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    public int getStage() {
        return this.entityData.get(DATA_STAGE);
    }

    public void setStage(int stage) {
        this.entityData.set(DATA_STAGE, stage);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        this.setPersistenceRequired();
        this.setCustomName(Component.literal(PLAYER_NICK));
        this.setCustomNameVisible(true);
        return data;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("InfectedStage", this.getStage());
        tag.putBoolean("SentHello", this.sentHello);
        tag.putInt("StareTicks", this.stareTicks);
        tag.putInt("CalmStayTicks", this.calmStayTicks);
        if (this.targetPlayerUuid != null) {
            tag.putUUID("TargetPlayer", this.targetPlayerUuid);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("InfectedStage")) {
            this.setStage(tag.getInt("InfectedStage"));
        }
        this.sentHello = tag.getBoolean("SentHello");
        this.stareTicks = tag.getInt("StareTicks");
        this.calmStayTicks = tag.getInt("CalmStayTicks");
        if (tag.hasUUID("TargetPlayer")) {
            this.targetPlayerUuid = tag.getUUID("TargetPlayer");
        }
        this.setCustomName(Component.literal(PLAYER_NICK));
        this.setCustomNameVisible(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (!this.sentHello) {
            this.sentHello = true;
            sendAsPlayerChat(serverLevel, "chat.under_world.the_infected.hello");
            serverLevel.playSound(null, this.blockPosition(), ModSounds.INFECTED_WHISPER.get(),
                    SoundSource.NEUTRAL, 0.9F, 0.95F);
        }

        int stage = this.getStage();
        Player watcher = findNearestPlayer(serverLevel, 48.0D);

        if (stage == STAGE_HELLO) {
            this.getNavigation().stop();
            if (watcher != null) {
                this.getLookControl().setLookAt(watcher, 30.0F, 30.0F);
                this.targetPlayerUuid = watcher.getUUID();
                if (isPlayerLookingAtMe(serverLevel, watcher)) {
                    this.stareTicks++;
                    if (this.stareTicks >= FIRST_STARE_THRESHOLD_TICKS) {
                        this.stareTicks = 0;
                        this.setStage(STAGE_WHY_LOOKING);
                        sendAsPlayerChat(serverLevel, "chat.under_world.the_infected.why_looking");
                        serverLevel.playSound(null, this.blockPosition(), ModSounds.INFECTED_WHISPER.get(),
                                SoundSource.NEUTRAL, 1.1F, 0.85F);
                    }
                } else if (this.stareTicks > 0) {
                    this.stareTicks = Math.max(0, this.stareTicks - 1);
                }
            }
            return;
        }

        if (stage == STAGE_WHY_LOOKING) {
            this.getNavigation().stop();
            ServerPlayer target = resolveTargetPlayer(serverLevel, watcher);
            if (target != null) {
                this.getLookControl().setLookAt(target, 35.0F, 35.0F);
                if (isPlayerLookingAtMe(serverLevel, target)) {
                    this.stareTicks++;
                    if (this.stareTicks >= SECOND_STARE_THRESHOLD_TICKS) {
                        this.stareTicks = 0;
                        this.setStage(STAGE_PEACE_GIFTED);
                        teleportToPlayerAndGift(serverLevel, target);
                    }
                } else if (this.stareTicks > 0) {
                    this.stareTicks = Math.max(0, this.stareTicks - 1);
                }
            }
            return;
        }

        // STAGE_PEACE_GIFTED: stays nearby peacefully for a short while then quietly vanishes if far
        this.calmStayTicks++;
        if (watcher != null) {
            this.getLookControl().setLookAt(watcher, 25.0F, 25.0F);
        }
        if (this.calmStayTicks > 900 && (watcher == null || this.distanceToSqr(watcher) > 20.0D * 20.0D)) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(),
                    14, 0.35D, 0.7D, 0.35D, 0.02D);
            this.discard();
        }
    }

    private void teleportToPlayerAndGift(ServerLevel serverLevel, ServerPlayer player) {
        serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(),
                18, 0.35D, 0.65D, 0.35D, 0.08D);

        Vec3 lookHoriz = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (lookHoriz.lengthSqr() < 0.01D) {
            lookHoriz = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            lookHoriz = lookHoriz.normalize();
        }

        BlockPos destPos = findSafeSpotInFront(serverLevel, player, lookHoriz);
        this.moveTo(destPos.getX() + 0.5D, destPos.getY(), destPos.getZ() + 0.5D,
                player.getYRot() + 180.0F, 0.0F);
        this.getLookControl().setLookAt(player, 45.0F, 45.0F);

        serverLevel.playSound(null, destPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.85F, 0.9F);
        serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(),
                24, 0.4D, 0.75D, 0.4D, 0.1D);

        ItemStack diamond = new ItemStack(Items.DIAMOND, 1);
        if (!player.getInventory().add(diamond)) {
            player.drop(diamond, false);
        } else {
            player.containerMenu.broadcastChanges();
        }
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.9F, 1.15F);
        sendAsPlayerChat(serverLevel, "chat.under_world.the_infected.help");
    }

    private static BlockPos findSafeSpotInFront(ServerLevel level, ServerPlayer player, Vec3 forward) {
        double[] distances = {2.3D, 2.8D, 1.8D};
        double[] angles = {0.0D, 0.55D, -0.55D, 1.15D, -1.15D, Math.PI};
        for (double dist : distances) {
            for (double angle : angles) {
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double dx = forward.x * cos - forward.z * sin;
                double dz = forward.x * sin + forward.z * cos;
                int x = net.minecraft.util.Mth.floor(player.getX() + dx * dist);
                int z = net.minecraft.util.Mth.floor(player.getZ() + dz * dist);
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos pos = new BlockPos(x, player.getBlockY() + dy, z);
                    BlockState below = level.getBlockState(pos.below());
                    if (!below.isAir() && below.isSolidRender(level, pos.below())
                            && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                            && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                        return pos;
                    }
                }
            }
        }
        return player.blockPosition();
    }

    private boolean isPlayerLookingAtMe(ServerLevel serverLevel, Player player) {
        if (player.isSpectator()) {
            return false;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 target = new Vec3(this.getX(), this.getY() + 1.55D, this.getZ());
        double distSq = eye.distanceToSqr(target);
        if (distSq > 44.0D * 44.0D || distSq < 0.05D) {
            return false;
        }
        Vec3 look = player.getLookAngle().normalize();
        Vec3 toEntity = target.subtract(eye).normalize();
        if (look.dot(toEntity) < 0.88D) {
            return false;
        }
        ClipContext ctx = new ClipContext(eye, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player);
        return serverLevel.clip(ctx).getType() == HitResult.Type.MISS;
    }

    @Nullable
    private Player findNearestPlayer(ServerLevel serverLevel, double range) {
        Player best = null;
        double bestDistSq = range * range;
        for (Player p : serverLevel.players()) {
            if (!p.isAlive() || p.isSpectator()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestDistSq) {
                bestDistSq = d;
                best = p;
            }
        }
        return best;
    }

    @Nullable
    private ServerPlayer resolveTargetPlayer(ServerLevel serverLevel, @Nullable Player fallback) {
        if (this.targetPlayerUuid != null && serverLevel.getPlayerByUUID(this.targetPlayerUuid) instanceof ServerPlayer sp
                && sp.isAlive() && !sp.isSpectator()) {
            return sp;
        }
        if (fallback instanceof ServerPlayer sp) {
            return sp;
        }
        return null;
    }

    private static void sendAsPlayerChat(ServerLevel serverLevel, String translationKey) {
        Component msg = Component.literal("<" + PLAYER_NICK + "> ")
                .withStyle(ChatFormatting.WHITE)
                .append(Component.translatable(translationKey).withStyle(ChatFormatting.WHITE));
        serverLevel.getServer().getPlayerList().broadcastSystemMessage(msg, false);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "State", 4, state -> {
            if (state.isMoving()) {
                return state.setAndContinue(ANIM_WALK);
            }
            return state.setAndContinue(ANIM_IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
