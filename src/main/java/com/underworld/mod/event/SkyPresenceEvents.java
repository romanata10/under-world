package com.underworld.mod.event;

import com.underworld.mod.entity.StarEntity;
import com.underworld.mod.entity.TheEyesEntity;
import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModEffects;
import com.underworld.mod.registry.ModEntities;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Things that happen above you.
 *
 * <ul>
 *   <li><b>star</b> - a small white star hovering over the ground. Touch it and the world goes
 *       white for five seconds with a piercing ring, then the star is gone. Overworld, Nether,
 *       and very rarely over Sky City.</li>
 *   <li><b>the eyes</b> - a pair of eyes in the sky, or far away on the horizon. He watches.
 *       Get close and he is simply not there any more.</li>
 *   <li><b>water in the sky</b> - a spring, hanging in the air, quietly pouring nothing.</li>
 *   <li><b>moon eye</b> - some nights the moon opens one eye and looks at you. It stays open
 *       until the next night, then the event is over.</li>
 * </ul>
 */
public final class SkyPresenceEvents {
    /** One star at a time per level. Stars are entities now, keyed by UUID. */
    private static final java.util.Map<net.minecraft.resources.ResourceKey<Level>, UUID> ACTIVE_STARS =
            new ConcurrentHashMap<>();
    /** One pair of eyes per level. */
    private static final java.util.Map<net.minecraft.resources.ResourceKey<Level>, UUID> ACTIVE_EYES =
            new ConcurrentHashMap<>();
    /** A sky spring, per level. */
    private static final java.util.Map<net.minecraft.resources.ResourceKey<Level>, BlockPos> ACTIVE_SPRINGS =
            new ConcurrentHashMap<>();
    /** Nights on which the moon has opened an eye: level + the day number it started on. */
    private static final java.util.Map<net.minecraft.resources.ResourceKey<Level>, Long> MOON_EYE_NIGHT =
            new ConcurrentHashMap<>();

    private SkyPresenceEvents() {}

    /** Push the current state to one player (login, respawn, dimension change). */
    public static void syncMoonEyeTo(ServerLevel level, ServerPlayer player) {
        com.underworld.mod.network.NetworkHandler.syncMoonEye(player, isMoonEyeOpen(level));
    }

    /** Is the moon watching tonight? Used by the client renderer. */
    public static boolean isMoonEyeOpen(ServerLevel level) {
        Long night = MOON_EYE_NIGHT.get(level.dimension());
        if (night == null) {
            return false;
        }
        long day = level.getDayTime() / 24000L;
        boolean stillSameNight = day == night;
        if (!stillSameNight) {
            MOON_EYE_NIGHT.remove(level.dimension());
            for (ServerPlayer player : level.players()) {
                com.underworld.mod.network.NetworkHandler.syncMoonEye(player, false);
            }
            return false;
        }
        return true;
    }

    /** Called a few times a second from the director. */
    public static void tick(MinecraftServer server) {
        tickSkyHouseEyes(server);
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld != null) {
            tickStars(overworld);
            tickEyes(overworld);
            tickMoonEye(overworld);
            if (server.getTickCount() % 200 == 0) {
                tickSkyWater(overworld);
            }
        }
        ServerLevel nether = server.getLevel(Level.NETHER);
        if (nether != null) {
            tickStars(nether);
            tickEyes(nether);
        }
        ServerLevel skyCity = server.getLevel(ModDimensions.SKY_CITY);
        if (skyCity != null && server.getTickCount() % 20 == 0) {
            tickSkyCityStars(skyCity);
        }
    }

    /**
     * A handful of Sky Eyes live in the Sky House, drifting between the rooms.
     *
     * <p>Kept deliberately sparse: they are meant to be met, not farmed.
     */
    private static void tickSkyHouseEyes(MinecraftServer server) {
        ServerLevel skyHouse = server.getLevel(ModDimensions.SKY_HOUSE);
        if (skyHouse == null || skyHouse.players().isEmpty()) {
            return;
        }
        if (skyHouse.getRandom().nextInt(120) != 0) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(skyHouse);
        if (target == null) {
            return;
        }
        long nearby = skyHouse.getEntities(ModEntities.SKY_EYE.get(),
                e -> e.distanceToSqr(target) < 96.0D * 96.0D).size();
        if (nearby >= 2) {
            return;
        }
        var eye = ModEntities.SKY_EYE.get().create(skyHouse);
        if (eye == null) {
            return;
        }
        double angle = skyHouse.getRandom().nextDouble() * Math.PI * 2.0D;
        double distance = 26.0D + skyHouse.getRandom().nextDouble() * 26.0D;
        double x = target.getX() + Math.cos(angle) * distance;
        double z = target.getZ() + Math.sin(angle) * distance;
        double y = com.underworld.mod.world.dimension.SkyHouseChunkGenerator.FLOOR_Y + 2.5D;
        eye.moveTo(x, y, z, skyHouse.getRandom().nextFloat() * 360.0F, 0.0F);
        skyHouse.addFreshEntity(eye);
    }

    /**
     * A star over Sky City is the rare one: about one every twenty in-game minutes, and only
     * when the city is quiet. {@link #tickStars} is far too eager for that - it rolls every
     * twenty ticks and would put a star over the city all the time.
     */
    private static void tickSkyCityStars(ServerLevel skyCity) {
        if (skyCity.players().isEmpty()) {
            return;
        }
        UUID existing = ACTIVE_STARS.get(skyCity.dimension());
        if (existing != null) {
            if (skyCity.getEntity(existing) instanceof StarEntity star && star.isAlive()) {
                return;
            }
            ACTIVE_STARS.remove(skyCity.dimension());
        }
        // 1 in 60 checks, and a check runs twice a second: roughly one every half hour
        if (skyCity.getRandom().nextInt(3600) != 0) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(skyCity);
        if (target == null) {
            return;
        }
        spawnStar(skyCity, target);
    }

    // ------------------------------------------------------------------ star

    private static void tickStars(ServerLevel level) {
        if (level.players().isEmpty()) {
            return;
        }
        UUID existing = ACTIVE_STARS.get(level.dimension());
        if (existing != null) {
            if (level.getEntity(existing) instanceof StarEntity star && star.isAlive()) {
                return;
            }
            ACTIVE_STARS.remove(level.dimension());
        }
        if (level.getRandom().nextInt(600) != 0) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(level);
        if (target == null) {
            return;
        }
        spawnStar(level, target);
    }

    /**
     * Puts a star a dozen or two blocks out in front of a player, hanging just above the
     * ground. It is a real entity: it can be hit, saved, and found with a name tag.
     */
    public static StarEntity spawnStar(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = 18.0D + random.nextDouble() * 14.0D;
        double x = player.getX() + Math.cos(angle) * distance;
        double z = player.getZ() + Math.sin(angle) * distance;
        int surface = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mth.floor(x), Mth.floor(z));
        double y = surface + 1.6D + random.nextDouble() * 1.2D;
        return spawnStarAt(level, x, y, z);
    }

    /** Puts a star at an exact spot. */
    public static StarEntity spawnStarAt(ServerLevel level, double x, double y, double z) {
        StarEntity star = ModEntities.STAR.get().create(level);
        if (star == null) {
            return null;
        }
        star.moveTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(star);
        ACTIVE_STARS.put(level.dimension(), star.getUUID());
        level.playSound(null, star.blockPosition(), ModSounds.WORKER_BEEP.get(), SoundSource.AMBIENT, 0.45F, 2.0F);
        return star;
    }

    /** The flash itself, kept public so the star entity and the command share one implementation. */
    public static void flash(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(ModEffects.FLASH.get(), 100, 0, false, false, true));
        level.playSound(null, player.blockPosition(), ModSounds.FLASH_RING.get(), SoundSource.PLAYERS, 1.0F, 2.0F);
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.4D, 0.4D, 0.4D, 0.12D);
    }

    /** Command entry: put a pair of eyes in the sky right now, ignoring all chance rolls. */
    public static boolean forceTheEyes(ServerLevel level, ServerPlayer target) {
        TheEyesEntity eyes = ModEntities.THE_EYES.get().create(level);
        if (eyes == null) {
            return false;
        }
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = 30.0D;
        double x = target.getX() + Math.cos(angle) * distance;
        double z = target.getZ() + Math.sin(angle) * distance;
        double y = target.getY() + 22.0D;
        eyes.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(eyes);
        ACTIVE_EYES.put(level.dimension(), eyes.getUUID());
        level.playSound(null, eyes.blockPosition(), ModSounds.EYES_OF_FUN_SPOT.get(),
                SoundSource.AMBIENT, 0.9F, 0.5F);
        return true;
    }

    /** Command entry: force tonight's moon to open an eye. */
    public static void forceMoonEye(ServerLevel level, ServerPlayer target) {
        long day = level.getDayTime() / 24000L;
        MOON_EYE_NIGHT.put(level.dimension(), day);
        for (ServerPlayer player : level.players()) {
            com.underworld.mod.network.NetworkHandler.syncMoonEye(player, true);
        }
        level.playSound(null, target.blockPosition(), ModSounds.MOON_EYE_OPEN.get(),
                SoundSource.AMBIENT, 1.2F, 0.6F);
    }

    /** Command entry: a spring of water in the sky, right above the player. */
    public static boolean forceSkyWater(ServerLevel level, ServerPlayer target) {
        BlockPos pos = target.blockPosition().above(16 + level.getRandom().nextInt(10));
        if (!level.getBlockState(pos).isAir()) {
            return false;
        }
        level.setBlock(pos, ModBlocks.SKY_SPRING.get().defaultBlockState(), 3);
        ACTIVE_SPRINGS.put(level.dimension(), pos);
        return true;
    }

    // ------------------------------------------------------------------ the eyes

    private static void tickEyes(ServerLevel level) {
        if (level.players().isEmpty()) {
            return;
        }
        UUID existing = ACTIVE_EYES.get(level.dimension());
        if (existing != null) {
            if (level.getEntity(existing) instanceof TheEyesEntity eyes && eyes.isAlive()) {
                return;
            }
            ACTIVE_EYES.remove(level.dimension());
        }
        if (level.getRandom().nextInt(900) != 0) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(level);
        if (target == null) {
            return;
        }
        TheEyesEntity eyes = ModEntities.THE_EYES.get().create(level);
        if (eyes == null) {
            return;
        }
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = 40.0D + random.nextDouble() * 40.0D;
        double x = target.getX() + Math.cos(angle) * distance;
        // either straight above the horizon, or very high up
        boolean high = random.nextBoolean();
        double y = high
                ? target.getY() + 38.0D + random.nextDouble() * 18.0D
                : target.getY() + 6.0D + random.nextDouble() * 10.0D;
        double z = target.getZ() + Math.sin(angle) * distance;
        eyes.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
        eyes.setYHeadRot(eyes.getYRot());
        level.addFreshEntity(eyes);
        ACTIVE_EYES.put(level.dimension(), eyes.getUUID());
        level.playSound(null, eyes.blockPosition(), ModSounds.EYES_OF_FUN_SPOT.get(),
                SoundSource.AMBIENT, 0.75F, 0.5F);
    }

    // ------------------------------------------------------------------ moon eye

    private static void tickMoonEye(ServerLevel level) {
        if (!level.isNight() || level.getDayTime() % 24000L > 18000L) {
            return;
        }
        long day = level.getDayTime() / 24000L;
        if (MOON_EYE_NIGHT.containsKey(level.dimension())) {
            return;
        }
        if (level.getRandom().nextInt(2600) != 0) {
            return;
        }
        MOON_EYE_NIGHT.put(level.dimension(), day);
        for (ServerPlayer player : level.players()) {
            com.underworld.mod.network.NetworkHandler.syncMoonEye(player, true);
            level.playSound(null, player.blockPosition(), ModSounds.MOON_EYE_OPEN.get(),
                    SoundSource.AMBIENT, 1.0F, 0.6F);
        }
    }

    // ------------------------------------------------------------------ water in the sky

    private static void tickSkyWater(ServerLevel level) {
        BlockPos existing = ACTIVE_SPRINGS.get(level.dimension());
        if (existing != null) {
            BlockState state = level.getBlockState(existing);
            if (state.is(Blocks.WATER) || state.is(ModBlocks.SKY_SPRING.get())) {
                if (level.getNearestPlayer(existing.getX(), existing.getY(), existing.getZ(), 128.0D, false) == null) {
                    level.removeBlock(existing, false);
                    ACTIVE_SPRINGS.remove(level.dimension());
                }
                return;
            }
            ACTIVE_SPRINGS.remove(level.dimension());
        }
        if (!level.isRaining() || level.getRandom().nextInt(24) != 0) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(level);
        if (target == null) {
            return;
        }
        RandomSource random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = 12.0D + random.nextDouble() * 22.0D;
        int x = Mth.floor(target.getX() + Math.cos(angle) * distance);
        int z = Mth.floor(target.getZ() + Math.sin(angle) * distance);
        int y = Mth.floor(target.getY()) + 14 + random.nextInt(14);
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.getBlockState(pos).isAir()) {
            return;
        }
        level.setBlock(pos, ModBlocks.SKY_SPRING.get().defaultBlockState(), 3);
        ACTIVE_SPRINGS.put(level.dimension(), pos);
    }

    @Nullable
    private static ServerPlayer pickSurvivalPlayer(ServerLevel level) {
        List<ServerPlayer> candidates = level.getPlayers(p -> !p.isCreative() && !p.isSpectator() && p.isAlive());
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(level.getRandom().nextInt(candidates.size()));
    }

    /** Called when a player leaves so nothing is left pointing at a dead level. */
    public static void clearLevel(net.minecraft.resources.ResourceKey<Level> dimension) {
        ACTIVE_STARS.remove(dimension);
        ACTIVE_EYES.remove(dimension);
        ACTIVE_SPRINGS.remove(dimension);
        MOON_EYE_NIGHT.remove(dimension);
    }

    /** Distance check helper used by the star block to find who touched it. */
    public static boolean nearAnyPlayer(ServerLevel level, BlockPos pos, double radius) {
        return level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                radius, false) != null;
    }
}
