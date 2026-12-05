package com.underworld.mod.event;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.entity.ClockEntity;
import com.underworld.mod.entity.CaveGiantSpiderEntity;
import com.underworld.mod.entity.DemonFishEntity;
import com.underworld.mod.entity.EyesOfFunEntity;
import com.underworld.mod.entity.FriendEntity;
import com.underworld.mod.entity.HandsEntity;
import com.underworld.mod.entity.HumansEntity;
import com.underworld.mod.entity.LivingPylonEntity;
import com.underworld.mod.entity.LoverGamesEntity;
import com.underworld.mod.entity.OlderModelEntity;
import com.underworld.mod.entity.PipeMasterEntity;
import com.underworld.mod.entity.SmileEntity;
import com.underworld.mod.entity.TheBallEntity;
import com.underworld.mod.entity.TheBuilderPro2Entity;
import com.underworld.mod.entity.TheCubeEntity;
import com.underworld.mod.entity.TheDotComEntity;
import com.underworld.mod.entity.TheInfectedEntity;
import com.underworld.mod.entity.TheJoyEntity;
import com.underworld.mod.entity.TheMimicEntity;
import com.underworld.mod.entity.TheSkyEntity;
import com.underworld.mod.entity.TheTruthEntity;
import com.underworld.mod.entity.TreeMimicEntity;
import com.underworld.mod.entity.VoidPlayerEntity;
import com.underworld.mod.entity.WindTurbineStalkerEntity;
import com.underworld.mod.entity.WoolSandwormEntity;
import com.underworld.mod.entity.WorkerEntity;
import com.underworld.mod.network.BedrockMiningPacket;
import com.underworld.mod.network.NetworkHandler;
import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModDamageTypes;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModEntities;
import com.underworld.mod.registry.ModFluids;
import com.underworld.mod.registry.ModSounds;
import com.underworld.mod.util.NoiseEvents;
import com.underworld.mod.world.CoralReefTimeManager;
import com.underworld.mod.world.FunWorldTimeManager;
import com.underworld.mod.world.UnderWorldSavedData;
import com.underworld.mod.world.dimension.BrowserChunkGenerator;
import com.underworld.mod.world.dimension.CoralReefChunkGenerator;
import com.underworld.mod.world.dimension.ErrorChunkGenerator;
import com.underworld.mod.world.dimension.FreedomChunkGenerator;
import com.underworld.mod.world.dimension.HouseChunkGenerator;
import com.underworld.mod.world.dimension.FunWorldChunkGenerator;
import com.underworld.mod.world.dimension.OfficeChunkGenerator;
import com.underworld.mod.world.dimension.MazeChunkGenerator;
import com.underworld.mod.world.dimension.OldCityChunkGenerator;
import com.underworld.mod.world.dimension.PlaygroundChunkGenerator;
import com.underworld.mod.world.dimension.SkyCityChunkGenerator;
import com.underworld.mod.world.dimension.TimeChunkGenerator;
import com.underworld.mod.world.dimension.UnderVoidChunkGenerator;
import com.underworld.mod.world.dimension.VoidcraftChunkGenerator;
import com.underworld.mod.world.dimension.WindOceanChunkGenerator;
import com.underworld.mod.world.structure.StructureBuildUtil;
import com.underworld.mod.world.structure.VoidShrinePiece;
import com.underworld.mod.world.structure.lore.LoreStructureSpawner;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class UnderWorldEventDirector {
    /** When each player last entered The Office?, for the spawn delay. */
    private static final Map<UUID, Long> OFFICE_ENTRY_TICK = new ConcurrentHashMap<>();
    private static final String[] AMBIENT_FRIEND_MESSAGES = {
            "hello?",
            "im your friend",
            "the void",
            "look behind you",
            "come play in the flowers",
            "red bricks.."
    };

    private static final List<ScheduledAction> SCHEDULED_ACTIONS = new ArrayList<>();
    /** Owners for whom a pet has already been rebuilt, so a second copy is never made. */
    private static final java.util.Map<UUID, Long> PET_REBUILT_AT =
            new java.util.concurrent.ConcurrentHashMap<>();
    /** Owners whose pet could not be found at all, and how many checks in a row that happened. */
    private static final java.util.Map<UUID, Integer> PET_LOST_COUNTER =
            new java.util.concurrent.ConcurrentHashMap<>();
    /** How many times a recorded pet has been looked for without being found (guards rebuilds). */
    private static final java.util.Map<UUID, Integer> PET_RESCUE_ATTEMPTS = new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * Tick until which a pet must not be moved again by anybody.
     *
     * <p>This is the fix for the duplicate pets. Two independent paths cross a dimension for the
     * same worker on the same tick: the worker's own {@code tick()} (which does it because he
     * has his owner's dimension) and {@link #collectPet} (which does it because the owner changed
     * dimension). Both call {@code changeDimension}, and whichever loses the race leaves a copy
     * behind - which is exactly the "he cloned himself in the Overworld and even in the Nether"
     * report. A pet that was just moved is now locked for a moment, and both paths respect it.
     */
    private static final java.util.Map<UUID, Long> PET_MOVE_LOCK = new java.util.concurrent.ConcurrentHashMap<>();

    /** How long a pet refuses to be moved again after a crossing, in ticks. */
    private static final int PET_MOVE_LOCK_TICKS = 60;
    /** How long after one rebuild the next rebuild is refused outright: ten minutes. */
    private static final int PET_REBUILD_COOLDOWN = 20 * 60 * 10;

    /** May this pet be moved right now? */
    public static boolean canMovePet(WorkerEntity pet) {
        Long until = PET_MOVE_LOCK.get(pet.getUUID());
        if (until == null) {
            return true;
        }
        MinecraftServer server = pet.getServer();
        long now = server == null ? 0L : server.getTickCount();
        if (now >= until) {
            PET_MOVE_LOCK.remove(pet.getUUID());
            return true;
        }
        return false;
    }

    /** Marks a pet as just crossed, so neither path moves him again this second. */
    public static void lockPetAfterMove(WorkerEntity pet) {
        MinecraftServer server = pet.getServer();
        long now = server == null ? 0L : server.getTickCount();
        PET_MOVE_LOCK.put(pet.getUUID(), now + PET_MOVE_LOCK_TICKS);
    }
    private static final List<PendingKick> PENDING_KICKS = new ArrayList<>();
    /**
     * Remaining spawn-protection ticks per player.
     *
     * <p>This used to be an absolute deadline in the game time of whichever dimension the
     * player happened to be in. Game time is per level, so on a server the deadline could jump
     * backwards (protection that never ends) or forwards (protection that does nothing) as soon
     * as the player changed dimension. A plain countdown ticked from the server tick is immune.
     */
    private static final Map<UUID, Integer> SPAWN_PROTECTION_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> BED_WARP_ROLLS = new ConcurrentHashMap<>();
    private static final Map<UUID, BedrockMineSession> BEDROCK_MINE_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> UNDER_VOID_CROSS_TICKS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> UNDER_VOID_MOB_TTL = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PIPE_MASTER_COUNTDOWNS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> PIPE_MASTER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> MAZE_SMILE_COOLDOWN_UNTIL_TICK = new ConcurrentHashMap<>();

    private UnderWorldEventDirector() {}

    private record BedrockMineSession(BlockPos pos, long startTick) {}

    private static final class ScheduledAction {
        int ticksRemaining;
        final Runnable action;

        ScheduledAction(int ticksRemaining, Runnable action) {
            this.ticksRemaining = ticksRemaining;
            this.action = action;
        }
    }

    private static final class PendingKick {
        final UUID playerUuid;
        int ticksRemaining;
        final Component reason;

        PendingKick(UUID playerUuid, int ticksRemaining, Component reason) {
            this.playerUuid = playerUuid;
            this.ticksRemaining = ticksRemaining;
            this.reason = reason;
        }
    }

    public static void schedule(int delayTicks, Runnable action) {
        synchronized (SCHEDULED_ACTIONS) {
            SCHEDULED_ACTIONS.add(new ScheduledAction(Math.max(1, delayTicks), action));
        }
    }

    public static void schedulePlayerKick(ServerPlayer player, int delayTicks, Component reason) {
        synchronized (PENDING_KICKS) {
            PENDING_KICKS.add(new PendingKick(player.getUUID(), Math.max(1, delayTicks), reason));
        }
    }

    @SubscribeEvent
    public static void onServerStarting(final ServerStartingEvent event) {
        FunWorldTimeManager.bindServer(event.getServer());
        CoralReefTimeManager.bindServer(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(final ServerStoppedEvent event) {
        FunWorldTimeManager.unbindServer();
        CoralReefTimeManager.unbindServer();
        synchronized (SCHEDULED_ACTIONS) {
            SCHEDULED_ACTIONS.clear();
        }
        synchronized (PENDING_KICKS) {
            PENDING_KICKS.clear();
        }
        SPAWN_PROTECTION_TICKS.clear();
        BED_WARP_ROLLS.clear();
        BEDROCK_MINE_SESSIONS.clear();
        UNDER_VOID_CROSS_TICKS.clear();
        UNDER_VOID_MOB_TTL.clear();
        PIPE_MASTER_COUNTDOWNS.clear();
        PIPE_MASTER_COOLDOWN_UNTIL.clear();
        MAZE_SMILE_COOLDOWN_UNTIL_TICK.clear();
    }

    public static void handleBedrockMiningPacket(ServerPlayer player, BlockPos pos, int action) {
        UUID pid = player.getUUID();
        if (action == BedrockMiningPacket.ACTION_ABORT) {
            BEDROCK_MINE_SESSIONS.remove(pid);
            return;
        }
        if (player.isCreative() || player.isSpectator()) {
            BEDROCK_MINE_SESSIONS.remove(pid);
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD)) {
            BEDROCK_MINE_SESSIONS.remove(pid);
            return;
        }
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0D) {
            return;
        }
        if (!level.getBlockState(pos).is(Blocks.BEDROCK) || !player.getMainHandItem().is(Items.DIAMOND_PICKAXE)) {
            BEDROCK_MINE_SESSIONS.remove(pid);
            return;
        }
        if (action == BedrockMiningPacket.ACTION_START) {
            BEDROCK_MINE_SESSIONS.put(pid, new BedrockMineSession(pos.immutable(), level.getGameTime()));
        } else if (action == BedrockMiningPacket.ACTION_COMPLETE) {
            BedrockMineSession session = BEDROCK_MINE_SESSIONS.get(pid);
            if (session != null && session.pos().equals(pos)
                    && (level.getGameTime() - session.startTick()) >= 145L) {
                BEDROCK_MINE_SESSIONS.remove(pid);
                level.destroyBlock(pos, false, player);
                level.playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.4F, 0.65F);
            }
        }
    }

    // ------------------------------------------------------------------
    // v2.10.0 — The House & The Office? directors
    // ------------------------------------------------------------------

    private static final Map<UUID, Long> OFFICE_CHEST_SEEDED = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> HOUSE_CHEST_SEEDED = new ConcurrentHashMap<>();

    /** The Voidcraft abyss now spits you into a stair-tunnel that leads to The House. */
    private static void tickVoidcraftHouseShaft(MinecraftServer server) {
        ServerLevel voidcraft = server.getLevel(ModDimensions.VOIDCRAFT);
        if (voidcraft == null || voidcraft.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(voidcraft.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || player.isOnPortalCooldown()) {
                continue;
            }
            if (player.getY() < voidcraft.getMinBuildHeight() + 6.0D) {
                player.setPortalCooldown(120);
                player.fallDistance = 0.0F;
                ModDimensions.sendToHouseEntrance(player);
            }
        }
    }

    private static void tickTheHouseDimension(MinecraftServer server) {
        ServerLevel house = server.getLevel(ModDimensions.THE_HOUSE);
        if (house == null || house.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(house.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            player.fallDistance = 0.0F;

            // The house has no floor beyond its rooms: whoever slips into the void is
            // dropped back into the flower room instead of falling forever.
            if (player.getY() < 4.0D) {
                BlockPos back = new BlockPos(HouseChunkGenerator.SPAWN_X, HouseChunkGenerator.FLOOR_Y + 1,
                        HouseChunkGenerator.SPAWN_Z);
                player.teleportTo(back.getX() + 0.5D, back.getY(), back.getZ() + 0.5D);
                house.playSound(null, back, ModSounds.HOUSE_AMBIENT.get(), SoundSource.AMBIENT, 1.1F, 0.7F);
                player.displayClientMessage(Component.translatable("message.under_world.house_void_return"), true);
                continue;
            }

            // Demon Fish wait in the flooded cellar pools and The Ball drifts through the halls
            AABB nearby = AABB.ofSize(player.position(), 72.0D, 44.0D, 72.0D);
            int fish = house.getEntitiesOfClass(DemonFishEntity.class, nearby).size();
            if (fish < 2 && house.getRandom().nextFloat() < 0.16F) {
                BlockPos water = findWaterSpotAround(house, player, 10, 26);
                if (water != null) {
                    DemonFishEntity f = ModEntities.DEMON_FISH.get().create(house);
                    if (f != null) {
                        f.moveTo(water.getX() + 0.5D, water.getY(), water.getZ() + 0.5D,
                                house.getRandom().nextFloat() * 360.0F, 0.0F);
                        f.finalizeSpawn(house, house.getCurrentDifficultyAt(water), MobSpawnType.NATURAL, null, null);
                        f.setTarget(player);
                        house.addFreshEntity(f);
                    }
                }
            }
            if (house.getEntitiesOfClass(TheBallEntity.class, nearby).isEmpty()
                    && house.getRandom().nextFloat() < UnderWorldConfigHolder.getTheBallSpawnChance()) {
                triggerTheBallEncounter(house, player);
            }
            if (UnderWorldConfigHolder.isVoidPlayerEnabled()
                    && house.getEntitiesOfClass(VoidPlayerEntity.class, nearby).isEmpty()
                    && house.getRandom().nextFloat() < 0.10F) {
                BlockPos spot = findSpawnPosAroundPlayer(house, player, 12, 24, false);
                if (spot != null) {
                    VoidPlayerEntity vp = ModEntities.VOID_PLAYER.get().create(house);
                    if (vp != null) {
                        vp.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                                house.getRandom().nextFloat() * 360.0F, 0.0F);
                        vp.finalizeSpawn(house, house.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null, null);
                        house.addFreshEntity(vp);
                    }
                }
            }
            // the_builder_pro2 – the former player who never left
            if (UnderWorldConfigHolder.isBuilderEnabled()
                    && house.getEntitiesOfClass(TheBuilderPro2Entity.class, nearby).isEmpty()
                    && house.getRandom().nextDouble() < UnderWorldConfigHolder.getBuilderSpawnChance()) {
                BlockPos spot = findSpawnPosAroundPlayer(house, player, 14, 26, false);
                if (spot != null) {
                    TheBuilderPro2Entity builder = ModEntities.THE_BUILDER_PRO2.get().create(house);
                    if (builder != null) {
                        builder.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 0.0F, 0.0F);
                        builder.finalizeSpawn(house, house.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null, null);
                        house.addFreshEntity(builder);
                        house.playSound(null, spot, ModSounds.BUILDER_WATCH.get(), SoundSource.AMBIENT, 1.1F, 0.75F);
                    }
                }
            }
            // Chests left behind by players who never found the way out
            Long seeded = HOUSE_CHEST_SEEDED.get(player.getUUID());
            if (seeded == null) {
                seedHouseLoreChest(house, player);
                HOUSE_CHEST_SEEDED.put(player.getUUID(), 1L);
            }
            if (server.getTickCount() % 240 == 0) {
                house.playSound(null, player.blockPosition(), ModSounds.HOUSE_AMBIENT.get(),
                        SoundSource.AMBIENT, 0.85F, 0.9F);
            }
        }
    }

    private static void tickTheOfficeDimension(MinecraftServer server) {
        ServerLevel office = server.getLevel(ModDimensions.THE_OFFICE);
        if (office == null || office.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(office.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            long sinceJoin = player.getServer() == null ? 0L : office.getGameTime() - OFFICE_ENTRY_TICK.getOrDefault(player.getUUID(), 0L);
            if (sinceJoin < UnderWorldConfigHolder.getWorkerSpawnDelaySeconds() * 20L) {
                continue;
            }
            // worker is unique inside The Office? *for this player*: one of him near you at a
            // time, so the office stays quiet, but a second player gets their own. A tamed one
            // who is travelling with his owner never counts.
            if (UnderWorldConfigHolder.isWorkerEnabled()
                    && office.getEntitiesOfClass(WorkerEntity.class,
                            AABB.ofSize(player.position(), 384.0D, 128.0D, 384.0D),
                            w -> !w.isTame() && !w.isRemoved()).isEmpty()
                    && office.getRandom().nextDouble() < UnderWorldConfigHolder.getWorkerSpawnChance()) {
                BlockPos spot = findWorkerSpawnSpot(office, player);
                if (spot != null) {
                    WorkerEntity worker = ModEntities.WORKER.get().create(office);
                    if (worker != null) {
                        worker.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                                office.getRandom().nextFloat() * 360.0F, 0.0F);
                        worker.finalizeSpawn(office, office.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null, null);
                        office.addFreshEntity(worker);
                        office.playSound(null, spot, ModSounds.WORKER_LISTEN.get(), SoundSource.AMBIENT, 1.0F, 0.85F);
                        // a distant listen + a whisper, so you know he is out there now
                        player.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable("message.under_world.worker_arrived")
                                        .withStyle(net.minecraft.ChatFormatting.DARK_GRAY), true);
                    }
                }
            }
            // The rare chest that remembers the_computer_boy_
            long key = player.getUUID().getLeastSignificantBits();
            Long seeded = OFFICE_CHEST_SEEDED.get(player.getUUID());
            if (seeded == null || seeded != key) {
                seedOfficeLoreChest(office, player);
                OFFICE_CHEST_SEEDED.put(player.getUUID(), key);
            }
            if (server.getTickCount() % 300 == 0) {
                office.playSound(null, player.blockPosition(), ModSounds.OFFICE_AMBIENT.get(),
                        SoundSource.AMBIENT, 0.8F, 1.0F);
            }
        }
    }

    /**
     * A guaranteed spot for worker inside The Office?.
     *
     * <p>The generic {@link #findSpawnPosAroundPlayer} goes through the heightmap, and every
     * column of The Office? reports the same floor height; combined with air checks against
     * unloaded neighbours it failed far more often than it should, which is why he almost
     * never showed up even with a high spawn chance in the config. The office is a flat
     * 64-block floor plate, so it is enough to pick a direction, walk out some blocks and
     * put him on the first free pair of blocks with a marble floor under it.
     */
    @Nullable
    private static BlockPos findWorkerSpawnSpot(ServerLevel office, ServerPlayer player) {
        RandomSource rng = office.getRandom();
        for (int attempt = 0; attempt < 48; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 10.0D + rng.nextDouble() * 22.0D;
            int tx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int tz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            int y = OfficeChunkGenerator.FLOOR_Y + 1;
            BlockPos candidate = new BlockPos(tx, y, tz);
            office.getChunkAt(candidate);
            BlockState feet = office.getBlockState(candidate);
            if (!feet.getCollisionShape(office, candidate).isEmpty()) {
                continue;
            }
            BlockPos above = candidate.above();
            if (!office.getBlockState(above).getCollisionShape(office, above).isEmpty()) {
                continue;
            }
            BlockPos floor = candidate.below();
            BlockState ground = office.getBlockState(floor);
            if (ground.isAir() || ground.getCollisionShape(office, floor).isEmpty()) {
                continue;
            }
            return candidate;
        }
        return findSpawnPosAroundPlayer(office, player, 10, 26, false);
    }

    private static void seedOfficeLoreChest(ServerLevel office, ServerPlayer player) {
        RandomSource rng = office.getRandom();
        for (int attempt = 0; attempt < 24; attempt++) {
            int tx = player.getBlockX() + rng.nextInt(48) - 24;
            int tz = player.getBlockZ() + rng.nextInt(48) - 24;
            BlockPos base = new BlockPos(tx, OfficeChunkGenerator.FLOOR_Y + 1, tz);
            office.getChunkAt(base);
            if (!office.getBlockState(base).isAir() || !office.getBlockState(base.above()).isAir()) {
                continue;
            }
            if (!office.getBlockState(base.below()).isSolidRender(office, base.below())) {
                continue;
            }
            ItemStack note = StructureBuildUtil.createLoreBook("computer_boy_note", "a note", "???", 2);
            StructureBuildUtil.placeChestWithItems(office,
                    new net.minecraft.world.level.levelgen.structure.BoundingBox(base.getX(), base.getY(),
                            base.getZ(), base.getX(), base.getY(), base.getZ()),
                    base, Direction.SOUTH, office.getRandom(), null, note);
            office.playSound(null, base, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.6F, 1.4F);
            return;
        }
    }

    private static void seedHouseLoreChest(ServerLevel house, ServerPlayer player) {
        RandomSource rng = house.getRandom();
        for (int attempt = 0; attempt < 24; attempt++) {
            int tx = player.getBlockX() + rng.nextInt(40) - 20;
            int tz = player.getBlockZ() + rng.nextInt(40) - 20;
            BlockPos base = new BlockPos(tx, HouseChunkGenerator.FLOOR_Y + 1, tz);
            house.getChunkAt(base);
            if (!house.getBlockState(base).isAir() || !house.getBlockState(base.above()).isAir()) {
                continue;
            }
            if (!house.getBlockState(base.below()).isSolidRender(house, base.below())) {
                continue;
            }
            ItemStack note = StructureBuildUtil.createLoreBook("house_note", "a note", "???", 2);
            StructureBuildUtil.placeChestWithItems(house,
                    new net.minecraft.world.level.levelgen.structure.BoundingBox(base.getX(), base.getY(),
                            base.getZ(), base.getX(), base.getY(), base.getZ()),
                    base, Direction.SOUTH, house.getRandom(), null, note);
            return;
        }
    }

    /**
     * The House lever puzzle (jungle-temple style): three levers on the dais must be
     * flipped in the right order. Once solved the ceiling lamps light up and the iron
     * gate in the sealed exit room unlocks.
     */
    private static void tickTheHousePuzzle(MinecraftServer server) {
        ServerLevel house = server.getLevel(ModDimensions.THE_HOUSE);
        if (house == null || house.players().isEmpty()) {
            return;
        }
        if (server.getTickCount() % 20 != 0) {
            return;
        }
        BlockPos[] levers = puzzleLeverPositions();
        for (BlockPos lever : levers) {
            house.getChunkAt(lever);
            if (!house.getBlockState(lever.below()).isSolidRender(house, lever.below())) {
                house.setBlock(lever.below(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), 3);
            }
            if (!house.getBlockState(lever).is(Blocks.LEVER)) {
                house.setBlock(lever, Blocks.LEVER.defaultBlockState()
                        .setValue(LeverBlock.FACE, AttachFace.FLOOR)
                        .setValue(LeverBlock.FACING, Direction.NORTH)
                        .setValue(LeverBlock.POWERED, false), 3);
            }
        }

        // The iron gate itself lives in the sealed exit chamber
        BlockPos gate = new BlockPos(HouseChunkGenerator.GATE_X, HouseChunkGenerator.FLOOR_Y + 1,
                HouseChunkGenerator.GATE_Z);
        house.getChunkAt(gate);
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos p = gate.above(dy);
            if (!house.getBlockState(p).is(ModBlocks.HOUSE_GATE.get())) {
                house.setBlock(p, ModBlocks.HOUSE_GATE.get().defaultBlockState(), 3);
            }
        }

        // a world that was solved before the flag became persistent keeps its open gate
        if (UnderWorldSavedData.get(house.getServer()).isHousePuzzleSolved()) {
            BlockPos gateTop = new BlockPos(HouseChunkGenerator.GATE_X,
                    HouseChunkGenerator.FLOOR_Y + 2, HouseChunkGenerator.GATE_Z);
            BlockState gateState = house.getBlockState(gateTop);
            if (!gateState.is(ModBlocks.HOUSE_GATE.get())
                    || !gateState.getValue(com.underworld.mod.block.HouseGateBlock.UNLOCKED)) {
                applyHousePuzzleSolved(house);
            }
            return;
        }
        checkHousePuzzle(house);
    }

    /**
     * Correct sequence (jungle-temple style): outer levers up, middle lever down.
     * Called both by the slow puzzle ticker and right after a lever is flipped.
     */
    public static void checkHousePuzzle(ServerLevel house) {
        if (house == null || house.getServer() == null) {
            return;
        }
        BlockPos[] levers = puzzleLeverPositions();
        int poweredCount = 0;
        boolean middle = false;
        for (int i = 0; i < levers.length; i++) {
            house.getChunkAt(levers[i]);
            BlockState st = house.getBlockState(levers[i]);
            boolean on = st.is(Blocks.LEVER) && st.getValue(LeverBlock.POWERED);
            if (i == 1) {
                middle = on;
            } else if (on) {
                poweredCount++;
            }
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(house.getServer());
        boolean solved = poweredCount == 2 && !middle;
        if (solved) {
            // Sticky on purpose. It used to un-solve itself the moment a lever was touched
            // again, which on a server meant the gate re-locked for everybody the next time
            // somebody walked past the dais. Solved once, open for the world.
            if (!data.isHousePuzzleSolved()) {
                data.setHousePuzzleSolved(true);
                applyHousePuzzleSolved(house);
            }
        }
    }

    private static BlockPos[] puzzleLeverPositions() {
        int bx = HouseChunkGenerator.PUZZLE_SECTOR_X * HouseChunkGenerator.SECTOR_SIZE;
        int bz = HouseChunkGenerator.PUZZLE_SECTOR_Z * HouseChunkGenerator.SECTOR_SIZE;
        return new BlockPos[]{
                new BlockPos(bx + 30, HouseChunkGenerator.FLOOR_Y + 2, bz + 41),
                new BlockPos(bx + 32, HouseChunkGenerator.FLOOR_Y + 2, bz + 41),
                new BlockPos(bx + 34, HouseChunkGenerator.FLOOR_Y + 2, bz + 41)
        };
    }


    /** Lights every lamp in the puzzle and exit rooms and unlocks the iron gate. */
    public static void applyHousePuzzleSolved(ServerLevel house) {
        BlockPos gate = new BlockPos(HouseChunkGenerator.GATE_X, HouseChunkGenerator.FLOOR_Y + 1,
                HouseChunkGenerator.GATE_Z);
        house.getChunkAt(gate);
        BlockState gateState = ModBlocks.HOUSE_GATE.get().defaultBlockState();
        for (int dy = 0; dy <= 2; dy++) {
            house.setBlock(gate.above(dy), gateState.setValue(
                    com.underworld.mod.block.HouseGateBlock.UNLOCKED, true), 3);
        }
        int fromX = HouseChunkGenerator.PUZZLE_SECTOR_X * HouseChunkGenerator.SECTOR_SIZE;
        int toX = HouseChunkGenerator.GATE_X + 8;
        int fromZ = HouseChunkGenerator.EXIT_SECTOR_Z * HouseChunkGenerator.SECTOR_SIZE + 16;
        int toZ = fromZ + 40;
        for (int x = fromX; x <= toX; x++) {
            for (int z = fromZ; z <= toZ; z++) {
                for (int dy = 0; dy <= 8; dy++) {
                    BlockPos p = new BlockPos(x, HouseChunkGenerator.FLOOR_Y + 1 + dy, z);
                    BlockState st = house.getBlockState(p);
                    if (st.is(ModBlocks.HOUSE_LAMP.get()) && !st.getValue(
                            com.underworld.mod.block.HouseLampBlock.LIT)) {
                        house.setBlock(p, st.setValue(com.underworld.mod.block.HouseLampBlock.LIT, true), 3);
                    }
                }
            }
        }
        house.playSound(null, gate, ModSounds.HOUSE_GATE.get(), SoundSource.BLOCKS, 2.0F, 0.7F);
        for (ServerPlayer p : house.players()) {
            p.displayClientMessage(Component.translatable("message.under_world.house_puzzle_solved"), false);
        }
    }

    public static void onWorkerDefeated(ServerLevel level, BlockPos pos) {
        for (ServerPlayer p : level.players()) {
            p.displayClientMessage(Component.translatable("message.under_world.worker_defeated")
                    .withStyle(ChatFormatting.DARK_GRAY), false);
        }
        level.playSound(null, pos, ModSounds.WORKER_ALERT.get(), SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    @Nullable
    private static BlockPos findWaterSpotAround(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + random.nextDouble() * (maxDist - minDist);
            int tx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int tz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos cand = new BlockPos(tx, player.blockPosition().getY() + dy, tz);
                if (level.getFluidState(cand).is(FluidTags.WATER)
                        && level.getFluidState(cand.above()).is(FluidTags.WATER)) {
                    return cand;
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void onBlockBreak(final BlockEvent.BreakEvent event) {
        if (event.getPlayer() != null && ModDimensions.isUnderVoid(event.getPlayer().level())) {
            event.setCanceled(true);
            return;
        }
        // Breaking a block is the loudest thing a player can do in The Office?.
        if (event.getPlayer() != null && !event.getPlayer().isCreative()
                && event.getLevel() instanceof ServerLevel serverLevel) {
            NoiseEvents.report(serverLevel, Vec3.atCenterOf(event.getPos()), NoiseEvents.BREAK_BLOCK);
        }
    }

    @SubscribeEvent
    public static void onLeverFlip(final PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!ModDimensions.isTheHouse(level) || level.isClientSide) {
            return;
        }
        BlockPos pos = event.getPos();
        if (level.getBlockState(pos).is(Blocks.LEVER)) {
            level.playSound(null, pos, ModSounds.HOUSE_LEVER.get(), SoundSource.BLOCKS, 1.2F, 0.9F);
            // Levers only toggle on the next tick, so check the pattern a moment later
            schedule(2, () -> {
                if (level.getServer() != null) {
                    checkHousePuzzle(level.getServer().getLevel(ModDimensions.THE_HOUSE));
                }
            });
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(final BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player player && !player.isCreative()
                && event.getLevel() instanceof ServerLevel serverLevel) {
            NoiseEvents.report(serverLevel, Vec3.atCenterOf(event.getPos()), NoiseEvents.PLACE_BLOCK);
        }
        if (event.getLevel() instanceof Level level && ModDimensions.isOldCity(level)) {
            if (event.getPlacedBlock().is(Blocks.FIRE)
                    || event.getPlacedBlock().is(Blocks.SOUL_FIRE)
                    || event.getPlacedBlock().is(Blocks.LAVA)
                    || event.getPlacedBlock().is(Blocks.CAMPFIRE)
                    || event.getPlacedBlock().is(Blocks.SOUL_CAMPFIRE)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(final PlayerInteractEvent.RightClickBlock event) {
        if (ModDimensions.isOldCity(event.getLevel()) && OldCityFireGuard.isIgnitingItem(event.getItemStack())) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer sp) {
                OldCityFireGuard.confiscateIgnitingItems(sp);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(final EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Level level = event.getLevel();
        // Every pet that ever loads is registered, so he can be found again later even if the
        // record was lost (old save, edited world, a pet tamed before tracking existed).
        if (event.getEntity() instanceof WorkerEntity worker
                && worker.getOwnerUUID() != null && level instanceof ServerLevel petLevel) {
            UnderWorldSavedData.get(petLevel.getServer()).rememberWorkerPet(
                    worker.getOwnerUUID(), worker.getUUID(),
                    petLevel.dimension().location(), worker.blockPosition());
        }
        if (ModDimensions.isInfiniteCaves(level)) {
            if (event.getEntity() instanceof Mob mob
                    && !(mob instanceof CaveGiantSpiderEntity)
                    && !(mob instanceof HandsEntity)) {
                event.setCanceled(true);
            }
            return;
        }
        // The mountains are a pure Under World space: nothing vanilla belongs in them, and a
        // stray cow or zombie would break the emptiness the reference is all about.
        if (ModDimensions.isEndlessMountains(level)) {
            if (event.getEntity() instanceof Mob mob && !isUnderWorldEntity(mob)) {
                event.setCanceled(true);
            }
            return;
        }
        if (ModDimensions.isVoidcraft(level) || ModDimensions.isThePlayground(level)
                || ModDimensions.isTheHouse(level) || ModDimensions.isTheOffice(level)) {
            if (event.getEntity() instanceof Mob mob && !isUnderWorldEntity(mob)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(final LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (ModDimensions.isError(player.level()) || ModDimensions.isHall(player.level())) {
                // The Error and The Hall are safe non-lethal dimensions
                event.setCanceled(true);
                return;
            }
            if (ModDimensions.isTime(player.level()) && event.getSource().is(DamageTypeTags.IS_FALL)) {
                // Prevent fatal fall-damage loops on endless clock discs in The Time
                event.setCanceled(true);
                return;
            }
            if (ModDimensions.isThePlayground(player.level()) && event.getSource().is(DamageTypeTags.IS_FALL)) {
                // Landing in the drop-pit onto the Playground exit portal never kills the player
                BlockPos feet = player.blockPosition();
                for (int dy = -2; dy <= 1; dy++) {
                    if (player.level().getBlockState(feet.offset(0, dy, 0)).is(ModBlocks.PLAYGROUND_EXIT_PORTAL.get())) {
                        event.setCanceled(true);
                        player.fallDistance = 0.0F;
                        return;
                    }
                }
            }
            // Falling into the void in any bedrockless Under World dimension (other than Voidcraft itself) sends to Voidcraft
            if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)
                    && isBedrocklessVoidcraftRedirectDim(player.level())
                    && !player.isSpectator() && !player.isOnPortalCooldown()) {
                event.setCanceled(true);
                player.setPortalCooldown(100);
                player.fallDistance = 0.0F;
                ModDimensions.sendToVoidcraft(player);
                return;
            }
            // Drowning in The Wind Ocean -> confiscate items & warp to The Hall for 1 minute
            if (ModDimensions.isWindOcean(player.level()) && !player.isCreative() && !player.isSpectator()) {
                boolean isDrown = event.getSource().is(DamageTypes.DROWN)
                        || (player.isInWater() && player.getAirSupply() <= -10);
                if (isDrown && (player.getHealth() - event.getAmount() <= 2.5F)) {
                    event.setCanceled(true);
                    ModDimensions.sendToHall(player, true);
                    return;
                }
            }
            // Dying to Under World entities inside Under World dimensions -> BETA_AI_TEST_01_VOID_UNDERINTERNET_404
            if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                    && !ModDimensions.isBetaAi(player.level())
                    && !player.isCreative() && !player.isSpectator()
                    && (player.getHealth() - event.getAmount() <= 0.0F)) {
                if (isCoralReefDemonFishKill(player, event.getSource())) {
                    event.setCanceled(true);
                    ModDimensions.returnFromCoralReefToWindOcean(player);
                    return;
                }
                if (shouldWarpToBetaAiOnDeath(player, event.getSource())) {
                    event.setCanceled(true);
                    discardAttackersOnBetaAiWarp(player.serverLevel(), player, event.getSource());
                    ModDimensions.sendToBetaAi(player);
                    return;
                }
            }
        }
    }

    private static boolean isBedrocklessVoidcraftRedirectDim(Level level) {
        return ModDimensions.isAnyUnderWorldDimension(level)
                && !ModDimensions.isVoidcraft(level)
                && !ModDimensions.isTime(level)
                && !ModDimensions.isError(level)
                && !ModDimensions.isHall(level)
                && !ModDimensions.isTheVoid(level)
                && !ModDimensions.isSkyCity(level)
                && !ModDimensions.isPipesDreams(level)
                && !ModDimensions.isBetaAi(level)
                && !ModDimensions.isTheHouse(level)
                && !ModDimensions.isTheOffice(level);
    }

    private static boolean isCoralReefDemonFishKill(ServerPlayer player, DamageSource source) {
        if (!ModDimensions.isCoralReef(player.level()) || player.isCreative() || player.isSpectator()) {
            return false;
        }
        Entity src = source.getEntity();
        Entity dir = source.getDirectEntity();
        return src instanceof DemonFishEntity
                || dir instanceof DemonFishEntity
                || player.getLastHurtByMob() instanceof DemonFishEntity;
    }

    private static boolean shouldWarpToBetaAiOnDeath(ServerPlayer player, DamageSource source) {
        if (!ModDimensions.isAnyUnderWorldDimension(player.level())) {
            return false;
        }
        if (source.is(ModDamageTypes.JOY)) {
            return false;
        }
        Entity src = source.getEntity();
        Entity dir = source.getDirectEntity();

        if (isCoralReefDemonFishKill(player, source)) {
            return false;
        }
        boolean handsKick = src instanceof HandsEntity
                && (UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().hands.handsKickOnKill.get());
        boolean truthKick = src instanceof TheTruthEntity
                && (UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().theTruth.theTruthKickOnKill.get());
        if (handsKick || truthKick
                || src instanceof TheCubeEntity || dir instanceof TheCubeEntity
                || src instanceof TheJoyEntity || dir instanceof TheJoyEntity
                || src instanceof VoidPlayerEntity || dir instanceof VoidPlayerEntity
                || src instanceof TheBuilderPro2Entity || dir instanceof TheBuilderPro2Entity
                || src instanceof WorkerEntity || dir instanceof WorkerEntity) {
            return false;
        }

        return isUnderWorldEntity(src) || isUnderWorldEntity(dir);
    }

    private static void discardAttackersOnBetaAiWarp(ServerLevel originLevel, ServerPlayer victim, DamageSource source) {
        Entity src = source.getEntity();
        Entity dir = source.getDirectEntity();

        List<Entity> toRemove = new ArrayList<>();
        if (isUnderWorldEntity(src) && !isPet(src)) {
            toRemove.add(src);
        }
        if (isUnderWorldEntity(dir) && !isPet(dir) && !toRemove.contains(dir)) {
            toRemove.add(dir);
        }

        AABB radiusBox = AABB.ofSize(victim.position(), 64.0D, 48.0D, 64.0D);
        for (Entity nearby : originLevel.getEntities(victim, radiusBox, UnderWorldEventDirector::isUnderWorldEntity)) {
            if (nearby instanceof FriendEntity || nearby instanceof TheInfectedEntity || nearby instanceof OlderModelEntity || nearby instanceof HumansEntity) {
                continue;
            }
            // a tamed worker is a pet: it does not follow the player through the warp
            if (nearby instanceof WorkerEntity worker && worker.getOwnerUUID() != null) {
                // somebody's pet, not a monster
                continue;
            }
            if (nearby instanceof SmileEntity
                    || (nearby instanceof Mob mob && victim.equals(mob.getTarget()))
                    || nearby.distanceToSqr(victim) <= 32.0D * 32.0D) {
                if (!toRemove.contains(nearby)) {
                    toRemove.add(nearby);
                }
            }
        }

        for (Entity entity : toRemove) {
            if (entity != null && entity.isAlive()) {
                originLevel.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        entity.getX(),
                        entity.getY() + Math.min(2.0D, entity.getBbHeight() * 0.5D),
                        entity.getZ(),
                        14, 0.6D, 0.8D, 0.6D, 0.04D
                );
                if (entity instanceof TheTruthEntity) {
                    // only the player being chased had a timer on screen
                    NetworkHandler.syncTruthHudToPlayer(victim, false, 0, 600);
                }
                entity.discard();
            }
        }

        if (ModDimensions.isMaze(originLevel)) {
            MAZE_SMILE_COOLDOWN_UNTIL_TICK.put(victim.getUUID(), originLevel.getGameTime() + 400L);
        }
    }

    private static void discardMazeSmilesOnDeath(ServerLevel level, ServerPlayer victim,
                                                 @Nullable Entity src, @Nullable Entity dir, @Nullable LivingEntity lastHurt) {
        List<Entity> smiles = new ArrayList<>();
        if (src instanceof SmileEntity) smiles.add(src);
        if (dir instanceof SmileEntity && !smiles.contains(dir)) smiles.add(dir);
        if (lastHurt instanceof SmileEntity && !smiles.contains(lastHurt)) smiles.add(lastHurt);

        AABB box = AABB.ofSize(victim.position(), 64.0D, 48.0D, 64.0D);
        for (SmileEntity nearby : level.getEntitiesOfClass(SmileEntity.class, box)) {
            if (!smiles.contains(nearby)) {
                smiles.add(nearby);
            }
        }

        for (Entity entity : smiles) {
            if (entity != null && entity.isAlive()) {
                level.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        entity.getX(),
                        entity.getY() + Math.min(2.0D, entity.getBbHeight() * 0.5D),
                        entity.getZ(),
                        14, 0.6D, 0.8D, 0.6D, 0.04D
                );
                entity.discard();
            }
        }
        if (ModDimensions.isMaze(level)) {
            MAZE_SMILE_COOLDOWN_UNTIL_TICK.put(victim.getUUID(), level.getGameTime() + 400L);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(final PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        if (data.isFriendInTabList()) {
            NetworkHandler.syncFriendTabToPlayer(player, true, UnderWorldConfigHolder.getFriendDisplayName());
        }
        if (ModDimensions.isFunWorld(player.level())) {
            FunWorldTimeManager.syncToPlayer(player);
        } else if (ModDimensions.isCoralReef(player.level())) {
            CoralReefTimeManager.syncToPlayer(player);
        }
        if (ModDimensions.isOldCity(player.level())) {
            OldCityFireGuard.confiscateIgnitingItems(player);
        } else {
            OldCityFireGuard.restoreIgnitingItems(player);
        }
        if (!ModDimensions.isHall(player.level())) {
            data.clearHallReturnTimer(player.getUUID());
            ModDimensions.restoreHallItems(player, data);
        }
        syncTruthHudForPlayerDimension(player);

        // A pet left in another dimension stays loaded while its chunk is; pull him over.
        schedule(20, () -> {
            if (server.getPlayerList().getPlayer(player.getUUID()) != null) {
                ensurePetsFollow(server);
            }
        });

        if (player.isAlive() && data.hasPendingNetherWarp(player.getUUID())) {
            UUID id = player.getUUID();
            schedule(4, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null && p.isAlive()) {
                    ModDimensions.sendToNetherAfterVoidPlayer(p);
                }
            });
        } else if (player.isAlive() && data.hasPendingTruthPillar(player.getUUID())) {
            UUID id = player.getUUID();
            schedule(2, () -> trySpawnTruthPillarForPlayer(server, id));
        }
    }

    /**
     * Drops everything we keyed to this player when they leave.
     *
     * <p>On a dedicated server the JVM outlives every session, so any per-player map that is
     * only ever written grows for the lifetime of the server. Client-side this is invisible;
     * with a dozen players joining and leaving it is a slow leak, and a rejoin would also
     * inherit stale timers (spawn protection, entry ticks, chest seeding).
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        UUID id = player.getUUID();
        SPAWN_PROTECTION_TICKS.remove(id);
        BED_WARP_ROLLS.remove(id);
        BEDROCK_MINE_SESSIONS.remove(id);
        UNDER_VOID_CROSS_TICKS.remove(id);
        UNDER_VOID_MOB_TTL.remove(id);
        PIPE_MASTER_COUNTDOWNS.remove(id);
        PIPE_MASTER_COOLDOWN_UNTIL.remove(id);
        MAZE_SMILE_COOLDOWN_UNTIL_TICK.remove(id);
        OFFICE_ENTRY_TICK.remove(id);
        OFFICE_CHEST_SEEDED.remove(id);
        HOUSE_CHEST_SEEDED.remove(id);
        FUN_RESOW_CURSOR.remove(id);
        PET_MOVE_LOCK.remove(id);
        PET_LOST_COUNTER.remove(id);
        PET_REBUILT_AT.remove(id);
        DesktopScareDirector.forget(id);
        HelloChatSpam.forget(id);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(final PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getTo().equals(ModDimensions.THE_FUN_WORLD)) {
            FunWorldTimeManager.syncToPlayer(player);
        } else if (event.getTo().equals(ModDimensions.THE_CORAL_REEF)) {
            CoralReefTimeManager.syncToPlayer(player);
        }
        if (event.getTo().equals(ModDimensions.OLD_CITY)) {
            OldCityFireGuard.confiscateIgnitingItems(player);
        } else if (event.getFrom().equals(ModDimensions.OLD_CITY)) {
            OldCityFireGuard.restoreIgnitingItems(player);
        }
        if (event.getFrom().equals(ModDimensions.THE_HALL)) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                UnderWorldSavedData data = UnderWorldSavedData.get(server);
                data.clearHallReturnTimer(player.getUUID());
                ModDimensions.restoreHallItems(player, data);
            }
        }
        if (event.getFrom().equals(ModDimensions.THE_PIPES_DREAMS)) {
            PIPE_MASTER_COUNTDOWNS.remove(player.getUUID());
        }
        if (event.getTo().equals(ModDimensions.MAZE)) {
            grantSpawnProtection(player, 160);
        }
        if (event.getTo().equals(ModDimensions.THE_OTHER_BRICK_WORLD)) {
            grantSpawnProtection(player, 120);
        }
        if (event.getTo().equals(ModDimensions.THE_VOID)) {
            ModDimensions.ensureTheVoidSpawnStructures(player.serverLevel());
        }
        if (event.getTo().equals(ModDimensions.THE_OFFICE)) {
            OFFICE_ENTRY_TICK.put(player.getUUID(), player.serverLevel().getGameTime());
        }
        if (event.getFrom().equals(ModDimensions.MAZE)) {
            MinecraftServer server = player.getServer();
            ServerLevel maze = server != null ? server.getLevel(ModDimensions.MAZE) : null;
            if (maze != null) {
                for (SmileEntity smile : maze.getEntitiesOfClass(SmileEntity.class, AABB.ofSize(player.position(), 96.0D, 32.0D, 96.0D))) {
                    if (player.equals(smile.getTarget())) {
                        smile.setTarget(null);
                    }
                }
            }
        }
        UNDER_VOID_CROSS_TICKS.remove(player.getUUID());
        syncTruthHudForPlayerDimension(player);
        teleportTamedWorkers(player, event.getFrom(), event.getTo());
    }

    /** Big enough to contain an entire dimension's worth of loaded entities. */
    private static final AABB EVERYTHING =
            new AABB(-3.0E7D, -1024.0D, -3.0E7D, 3.0E7D, 1024.0D, 3.0E7D);

    /**
     * A tamed worker follows his owner into any dimension, without a portal of his own.
     *
     * <p>What was actually broken: he was only ever looked for among the entities that were
     * <em>loaded</em>. The moment his owner walked through a portal, the owner's chunk changed,
     * his chunk unloaded, and there was nothing left to find - so every version of "search
     * around the player and move him" silently did nothing. Which is why it kept looking fixed
     * and kept not working.
     *
     * <p>Now he is tracked by identity: every tamed worker is written into the world save with
     * his UUID and the block he is standing on. On a dimension change the record is read, his
     * chunk is loaded if needed, the entity comes back from disk, and he is moved to his owner.
     */
    public static void teleportTamedWorkers(ServerPlayer player, ResourceKey<Level> from, ResourceKey<Level> to) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        UUID id = player.getUUID();
        // The dimension event fires before the player has actually been moved.
        schedule(2, () -> collectPet(server, id));
        schedule(12, () -> collectPet(server, id));
    }

    /** Debug breadcrumb: proves in the log that the crossing actually happened. */
    public static void logPetTravel(ServerPlayer owner, ServerLevel destination) {
        UnderWorldMod.LOGGER.info("worker followed {} into {}",
                owner.getName().getString(), destination.dimension().location());
    }


    /** Is this entity the pet we are looking for? */
    private static boolean isPetOf(@Nullable Entity entity, UUID petId) {
        return entity instanceof WorkerEntity w && petId.equals(w.getUUID()) && w.getOwnerUUID() != null;
    }

    /** The pet, if the chunk we loaded actually contained him. */
    @Nullable
    private static WorkerEntity loadPetAt(ServerLevel home, BlockPos pos, UUID petId) {
        Entity direct = home.getEntity(petId);
        if (direct instanceof WorkerEntity pet) {
            return pet;
        }
        // the entity may live in a neighbouring chunk of the same region
        return findPetNear(home, pos, petId);
    }

    /** Search the loaded area around the last known position for this exact pet. */
    @Nullable
    private static WorkerEntity findPetNear(ServerLevel home, BlockPos pos, UUID petId) {
        ChunkPos center = new ChunkPos(pos);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                home.getChunk(center.x + dx, center.z + dz);
            }
        }
        AABB box = AABB.ofSize(Vec3.atCenterOf(pos), 160.0D, 512.0D, 160.0D);
        for (WorkerEntity candidate : home.getEntitiesOfClass(WorkerEntity.class, box,
                w -> petId.equals(w.getUUID()))) {
            return candidate;
        }
        return null;
    }

    /**
     * Last resort for a pet whose entity data is already gone (chunk unloaded, world edited,
     * entity culled while he was away). He is rebuilt from his owner and placed next to them -
     * losing him permanently is far worse than losing the exact spot he was standing on.
     */
    @Nullable
    private static WorkerEntity spawnPetFromDisk(MinecraftServer server, ServerLevel home, BlockPos pos,
                                                UUID ownerId, UUID petId, ServerPlayer owner) {
        WorkerEntity fresh = ModEntities.WORKER.get().create(home);
        if (fresh == null) {
            return null;
        }
        fresh.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, owner.getYRot(), 0.0F);
        fresh.setOwnerUUID(ownerId);
        fresh.setTame(true);
        fresh.setHealth(fresh.getMaxHealth());
        fresh.setPersistenceRequired();
        home.addFreshEntity(fresh);
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        // he has a new identity now, otherwise the stale record would keep rebuilding him
        data.forgetWorkerPet(ownerId, petId);
        data.rememberWorkerPet(ownerId, fresh.getUUID(), home.dimension().location(),
                fresh.blockPosition());
        UnderWorldMod.LOGGER.info("worker {} was unloaded; rebuilt for {}", petId, owner.getName().getString());
        return fresh;
    }

    /** One attempt at bringing every pet of this player into the player's dimension. */
    private static void collectPet(MinecraftServer server, UUID ownerId) {
        ServerPlayer player = server.getPlayerList().getPlayer(ownerId);
        if (player == null || player.isRemoved() || !player.isAlive()) {
            return;
        }
        ServerLevel destination = player.serverLevel();
        // If he is already standing next to his owner, there is nothing to fetch and - more
        // importantly - nothing to rebuild, or every check would leave another copy behind.
        boolean alreadyHere = !destination.getEntitiesOfClass(WorkerEntity.class,
                AABB.ofSize(player.position(), 128.0D, 512.0D, 128.0D),
                w -> ownerId.equals(w.getOwnerUUID()) && !w.isRemoved()).isEmpty();

        // 1. Pets already loaded in another dimension: move them over directly.
        for (ServerLevel level : server.getAllLevels()) {
            if (level == destination) {
                continue;
            }
            List<WorkerEntity> loaded = level.getEntitiesOfClass(WorkerEntity.class,
                    EVERYTHING, w -> ownerId.equals(w.getOwnerUUID()) && !w.isSitting() && !w.isRemoved());
            for (WorkerEntity pet : loaded) {
                if (!movePetToOwner(pet, player, destination)) {
                    UnderWorldMod.LOGGER.warn("worker {} stuck in {}",
                            pet.getUUID(), level.dimension().location());
                }
            }
        }

        // 2. Pets that were left behind and are no longer loaded: bring them back from disk.
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        List<String> stale = new ArrayList<>();
        for (String entry : data.getWorkerPets(ownerId)) {
            String[] parts = entry.split("\\|");
            if (parts.length < 5) {
                continue;
            }
            UUID petId;
            BlockPos pos;
            ResourceLocation dim;
            try {
                petId = UUID.fromString(parts[0]);
                dim = ResourceLocation.tryParse(parts[1]);
                if (dim == null) {
                    throw new IllegalArgumentException("bad dimension id");
                }
                pos = new BlockPos(Integer.parseInt(parts[2]), Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]));
            } catch (RuntimeException malformed) {
                // unreadable record (edited save, removed dimension): drop it rather than retry
                stale.add(entry);
                continue;
            }
            ServerLevel home = server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            if (home == null) {
                continue;
            }
            if (home == destination) {
                // already in the right dimension: nothing to do, just keep him loaded
                home.getChunk(pos);
                continue;
            }
            WorkerEntity pet = loadPetAt(home, pos, petId);
            if (pet == null) {
                // The chunk is loaded but he is not in it. That is not a reason to build a new
                // worker - that is exactly how the world ended up with two of him. The record
                // stays, and the lost-pet path below decides what to do once it is certain.
                continue;
            }
            PET_RESCUE_ATTEMPTS.remove(petId);
            if (!pet.isSitting() && !movePetToOwner(pet, player, destination)) {
                // the dimension refused the crossing; the rebuilt copy is our only option
                UnderWorldMod.LOGGER.warn("worker {} could not enter {}; rebuilding him there",
                        pet.getUUID(), destination.dimension().location());
            }
        }
        if (alreadyHere) {
            PET_RESCUE_ATTEMPTS.clear();
            PET_LOST_COUNTER.remove(ownerId);
            return;
        }
        if (data.getWorkerPets(ownerId).isEmpty()) {
            return;
        }
        // A record exists, he is nowhere to be found, and he is not with his owner. Give the
        // world plenty of time to hand him back (chunk loading is slow) before ever rebuilding
        // him, and never more than once: a rebuilt pet is what produced duplicates in the
        // Overworld and even in the Nether.
        Long rebuiltAt = PET_REBUILT_AT.get(ownerId);
        if (rebuiltAt != null) {
            // Never build a second copy. But the marker must not be permanent either: once
            // enough time has passed, the missing pet is gone for good and a later loss is a
            // new loss that deserves the same one rebuild. Otherwise a single early rebuild
            // silently disabled the safety net for the rest of the world's life - and the old
            // behaviour of rebuilding over and over is what produced the duplicates.
            long age = (long) server.getTickCount() - rebuiltAt;
            if (age < PET_REBUILD_COOLDOWN && age >= 0) {
                return;
            }
            PET_REBUILT_AT.remove(ownerId);
        }
        int lost = PET_LOST_COUNTER.merge(ownerId, 1, Integer::sum);
        if (lost < 30) {
            return;
        }
        PET_LOST_COUNTER.remove(ownerId);
        PET_REBUILT_AT.put(ownerId, (long) server.getTickCount());
        data.forgetWorkerPets(ownerId);
        PET_RESCUE_ATTEMPTS.clear();
        WorkerEntity returned = ModEntities.WORKER.get().create(destination);
        if (returned == null) {
            return;
        }
        double x = player.getX() + 1.2D;
        double z = player.getZ() + 1.2D;
        returned.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
        returned.setOwnerUUID(ownerId);
        returned.setTame(true);
        returned.setHealth(returned.getMaxHealth());
        returned.setPersistenceRequired();
        destination.addFreshEntity(returned);
        data.rememberWorkerPet(ownerId, returned.getUUID(),
                destination.dimension().location(), returned.blockPosition());
        destination.sendParticles(ParticleTypes.PORTAL, x, player.getY() + 1.0D, z,
                20, 0.4D, 0.8D, 0.4D, 0.15D);
        destination.playSound(null, returned.blockPosition(), ModSounds.WORKER_BEEP.get(),
                SoundSource.NEUTRAL, 1.0F, 1.5F);
        player.displayClientMessage(net.minecraft.network.chat.Component
                .translatable("message.under_world.worker_found_you")
                .withStyle(net.minecraft.ChatFormatting.DARK_GRAY), false);
        UnderWorldMod.LOGGER.info("worker returned to {}", player.getName().getString());
        for (String entry : stale) {
            String[] parts = entry.split("\\|");
            if (parts.length >= 1) {
                try {
                    data.forgetWorkerPet(ownerId, UUID.fromString(parts[0]));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    /**
     * Actually crosses the dimension boundary and puts him next to his owner.
     *
     * @return false when the destination refused the entity (its own teleporter said no), so
     *         the caller can fall back to rebuilding him there instead of silently dropping it
     */
    private static boolean movePetToOwner(WorkerEntity pet, ServerPlayer player, ServerLevel destination) {
        // somebody else just crossed him; a second changeDimension would leave a copy behind
        if (!canMovePet(pet)) {
            return true;
        }
        if (pet.level() == destination) {
            if (pet.distanceToSqr(player) > 16.0D * 16.0D) {
                pet.teleportTo(player.getX() + 1.2D, player.getY(), player.getZ() + 1.2D);
            }
            return true;
        }
        Entity crossed = pet.changeDimension(destination);
        if (!(crossed instanceof WorkerEntity moved)) {
            return false;
        }
        moved.setPersistenceRequired();
        moved.setTarget(null);
        double x = player.getX() + 1.2D;
        double y = player.getY();
        double z = player.getZ() + 1.2D;
        moved.moveTo(x, y, z, player.getYRot(), 0.0F);
        moved.teleportTo(x, y, z);
        lockPetAfterMove(moved);
        destination.sendParticles(ParticleTypes.PORTAL, x, y + 1.0D, z, 18, 0.4D, 0.7D, 0.4D, 0.15D);
        destination.playSound(null, moved.blockPosition(), ModSounds.WORKER_BEEP.get(),
                SoundSource.NEUTRAL, 0.8F, 1.5F);
        UnderWorldSavedData.get(destination.getServer()).rememberWorkerPet(
                player.getUUID(), moved.getUUID(), destination.dimension().location(), moved.blockPosition());
        logPetTravel(player, destination);
        return true;
    }

    /**
     * Safety net, called a couple of times a second: catches every way a player can end up in
     * another dimension, including the ones that fire no event at all.
     */
    public static void ensurePetsFollow(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isRemoved() || !player.isAlive() || player.isSpectator()) {
                continue;
            }
            UUID owner = player.getUUID();
            boolean anywhere = false;
            for (ServerLevel level : server.getAllLevels()) {
                if (level == player.serverLevel()) {
                    continue;
                }
                if (!level.getEntities(ModEntities.WORKER.get(),
                        w -> owner.equals(w.getOwnerUUID()) && !w.isSitting() && !w.isRemoved()).isEmpty()) {
                    anywhere = true;
                    break;
                }
            }
            boolean recorded = !UnderWorldSavedData.get(server).getWorkerPets(owner).isEmpty();
            if (anywhere || recorded) {
                collectPet(server, owner);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        grantSpawnProtection(player, 300);
        // Dying moves you back to a respawn point, which can be in another dimension entirely.
        schedule(20, () -> {
            MinecraftServer server = player.getServer();
            if (server != null && !player.isRemoved()) {
                ensurePetsFollow(server);
            }
        });
        if (UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().general.antiSpawnKillEnabled.get()) {
            discardNearbyHostileUnderWorld(player.serverLevel(), player, 24.0D);
        }
        if (ModDimensions.isFunWorld(player.level())) {
            FunWorldTimeManager.syncToPlayer(player);
        } else if (ModDimensions.isCoralReef(player.level())) {
            CoralReefTimeManager.syncToPlayer(player);
        }
        if (ModDimensions.isOldCity(player.level())) {
            OldCityFireGuard.confiscateIgnitingItems(player);
        } else {
            OldCityFireGuard.restoreIgnitingItems(player);
        }
        syncTruthHudForPlayerDimension(player);

        MinecraftServer server = player.getServer();
        if (server != null && UnderWorldSavedData.get(server).hasPendingTruthPillar(player.getUUID())) {
            UUID id = player.getUUID();
            schedule(2, () -> trySpawnTruthPillarForPlayer(server, id));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(final LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.isCanceled()) {
            return;
        }
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (ModDimensions.isWindOcean(player.level()) && !player.isCreative() && !player.isSpectator()
                    && (event.getSource().is(DamageTypes.DROWN) || player.isInWater())) {
                event.setCanceled(true);
                ModDimensions.sendToHall(player, true);
                return;
            }
            if (isCoralReefDemonFishKill(player, event.getSource())) {
                event.setCanceled(true);
                ModDimensions.returnFromCoralReefToWindOcean(player);
                return;
            }
            if (!ModDimensions.isBetaAi(player.level()) && !player.isCreative() && !player.isSpectator()
                    && shouldWarpToBetaAiOnDeath(player, event.getSource())) {
                event.setCanceled(true);
                discardAttackersOnBetaAiWarp(player.serverLevel(), player, event.getSource());
                ModDimensions.sendToBetaAi(player);
                return;
            }
        }

        ServerLevel level = player.serverLevel();
        Entity sourceEntity = event.getSource().getEntity();
        Entity directEntity = event.getSource().getDirectEntity();
        LivingEntity lastHurtMob = player.getLastHurtByMob();

        // Always remove Smile after it kills a player in The Maze, regardless of antiSpawnKill config
        boolean antiSpawnKill = UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().general.antiSpawnKillEnabled.get();
        if (!antiSpawnKill) {
            if (sourceEntity instanceof SmileEntity || directEntity instanceof SmileEntity || lastHurtMob instanceof SmileEntity
                    || ModDimensions.isMaze(level)) {
                discardMazeSmilesOnDeath(level, player, sourceEntity, directEntity, lastHurtMob);
            }
            return;
        }

        boolean killedByUnderWorld = isUnderWorldEntity(sourceEntity)
                || isUnderWorldEntity(directEntity)
                || isUnderWorldEntity(lastHurtMob);

        List<Entity> toRemove = new ArrayList<>();
        // A tamed worker is a pet: neither the killer nor a bystander may ever be swept up.
        // This has to be checked *here* as well - the killer and the last attacker used to be
        // added to the removal list unconditionally, so a worker who killed his owner (or a
        // hostile worker standing next to him) took the owner's own pet with it.
        if (isUnderWorldEntity(sourceEntity) && !isPet(sourceEntity)) toRemove.add(sourceEntity);
        if (isUnderWorldEntity(directEntity) && !isPet(directEntity) && !toRemove.contains(directEntity)) {
            toRemove.add(directEntity);
        }
        if (isUnderWorldEntity(lastHurtMob) && !isPet(lastHurtMob) && !toRemove.contains(lastHurtMob)) {
            toRemove.add(lastHurtMob);
        }

        AABB radiusBox = AABB.ofSize(player.position(), 64.0D, 48.0D, 64.0D);
        for (Entity nearby : level.getEntities(player, radiusBox, UnderWorldEventDirector::isUnderWorldEntity)) {
            if (shouldVanishOnPlayerDeath(nearby, player, killedByUnderWorld) && !toRemove.contains(nearby)) {
                toRemove.add(nearby);
            }
        }

        if (toRemove.isEmpty() && !killedByUnderWorld) {
            return;
        }

        for (Entity entity : toRemove) {
            if (entity.isAlive()) {
                level.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        entity.getX(),
                        entity.getY() + Math.min(2.0D, entity.getBbHeight() * 0.5D),
                        entity.getZ(),
                        14, 0.6D, 0.8D, 0.6D, 0.04D
                );
                if (entity instanceof TheTruthEntity) {
                    NetworkHandler.syncTruthHudToPlayer(player, false, 0, 600);
                }
                if (entity instanceof SmileEntity && ModDimensions.isMaze(level)) {
                    MAZE_SMILE_COOLDOWN_UNTIL_TICK.put(player.getUUID(), level.getGameTime() + 400L);
                }
                entity.discard();
            }
        }

        grantSpawnProtection(player, 300);
        MinecraftServer server = player.getServer();
        if (server != null) {
            UnderWorldSavedData data = UnderWorldSavedData.get(server);
            data.setEventCooldownTicks(Math.max(data.getEventCooldownTicks(), 400));
        }
    }

    @SubscribeEvent
    public static void onServerTick(final TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        processScheduledActions();
        processPendingKicks(server);
        tickSpawnProtection(server);

        if (server.getPlayerList().getPlayerCount() == 0) {
            return;
        }

        // Advance accelerated Fun World & Coral Reef day/night clocks independently of the Overworld
        FunWorldTimeManager.tickServer(server);
        CoralReefTimeManager.tickServer(server);

        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return;
        }

        UnderWorldSavedData data = UnderWorldSavedData.get(server);

        // Void Shrine -> The Fun World ritual trigger (always active when funWorldEnabled)
        if (server.getTickCount() % 10 == 0
                && (UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().dimensions.funWorldEnabled.get())) {
            checkVoidShrineWarps(overworld);
        }

        // Sleep in Overworld bed -> 20% chance warp to The Error
        if (UnderWorldConfigHolder.get() == null || UnderWorldConfigHolder.get().dimensions.errorDimensionEnabled.get()) {
            tickBedErrorWarps(overworld);
        }

        // Safe timer & return for players inside The Error, plus void loop & Clock hunter inside The Time
        tickErrorDimension(server);
        tickTimeDimension(server);

        // v2.4.0 Dimension directors (The Plains night pylons, Wind Ocean stalking turbines, The Xp falling icons, Browser URL & trap)
        tickXpDimension(server);
        if (server.getTickCount() % 20 == 0) {
            tickBrowserDimension(server);
        }
        // v2.5.0 Dimension directors & Overworld under-bedrock void portal
        tickOverworldUnderBedrockVoid(overworld);
        tickSkyCityDimension(server);
        tickOldCityDimension(server);
        tickUnderVoidDimension(server);
        tickFreedomDimension(server);
        // v2.6.0 Dimension directors
        tickPipesDreamsDimension(server);
        tickHallDimension(server);
        tickBetaAiDimension(server);
        // v2.7.0 Dimension directors
        tickTheVoidDimension(server);
        tickBrickWorldDimension(server);
        // v2.9.0 Bedrockless void-fall redirect to Voidcraft & new dimension directors
        tickBedrocklessVoidFall(server);
        // v2.10.0 The House escape shaft from the Voidcraft abyss
        tickVoidcraftHouseShaft(server);
        tickTheHousePuzzle(server);
        if (server.getTickCount() % 80 == 0) {
            tickFunWorld(server);
            tickMaze(server);
            tickPlainsDimension(server);
            tickWindOceanDimension(server);
            tickCoralReefDimension(server);
            tickInfiniteCavesDimension(server);
            tickEndlessMountainsDimension(server);
            tickVoidcraftDimension(server);
            tickPlaygroundDimension(server);
            tickTheHouseDimension(server);
        }
        // worker gets his own, much faster check: he is meant to turn up, not to be a lottery
        if (server.getTickCount() % 20 == 0) {
            tickTheOfficeDimension(server);
        }
        // Fun World meadow re-seeding: a few chunks per second, forever, so old worlds heal
        if (server.getTickCount() % 20 == 0) {
            tickFunWorldPlants(server);
        }
        // v2.14.0: things in the sky, doors that open themselves, chests that burst
        if (server.getTickCount() % 20 == 0) {
            SkyPresenceEvents.tick(server);
            HouseEventDirector.tick(server);
        }
        // rare structures appear as players explore; they are written into the live world so
        // worlds that already exist get them too
        if (server.getTickCount() % 40 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                com.underworld.mod.world.RareStructures.tick(level);
            }
        }
        tickTeleporterFalls(server);
        tickSkyHouseFalls(server);
        // v2.18.0: scares that leave Minecraft entirely. Every tick, because the chat spam of
        // the "hello" event has to land on exact ticks to read like people joining.
        HelloChatSpam.tick(server);
        if (server.getTickCount() % 20 == 0) {
            DesktopScareDirector.tick(server);
        }

        // Pets follow their owner no matter how the owner got to another dimension. This is
        // only the safety net for teleports that fire no event at all - the real crossing
        // happens inside the pet's own tick, so it never needs to be polled often.
        if (server.getTickCount() % 100 == 0) {
            ensurePetsFollow(server);
        }

        if (!UnderWorldConfigHolder.isModEnabled() || data.areEventsPaused()) {
            return;
        }

        // 1. One-time per world Day 1 evening friend join event
        if (!data.hasFriendJoined() && UnderWorldConfigHolder.get().friend.friendEnabled.get()) {
            long eveningTime = UnderWorldConfigHolder.get().friend.friendEveningTime.get();
            long dayTime = overworld.getDayTime();
            if (dayTime >= eveningTime && (dayTime % 24000L) >= eveningTime) {
                triggerFriendJoinEvent(server, overworld, pickSurvivalPlayer(overworld));
            }
        }

        // 2. Ambient friend chat whispers after join
        if (data.hasFriendJoined() && UnderWorldConfigHolder.get().friend.friendAmbientChatEnabled.get()) {
            int timer = data.getAmbientChatTimerTicks() - 1;
            if (timer <= 0) {
                String msg = triggerFriendAmbientChat(server);
                if (UnderWorldConfigHolder.get().general.debugLogging.get()) {
                    UnderWorldMod.LOGGER.info("friend ambient chat sent: {}", msg);
                }
                int interval = UnderWorldConfigHolder.get().friend.friendAmbientChatIntervalTicks.get();
                data.setAmbientChatTimerTicks(interval + overworld.getRandom().nextInt(Math.max(100, interval / 2)));
            } else {
                data.setAmbientChatTimerTicks(timer);
            }
        }

        // 2b. Physical Friend Stalker spawning when absent
        if (data.hasFriendJoined() && UnderWorldConfigHolder.get().friend.friendStalkerEnabled.get()) {
            int stalkCd = data.getFriendStalkCooldownTicks() - 1;
            if (stalkCd <= 0) {
                data.setFriendStalkCooldownTicks(1800 + overworld.getRandom().nextInt(1800));
                if (!hasFriendInServer(server, data)) {
                    ServerPlayer target = pickSurvivalPlayer(overworld);
                    if (target != null) {
                        spawnFriendNear(overworld, target, data);
                    }
                }
            } else {
                data.setFriendStalkCooldownTicks(stalkCd);
            }
        }

        // 2c. Dynamic survival structure events (both classic oddity/nostalgia & server-lore builds)
        if (UnderWorldConfigHolder.isDynamicStructureEventsEnabled()) {
            int structCd = data.getStructureEventCooldownTicks() - 1;
            if (structCd <= 0) {
                int interval = UnderWorldConfigHolder.getDynamicStructureIntervalTicks();
                data.setStructureEventCooldownTicks(interval + overworld.getRandom().nextInt(Math.max(200, interval / 2)));
                ServerPlayer structTarget = pickSurvivalPlayer(overworld);
                if (structTarget != null && !isSpawnProtected(structTarget)) {
                    String spawned = LoreStructureSpawner.trySpawnDynamicStructureAround(overworld, structTarget, data);
                    if (spawned != null && UnderWorldConfigHolder.get().general.debugLogging.get()) {
                        UnderWorldMod.LOGGER.info("Dynamic survival structure {} appeared near {}", spawned, structTarget.getGameProfile().getName());
                    }
                }
            } else {
                data.setStructureEventCooldownTicks(structCd);
            }
        }

        // 3. Rare automatic encounters checked every 5 seconds (100 ticks)
        if (data.getTruthCooldownTicks() > 0) {
            data.setTruthCooldownTicks(data.getTruthCooldownTicks() - 1);
        }

        int cooldown = data.getEventCooldownTicks();
        if (cooldown > 0) {
            data.setEventCooldownTicks(cooldown - 1);
            return;
        }

        if (server.getTickCount() % 100 != 0) {
            return;
        }

        ServerPlayer target = pickSurvivalPlayer(overworld);
        if (target == null || isSpawnProtected(target)) {
            return;
        }

        if (hasNearbyHorrorEntity(overworld, target.position(), 64.0D)) {
            return;
        }

        RandomSource random = overworld.getRandom();
        BlockPos playerPos = target.blockPosition();
        boolean seeSky = overworld.canSeeSky(playerPos);

        // Rare lore book event: "the void project" / VUI (void under internet)
        if (!data.hasVoidProjectBook(target.getUUID()) && random.nextDouble() < 0.014D) {
            if (triggerVoidProjectBookEvent(server, target)) {
                data.setEventCooldownTicks(4000 + random.nextInt(3600));
                return;
            }
        }

        // Aquatic Demon Fish hunt when swimming or boating in water!
        boolean inWaterOrBoat = target.isInWaterOrBubble()
                || target.getVehicle() instanceof Boat
                || overworld.getFluidState(playerPos.below()).is(FluidTags.WATER);
        if (inWaterOrBoat && UnderWorldConfigHolder.get().demonFish.demonFishEnabled.get()) {
            double dfChance = UnderWorldConfigHolder.get().demonFish.demonFishSpawnChance.get() * 0.30D;
            if (random.nextDouble() < dfChance) {
                if (triggerDemonFishEncounter(overworld, target) != null) {
                    data.setEventCooldownTicks(3200 + random.nextInt(2400));
                    return;
                }
            }
        }

        // Super-mega-rare automatic event: The Truth
        if (data.getTruthCooldownTicks() <= 0
                && !hasActiveTruth(server)
                && UnderWorldConfigHolder.get().theTruth.theTruthEnabled.get()) {
            double truthChance = UnderWorldConfigHolder.get().theTruth.theTruthSpawnChance.get() * 0.12D;
            if (random.nextDouble() < truthChance) {
                if (triggerTheTruthEncounter(overworld, target) != null) {
                    data.setTruthCooldownTicks(36000 + random.nextInt(36000));
                    data.setEventCooldownTicks(6000 + random.nextInt(6000));
                    return;
                }
            }
        }

        // Cave encounters: Hands or Cave Giant Spider
        if (!seeSky && target.getY() < 48.0D
                && overworld.getMaxLocalRawBrightness(playerPos) <= 6) {
            if (UnderWorldConfigHolder.isCaveGiantSpiderEnabled()
                    && random.nextDouble() < UnderWorldConfigHolder.getCaveGiantSpiderSpawnChance()) {
                if (triggerCaveGiantSpiderEncounter(overworld, target) != null) {
                    data.setEventCooldownTicks(3000 + random.nextInt(2600));
                    return;
                }
            }
            if (UnderWorldConfigHolder.get().hands.handsEnabled.get()) {
                double chance = UnderWorldConfigHolder.get().hands.handsCaveSpawnChance.get() * 0.20D;
                if (random.nextDouble() < chance) {
                    if (triggerHandsEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3600 + random.nextInt(3600));
                        return;
                    }
                }
            }
        }

        // Surface encounters: The Infected (saveli_muzikant), Hands Mimic, The Sky, Tree?, Clock, The Mimic, The Ball, The Cube
        if (seeSky) {
            if (UnderWorldConfigHolder.isTheInfectedEnabled()
                    && random.nextDouble() < UnderWorldConfigHolder.getTheInfectedSpawnChance()) {
                if (triggerTheInfectedEncounter(overworld, target) != null) {
                    data.setEventCooldownTicks(3600 + random.nextInt(3600));
                    return;
                }
            }
            if (UnderWorldConfigHolder.get().hands.handsEnabled.get()
                    && UnderWorldConfigHolder.getHandsMimicChance() > 0.0D) {
                double mimicHandsChance = UnderWorldConfigHolder.getHandsMimicChance() * 0.08D;
                if (random.nextDouble() < mimicHandsChance) {
                    if (triggerHandsMimicEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3200 + random.nextInt(3200));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.isTheCubeEnabled()) {
                double cubeChance = UnderWorldConfigHolder.getTheCubeSpawnChance() * 0.20D;
                if (random.nextDouble() < cubeChance) {
                    if (triggerTheCubeEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3400 + random.nextInt(3200));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.get().theSky.theSkyEnabled.get()) {
                double skyChance = UnderWorldConfigHolder.get().theSky.theSkySpawnChance.get() * 0.15D;
                if (random.nextDouble() < skyChance) {
                    if (triggerTheSkyEncounter(overworld, target, 50, 80) != null) {
                        data.setEventCooldownTicks(4800 + random.nextInt(4800));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.get().theMimic.theMimicEnabled.get()) {
                double mimicChance = UnderWorldConfigHolder.get().theMimic.theMimicSpawnChance.get() * 0.20D;
                if (random.nextDouble() < mimicChance) {
                    if (triggerTheMimicEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3400 + random.nextInt(3000));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.get().theBall.theBallEnabled.get()) {
                double ballChance = UnderWorldConfigHolder.get().theBall.theBallSpawnChance.get() * 0.18D;
                if (random.nextDouble() < ballChance) {
                    if (triggerTheBallEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3000 + random.nextInt(3000));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.get().treeMimic.treeMimicEnabled.get()) {
                Holder<Biome> biome = overworld.getBiome(playerPos);
                boolean wooded = biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA);
                double treeChance = UnderWorldConfigHolder.get().treeMimic.treeMimicSpawnChance.get() * (wooded ? 0.22D : 0.08D);
                if (random.nextDouble() < treeChance) {
                    if (triggerTreeEncounter(overworld, target) != null) {
                        data.setEventCooldownTicks(3600 + random.nextInt(3600));
                        return;
                    }
                }
            }

            if (UnderWorldConfigHolder.get().clock.clockEnabled.get()
                    && UnderWorldConfigHolder.get().dimensions.timeDimensionEnabled.get()) {
                double clockChance = UnderWorldConfigHolder.get().clock.clockSpawnChance.get() * 0.16D;
                if (random.nextDouble() < clockChance) {
                    if (triggerClockEncounter(overworld, target, false) != null) {
                        data.setEventCooldownTicks(4200 + random.nextInt(3600));
                        return;
                    }
                }
            }

            // Super-rare night horror event: "welcome to the hell"
            if (overworld.isNight() && random.nextDouble() < 0.008D) {
                Advancement hellAdv = server.getAdvancements().getAdvancement(UnderWorldMod.id("welcome_to_the_hell"));
                if (hellAdv != null && !target.getAdvancements().getOrStartProgress(hellAdv).isDone()) {
                    triggerWelcomeToTheHellEvent(server, target);
                    data.setEventCooldownTicks(6000 + random.nextInt(4800));
                }
            }
        }
    }

    private static void tickBedErrorWarps(ServerLevel overworld) {
        double chance = UnderWorldConfigHolder.getErrorBedWarpChance();
        for (ServerPlayer player : List.copyOf(overworld.players())) {
            UUID id = player.getUUID();
            if (!player.isSleeping()) {
                BED_WARP_ROLLS.remove(id);
                continue;
            }
            Boolean willWarp = BED_WARP_ROLLS.get(id);
            if (willWarp == null) {
                willWarp = overworld.getRandom().nextDouble() < chance;
                BED_WARP_ROLLS.put(id, willWarp);
            }
            if (willWarp && player.getSleepTimer() >= 35) {
                BED_WARP_ROLLS.remove(id);
                player.stopSleepInBed(true, true);
                ModDimensions.sendToError(player);
            }
        }
    }

    private static void tickErrorDimension(MinecraftServer server) {
        ServerLevel errorLevel = server.getLevel(ModDimensions.THE_ERROR);
        if (errorLevel == null || errorLevel.players().isEmpty()) {
            return;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        for (ServerPlayer player : List.copyOf(errorLevel.players())) {
            player.fallDistance = 0.0F;
            if (player.getY() < -4.0D) {
                int sy = ErrorChunkGenerator.getSurfaceYAt(8, 8);
                player.teleportTo(errorLevel, 8.5D, sy + 1.0D, 8.5D, player.getYRot(), player.getXRot());
            }
            int remaining = data.getErrorReturnTimer(player.getUUID());
            if (remaining <= 0) {
                remaining = UnderWorldConfigHolder.getErrorStayDurationTicks();
                data.setErrorReturnTimer(player.getUUID(), remaining);
            }
            remaining--;
            if (remaining <= 0) {
                ModDimensions.returnFromError(player);
            } else {
                data.setErrorReturnTimer(player.getUUID(), remaining);
                if (server.getTickCount() % 20 == 0) {
                    int secTotal = (remaining + 19) / 20;
                    int mins = secTotal / 60;
                    int secs = secTotal % 60;
                    String formatted = String.format("%02d:%02d", mins, secs);
                    player.displayClientMessage(Component.translatable("message.under_world.error_timer", formatted), true);
                }
            }
        }
    }

    private static void tickTimeDimension(MinecraftServer server) {
        ServerLevel timeLevel = server.getLevel(ModDimensions.THE_TIME);
        if (timeLevel == null || timeLevel.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(timeLevel.players())) {
            // Endless sky-clock void wrap if falling off a clock disc — safe drop height + extended slow falling
            if (player.getY() < -12.0D) {
                BlockPos disc = TimeChunkGenerator.findNearestSafeDiscPos(player.getBlockX(), player.getBlockZ());
                player.fallDistance = 0.0F;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, false, false));
                player.teleportTo(timeLevel, disc.getX() + 0.5D, disc.getY() + 18.0D, disc.getZ() + 0.5D, player.getYRot(), player.getXRot());
            }

            if (server.getTickCount() % 80 != 0) {
                continue;
            }
            if (UnderWorldConfigHolder.get() != null && !UnderWorldConfigHolder.get().dimensions.clockTimeHuntEnabled.get()) {
                continue;
            }
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 88.0D, 64.0D, 88.0D);
            int existing = timeLevel.getEntitiesOfClass(ClockEntity.class, nearby).size();
            if (existing == 0 && timeLevel.getRandom().nextFloat() < 0.70F) {
                triggerClockEncounter(timeLevel, player, true);
            }
        }
    }

    private static void checkVoidShrineWarps(ServerLevel overworld) {
        for (ServerPlayer player : List.copyOf(overworld.players())) {
            if (player.isSpectator() || player.isOnPortalCooldown()) {
                continue;
            }
            if (VoidShrinePiece.isPlayerInsideVoidShrine(overworld, player.blockPosition())) {
                player.setPortalCooldown(100);
                ModDimensions.sendToFunWorld(player);
            }
        }
    }

    /**
     * Repairs flowers generated before the fix below existed.
     *
     * <p>Older worlds were generated with {@code chunk.setBlockState()} directly, which skips
     * block-entity creation, so every generated Fun Flower in them is a block with no block
     * entity - and a {@code BaseEntityBlock} without its block entity renders as nothing at
     * all. Hand-placed flowers were always fine, which is exactly the bug players reported.
     * This walks the chunks around the player once and gives any stranded flower its block
     * entity back, so old worlds heal as people walk through them.
     */
    /**
     * Re-seeds the Fun World around a player.
     *
     * <p>Two different bugs are covered here:
     * <ul>
     *   <li>chunks generated before 2.11.1 have flowers without their block entity, and an
     *       entity-rendered flower without a block entity is invisible;</li>
     *   <li>chunks generated by 2.11.1-2.12.0 were decorated with local coordinates, so every
     *       plant of the whole dimension landed in the one chunk at the origin and the rest of
     *       the meadow stayed bare.</li>
     * </ul>
     * The chunk generator can reproduce both the exact plant list and the exact positions from
     * its seed, so the repair is just "run decoration again, with world coordinates".
     */
    private static void repairFunFlowers(ServerLevel level, ServerPlayer player) {
        ChunkPos center = player.chunkPosition();
        // The ring around a player is 169 chunks, and both passes below touch block entities,
        // so walk it with a cursor: two chunks per pass, never a burst that would stall a tick.
        int radius = 6;
        int side = radius * 2 + 1;
        int index = FUN_RESOW_CURSOR.getOrDefault(player.getUUID(), 0) % (side * side);
        FUN_RESOW_CURSOR.put(player.getUUID(), index + FUN_THIN_PER_PASS);
        for (int n = 0; n < FUN_THIN_PER_PASS; n++) {
            int i = (index + n) % (side * side);
            int dx = i % side - radius;
            int dz = i / side - radius;
            ChunkPos target = new ChunkPos(center.x + dx, center.z + dz);
            // 1. chunks made by the old (over-dense) generator: drop the extra plants
            FunWorldChunkGenerator.thinChunk(level, target, FUN_PLANT_KEEP_EVERY);
            // 2. chunks made by the broken generator: re-seed the meadow properly
            FunWorldChunkGenerator.resowChunk(level, target);
        }
    }

    /** How many chunks the Fun World plant upkeep touches per pass. */
    private static final int FUN_THIN_PER_PASS = 2;
    /** One in this many plants survives in a chunk generated by the old, over-dense version. */
    private static final int FUN_PLANT_KEEP_EVERY = 4;
    private static final Map<UUID, Integer> FUN_RESOW_CURSOR = new ConcurrentHashMap<>();

    /**
     * Keeps the Fun World meadow planted.
     *
     * <p>Runs for every player in the dimension (this used to hang off the Eyes of Fun night
     * encounter, so nobody ever got their flowers fixed during the day) and walks a 13x13
     * chunk ring around each player, a few chunks per pass so the tick stays cheap.
     */
    private static void tickFunWorldPlants(MinecraftServer server) {
        ServerLevel funLevel = server.getLevel(ModDimensions.THE_FUN_WORLD);
        if (funLevel == null || funLevel.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(funLevel.players())) {
            repairFunFlowers(funLevel, player);
        }
    }

    private static void tickFunWorld(MinecraftServer server) {
        if (UnderWorldConfigHolder.get() != null && !UnderWorldConfigHolder.get().dimensions.eyesOfFunEnabled.get()) {
            return;
        }
        ServerLevel funLevel = server.getLevel(ModDimensions.THE_FUN_WORLD);
        if (funLevel == null || funLevel.players().isEmpty()) {
            return;
        }
        long timeOfDay = funLevel.getDayTime() % 24000L;
        if (timeOfDay < 12600L || timeOfDay > 23400L) {
            return;
        }

        for (ServerPlayer player : List.copyOf(funLevel.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 72.0D, 48.0D, 72.0D);
            int existing = funLevel.getEntitiesOfClass(EyesOfFunEntity.class, nearby).size();
            if (existing < 2 && funLevel.getRandom().nextFloat() < 0.45F) {
                triggerEyesOfFunEncounter(funLevel, player);
            }
        }
    }

    private static void tickMaze(MinecraftServer server) {
        if (UnderWorldConfigHolder.get() != null && !UnderWorldConfigHolder.get().dimensions.mazeEnabled.get()) {
            return;
        }
        ServerLevel mazeLevel = server.getLevel(ModDimensions.MAZE);
        if (mazeLevel == null || mazeLevel.players().isEmpty()) {
            return;
        }

        long now = mazeLevel.getGameTime();
        for (ServerPlayer player : List.copyOf(mazeLevel.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            Long cooldownUntil = MAZE_SMILE_COOLDOWN_UNTIL_TICK.get(player.getUUID());
            if (cooldownUntil != null && now < cooldownUntil) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 96.0D, 32.0D, 96.0D);
            int existing = mazeLevel.getEntitiesOfClass(SmileEntity.class, nearby).size();
            if (existing == 0 && mazeLevel.getRandom().nextFloat() < 0.30F) {
                if (triggerSmileEncounter(mazeLevel, player) != null) {
                    MAZE_SMILE_COOLDOWN_UNTIL_TICK.put(player.getUUID(), now + 300L);
                }
            }
        }
    }

    private static void tickPlainsDimension(MinecraftServer server) {
        ServerLevel plains = server.getLevel(ModDimensions.THE_PLAINS);
        if (plains == null || plains.players().isEmpty() || !plains.isNight()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(plains.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 88.0D, 48.0D, 88.0D);
            int existing = plains.getEntitiesOfClass(LivingPylonEntity.class, nearby).size();
            if (existing == 0 && plains.getRandom().nextFloat() < 0.45F) {
                triggerLivingPylonEncounter(plains, player);
            }
        }
    }

    private static void tickWindOceanDimension(MinecraftServer server) {
        ServerLevel ocean = server.getLevel(ModDimensions.THE_WIND_OCEAN);
        if (ocean == null || ocean.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(ocean.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 96.0D, 48.0D, 96.0D);
            int existing = ocean.getEntitiesOfClass(WindTurbineStalkerEntity.class, nearby).size();
            if (existing < 2 && ocean.getRandom().nextFloat() < 0.50F) {
                triggerWindTurbineEncounter(ocean, player, false);
            }
        }
    }

    private static void tickCoralReefDimension(MinecraftServer server) {
        ServerLevel reef = server.getLevel(ModDimensions.THE_CORAL_REEF);
        if (reef == null || reef.players().isEmpty()) {
            return;
        }
        long dayTime = reef.getDayTime() % 24000L;
        boolean isNight = dayTime >= 13000L && dayTime < 23500L;
        if (!isNight) {
            // Despawn nighttime DemonFish calmly when dawn breaks
            for (DemonFishEntity fish : reef.getEntities(ModEntities.DEMON_FISH.get(), Entity::isAlive)) {
                reef.sendParticles(ParticleTypes.BUBBLE, fish.getX(), fish.getY() + 0.5D, fish.getZ(), 10, 0.4D, 0.3D, 0.4D, 0.04D);
                fish.discard();
            }
            return;
        }
        for (ServerPlayer player : List.copyOf(reef.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 64.0D, 48.0D, 64.0D);
            int existing = reef.getEntitiesOfClass(DemonFishEntity.class, nearby).size();
            if (existing < 3 && reef.getRandom().nextFloat() < 0.72F) {
                triggerCoralReefDemonFishSpawn(reef, player);
            }
        }
    }

    @Nullable
    private static DemonFishEntity triggerCoralReefDemonFishSpawn(ServerLevel reef, ServerPlayer player) {
        RandomSource rng = reef.getRandom();
        for (int attempt = 0; attempt < 24; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 12.0D + rng.nextDouble() * 14.0D;
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            int floorY = CoralReefChunkGenerator.getFloorY(tx, tz);
            int minWaterY = Math.min(CoralReefChunkGenerator.SEA_LEVEL - 2, floorY + 2);
            int maxWaterY = CoralReefChunkGenerator.SEA_LEVEL - 1;
            if (minWaterY > maxWaterY) continue;
            int ty = Mth.clamp(player.getBlockY(), minWaterY, maxWaterY);
            BlockPos pos = new BlockPos(tx, ty, tz);
            if (reef.getFluidState(pos).is(FluidTags.WATER)) {
                DemonFishEntity fish = ModEntities.DEMON_FISH.get().create(reef);
                if (fish != null) {
                    fish.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, rng.nextFloat() * 360.0F, 0.0F);
                    fish.finalizeSpawn(reef, reef.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
                    fish.setTarget(player);
                    reef.addFreshEntity(fish);
                    reef.playSound(null, pos, ModSounds.DEMON_FISH_AMBUSH.get(), SoundSource.HOSTILE, 1.35F, 0.85F);
                    return fish;
                }
            }
        }
        return null;
    }

    private static void tickOverworldUnderBedrockVoid(ServerLevel overworld) {
        int minY = overworld.getMinBuildHeight();
        for (ServerPlayer player : List.copyOf(overworld.players())) {
            if (!player.isSpectator() && player.isAlive() && !player.isOnPortalCooldown()
                    && player.getY() < (minY - 1.5D)) {
                player.setPortalCooldown(100);
                player.fallDistance = 0.0F;
                if (overworld.getRandom().nextBoolean()) {
                    ModDimensions.sendToUnderVoid(player);
                } else {
                    ModDimensions.sendToTheVoid(player);
                }
            }
        }
    }

    private static void tickTheVoidDimension(MinecraftServer server) {
        ServerLevel theVoid = server.getLevel(ModDimensions.THE_VOID);
        if (theVoid == null) {
            return;
        }
        // Keep "the void" completely devoid of any entities
        List<Entity> toDiscard = new ArrayList<>();
        for (Entity ent : theVoid.getAllEntities()) {
            // his own pet is not part of the void's emptiness - he travelled here with you
            if (!(ent instanceof ServerPlayer) && ent instanceof LivingEntity && !isPet(ent)) {
                toDiscard.add(ent);
            }
        }
        for (Entity ent : toDiscard) {
            ent.discard();
        }
        if (theVoid.players().isEmpty()) {
            return;
        }
        if (server.getTickCount() % 80 == 0) {
            ModDimensions.ensureTheVoidSpawnStructures(theVoid);
        }
        for (ServerPlayer player : List.copyOf(theVoid.players())) {
            player.fallDistance = 0.0F;
            if (player.getY() < 12.0D) {
                player.teleportTo(theVoid, 8.5D, 65.0D, 8.5D, player.getYRot(), player.getXRot());
            }
        }
    }

    private static void tickBedrocklessVoidFall(MinecraftServer server) {
        for (ServerPlayer player : List.copyOf(server.getPlayerList().getPlayers())) {
            if (player.isSpectator() || !player.isAlive() || player.isOnPortalCooldown()) {
                continue;
            }
            Level level = player.level();
            if (!isBedrocklessVoidcraftRedirectDim(level)) {
                continue;
            }
            double triggerY = (ModDimensions.isOldCity(level) || ModDimensions.isThePlayground(level))
                    ? 6.0D
                    : level.getMinBuildHeight() - 2.0D;
            if (player.getY() < triggerY) {
                player.setPortalCooldown(100);
                player.fallDistance = 0.0F;
                ModDimensions.sendToVoidcraft(player);
            }
        }
    }

    /**
     * The living part of the Endless Mountains.
     *
     * <p>The reference is an empty-looking place, so this is deliberately quiet: a handful of
     * hands and cave spiders in the folds of the hills, one the sky hanging over the ridge now
     * and then, and - in the copses - a tree that is not quite a tree. Nothing spawns in view;
     * everything appears at least thirty blocks out, and the cap is low, so the mountains stay
     * the lonely place the picture shows.
     */
    private static void tickEndlessMountainsDimension(MinecraftServer server) {
        ServerLevel mountains = server.getLevel(ModDimensions.ENDLESS_MOUNTAINS);
        if (mountains == null || mountains.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(mountains.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 96.0D, 64.0D, 96.0D);
            int mobs = mountains.getEntitiesOfClass(HandsEntity.class, nearby).size()
                    + mountains.getEntitiesOfClass(CaveGiantSpiderEntity.class, nearby).size()
                    + mountains.getEntitiesOfClass(TreeMimicEntity.class, nearby).size();
            if (mobs >= 5 || mountains.getRandom().nextFloat() >= 0.55F) {
                continue;
            }
            BlockPos spot = findMountainSpotAroundPlayer(mountains, player, 30, 54);
            if (spot == null) {
                continue;
            }
            float roll = mountains.getRandom().nextFloat();
            if (roll < 0.42F) {
                CaveGiantSpiderEntity spider = ModEntities.CAVE_GIANT_SPIDER.get().create(mountains);
                if (spider != null) {
                    spider.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                            mountains.getRandom().nextFloat() * 360.0F, 0.0F);
                    spider.finalizeSpawn(mountains, mountains.getCurrentDifficultyAt(spot),
                            MobSpawnType.NATURAL, null, null);
                    mountains.addFreshEntity(spider);
                }
            } else if (roll < 0.82F) {
                HandsEntity hands = ModEntities.HANDS.get().create(mountains);
                if (hands != null) {
                    hands.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                            mountains.getRandom().nextFloat() * 360.0F, 0.0F);
                    hands.finalizeSpawn(mountains, mountains.getCurrentDifficultyAt(spot),
                            MobSpawnType.NATURAL, null, null);
                    hands.setTarget(player);
                    mountains.addFreshEntity(hands);
                }
            } else if (mountains.getRandom().nextFloat() < 0.35F) {
                // only ever in a copse - a tree among trees
                if (!com.underworld.mod.world.dimension.EndlessMountainsChunkGenerator
                        .inGrove(spot.getX(), spot.getZ())) {
                    continue;
                }
                TreeMimicEntity tree = ModEntities.TREE_MIMIC.get().create(mountains);
                if (tree != null) {
                    tree.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                            mountains.getRandom().nextFloat() * 360.0F, 0.0F);
                    tree.finalizeSpawn(mountains, mountains.getCurrentDifficultyAt(spot),
                            MobSpawnType.NATURAL, null, null);
                    mountains.addFreshEntity(tree);
                }
            }
        }

        // the sky: one at a time, very high, and only when the weather is quiet
        if (server.getTickCount() % 400 != 0 || mountains.players().isEmpty()) {
            return;
        }
        long existing = mountains.getEntitiesOfClass(TheSkyEntity.class,
                AABB.ofSize(mountains.players().get(0).position(), 400.0D, 256.0D, 400.0D)).size();
        if (existing > 0 || mountains.getRandom().nextFloat() > 0.25F) {
            return;
        }
        ServerPlayer target = pickSurvivalPlayer(mountains);
        if (target == null) {
            return;
        }
        TheSkyEntity sky = ModEntities.THE_SKY.get().create(mountains);
        if (sky == null) {
            return;
        }
        double angle = mountains.getRandom().nextDouble() * Math.PI * 2.0D;
        double distance = 60.0D + mountains.getRandom().nextDouble() * 40.0D;
        double x = target.getX() + Math.cos(angle) * distance;
        double z = target.getZ() + Math.sin(angle) * distance;
        int surface = com.underworld.mod.world.dimension.EndlessMountainsChunkGenerator.getSurfaceY(
                Mth.floor(x), Mth.floor(z));
        sky.moveTo(x, surface + 46.0D, z, mountains.getRandom().nextFloat() * 360.0F, 0.0F);
        mountains.addFreshEntity(sky);
    }

    /**
     * A standable spot on the hillside in an annulus around the player, found by asking the
     * generator itself for the surface height instead of trusting a heightmap query.
     */
    @Nullable
    private static BlockPos findMountainSpotAroundPlayer(ServerLevel level, ServerPlayer player,
                                                         int minDist, int maxDist) {
        RandomSource rng = level.getRandom();
        for (int attempt = 0; attempt < 40; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + rng.nextDouble() * (maxDist - minDist);
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            int surface = com.underworld.mod.world.dimension.EndlessMountainsChunkGenerator
                    .getSurfaceY(tx, tz);
            if (surface < 58 || surface > 112) {
                continue;
            }
            BlockPos cand = new BlockPos(tx, surface + 1, tz);
            if (!level.hasChunkAt(cand)) {
                continue;
            }
            if (level.getBlockState(cand).isAir() && level.getBlockState(cand.above()).isAir()) {
                return cand;
            }
        }
        return null;
    }

    private static void tickInfiniteCavesDimension(MinecraftServer server) {
        ServerLevel caves = server.getLevel(ModDimensions.INFINITE_CAVES);
        if (caves == null) {
            return;
        }
        // Purge any stray vanilla mobs if somehow spawned
        List<Mob> stray = new ArrayList<>();
        for (Entity ent : caves.getAllEntities()) {
            if (ent instanceof Mob mob && !(mob instanceof CaveGiantSpiderEntity) && !(mob instanceof HandsEntity)) {
                stray.add(mob);
            }
        }
        for (Mob mob : stray) {
            mob.discard();
        }
        if (caves.players().isEmpty()) {
            return;
        }

        for (ServerPlayer player : List.copyOf(caves.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 80.0D, 56.0D, 80.0D);
            int spiders = caves.getEntitiesOfClass(CaveGiantSpiderEntity.class, nearby).size();
            int hands = caves.getEntitiesOfClass(HandsEntity.class, nearby).size();
            if ((spiders + hands) >= 4 || caves.getRandom().nextFloat() >= 0.72F) {
                continue;
            }
            BlockPos spot = findInfiniteCavesSpotAroundPlayer(caves, player, 12, 28);
            if (spot == null) {
                continue;
            }
            boolean spawnSpider = (caves.getRandom().nextFloat() < 0.74F);
            if (spawnSpider) {
                CaveGiantSpiderEntity spider = ModEntities.CAVE_GIANT_SPIDER.get().create(caves);
                if (spider != null) {
                    spider.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                            caves.getRandom().nextFloat() * 360.0F, 0.0F);
                    spider.finalizeSpawn(caves, caves.getCurrentDifficultyAt(spot), MobSpawnType.NATURAL, null, null);
                    caves.addFreshEntity(spider);
                }
            } else {
                HandsEntity handsMob = ModEntities.HANDS.get().create(caves);
                if (handsMob != null) {
                    handsMob.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                            caves.getRandom().nextFloat() * 360.0F, 0.0F);
                    handsMob.finalizeSpawn(caves, caves.getCurrentDifficultyAt(spot), MobSpawnType.NATURAL, null, null);
                    handsMob.setTarget(player);
                    caves.addFreshEntity(handsMob);
                }
            }
        }
    }

    private static void tickVoidcraftDimension(MinecraftServer server) {
        if (!UnderWorldConfigHolder.isVoidPlayerEnabled()) {
            return;
        }
        ServerLevel vc = server.getLevel(ModDimensions.VOIDCRAFT);
        if (vc == null || vc.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(vc.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 84.0D, 48.0D, 84.0D);
            int existing = vc.getEntitiesOfClass(VoidPlayerEntity.class, nearby).size();
            if (existing == 0 && vc.getRandom().nextDouble() < UnderWorldConfigHolder.getVoidPlayerSpawnChance()) {
                triggerVoidPlayerEncounter(vc, player);
            }
        }
    }

    private static void tickPlaygroundDimension(MinecraftServer server) {
        ServerLevel pg = server.getLevel(ModDimensions.THE_PLAYGROUND);
        if (pg == null || pg.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(pg.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            if (UnderWorldConfigHolder.isTheJoyEnabled()) {
                AABB nearby = AABB.ofSize(player.position(), 88.0D, 40.0D, 88.0D);
                int joyCount = pg.getEntitiesOfClass(TheJoyEntity.class, nearby).size();
                if (joyCount == 0 && pg.getRandom().nextDouble() < UnderWorldConfigHolder.getTheJoySpawnChance()) {
                    triggerTheJoyEncounter(pg, player);
                }
            }
            // Occasional Demon Fish swimming inside giant 2nd-floor plastic-ball pools
            if (player.getY() >= PlaygroundChunkGenerator.POOL_FLOOR_Y - 2.0D) {
                AABB poolBox = AABB.ofSize(player.position(), 72.0D, 24.0D, 72.0D);
                int fishCount = pg.getEntitiesOfClass(DemonFishEntity.class, poolBox).size();
                if (fishCount < 2 && pg.getRandom().nextFloat() < 0.30F) {
                    BlockPos ballSpot = findPlasticBallsSpotAround(pg, player, 8, 28);
                    if (ballSpot != null) {
                        DemonFishEntity fish = ModEntities.DEMON_FISH.get().create(pg);
                        if (fish != null) {
                            fish.moveTo(ballSpot.getX() + 0.5D, ballSpot.getY(), ballSpot.getZ() + 0.5D,
                                    pg.getRandom().nextFloat() * 360.0F, 0.0F);
                            fish.finalizeSpawn(pg, pg.getCurrentDifficultyAt(ballSpot), MobSpawnType.NATURAL, null, null);
                            fish.setTarget(player);
                            pg.addFreshEntity(fish);
                        }
                    }
                }
            }
        }
    }

    @Nullable
    public static VoidPlayerEntity triggerVoidPlayerEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findFloorSpotInRange(level, player, 14, 28,
                VoidcraftChunkGenerator.FLOOR_Y, VoidcraftChunkGenerator.FLOOR_Y + 8, 4);
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 12, 24, false);
        }
        if (pos == null) {
            return null;
        }
        VoidPlayerEntity vp = ModEntities.VOID_PLAYER.get().create(level);
        if (vp == null) {
            return null;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        vp.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        vp.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(vp);
        return vp;
    }

    @Nullable
    public static TheBuilderPro2Entity triggerBuilderEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 14, 26, false);
        if (pos == null) {
            return null;
        }
        TheBuilderPro2Entity builder = ModEntities.THE_BUILDER_PRO2.get().create(level);
        if (builder == null) {
            return null;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        builder.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        builder.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(builder);
        level.playSound(null, pos, ModSounds.BUILDER_WATCH.get(), SoundSource.AMBIENT, 1.2F, 0.75F);
        return builder;
    }

    @Nullable
    public static WorkerEntity triggerWorkerEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 16, 28, false);
        if (pos == null) {
            return null;
        }
        WorkerEntity worker = ModEntities.WORKER.get().create(level);
        if (worker == null) {
            return null;
        }
        worker.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        worker.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(worker);
        level.playSound(null, pos, ModSounds.WORKER_LISTEN.get(), SoundSource.AMBIENT, 1.1F, 0.9F);
        return worker;
    }

    @Nullable
    public static TheJoyEntity triggerTheJoyEncounter(ServerLevel level, ServerPlayer player) {
        int minY = player.getY() >= PlaygroundChunkGenerator.POOL_FLOOR_Y
                ? PlaygroundChunkGenerator.POOL_SURFACE_Y : PlaygroundChunkGenerator.FLOOR_Y;
        int maxY = player.getY() >= PlaygroundChunkGenerator.POOL_FLOOR_Y
                ? PlaygroundChunkGenerator.POOL_SURFACE_Y + 6 : PlaygroundChunkGenerator.FLOOR_Y + 8;
        BlockPos pos = findFloorSpotInRange(level, player, 14, 28, minY, maxY, 3);
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 12, 24, true);
        }
        if (pos == null) {
            return null;
        }
        TheJoyEntity joy = ModEntities.THE_JOY.get().create(level);
        if (joy == null) {
            return null;
        }
        joy.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        joy.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        joy.setTarget(player);
        level.addFreshEntity(joy);
        level.playSound(null, pos, ModSounds.THE_JOY_HUM.get(), SoundSource.HOSTILE, 1.5F, 1.0F);
        return joy;
    }

    @Nullable
    private static BlockPos findInfiniteCavesSpotAroundPlayer(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        RandomSource rng = level.getRandom();
        int baseY = player.getBlockY();
        for (int attempt = 0; attempt < 42; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + rng.nextDouble() * (maxDist - minDist);
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            for (int dy = 0; dy <= 14; dy++) {
                int[] offsets = dy == 0 ? new int[]{0} : new int[]{dy, -dy};
                for (int off : offsets) {
                    int ty = Mth.clamp(baseY + off, -58, 120);
                    BlockPos cand = new BlockPos(tx, ty, tz);
                    if (isValidCaveSpot(level, cand)) {
                        return cand;
                    }
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findFloorSpotInRange(ServerLevel level, ServerPlayer player,
                                                 int minDist, int maxDist, int minY, int maxY, int requiredHeadroom) {
        RandomSource rng = level.getRandom();
        for (int attempt = 0; attempt < 36; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + rng.nextDouble() * (maxDist - minDist);
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            for (int y = minY; y <= maxY; y++) {
                BlockPos cand = new BlockPos(tx, y + 1, tz);
                if (!level.getBlockState(cand.below()).isSolidRender(level, cand.below())) {
                    continue;
                }
                if (!level.getFluidState(cand).isEmpty() || !level.getFluidState(cand.below()).isEmpty()) {
                    continue;
                }
                boolean clear = true;
                for (int h = 0; h < requiredHeadroom; h++) {
                    if (!level.getBlockState(cand.above(h)).isAir()) {
                        clear = false;
                        break;
                    }
                }
                if (clear) {
                    return cand;
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findPlasticBallsSpotAround(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        RandomSource rng = level.getRandom();
        for (int attempt = 0; attempt < 36; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + rng.nextDouble() * (maxDist - minDist);
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            for (int y = PlaygroundChunkGenerator.POOL_FLOOR_Y + 2; y <= PlaygroundChunkGenerator.POOL_SURFACE_Y; y++) {
                BlockPos cand = new BlockPos(tx, y, tz);
                if (ModFluids.isPlasticBalls(level.getFluidState(cand))
                        && ModFluids.isPlasticBalls(level.getFluidState(cand.below()))) {
                    return cand;
                }
            }
        }
        return null;
    }

    private static void tickBrickWorldDimension(MinecraftServer server) {
        if (!UnderWorldConfigHolder.isLoverGamesEnabled() || server.getTickCount() % 120 != 0) {
            return;
        }
        ServerLevel brickWorld = server.getLevel(ModDimensions.THE_OTHER_BRICK_WORLD);
        if (brickWorld == null || brickWorld.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(brickWorld.players())) {
            if (player.isCreative() || player.isSpectator() || !player.isAlive() || isSpawnProtected(player)) {
                continue;
            }
            AABB nearby = AABB.ofSize(player.position(), 96.0D, 48.0D, 96.0D);
            int existing = brickWorld.getEntitiesOfClass(LoverGamesEntity.class, nearby).size();
            if (existing == 0 && brickWorld.getRandom().nextDouble() < UnderWorldConfigHolder.getLoverGamesSpawnChance()) {
                triggerLoverGamesEncounter(brickWorld, player);
            }
        }
    }

    private static void tickSkyCityDimension(MinecraftServer server) {
        ServerLevel skyCity = server.getLevel(ModDimensions.SKY_CITY);
        if (skyCity == null || skyCity.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(skyCity.players())) {
            // Falling below the sky islands sends players to Old City
            if (!player.isSpectator() && player.isAlive() && !player.isOnPortalCooldown() && player.getY() < 24.0D) {
                player.setPortalCooldown(100);
                player.fallDistance = 0.0F;
                ModDimensions.sendToOldCity(player);
                continue;
            }
            if (server.getTickCount() % 60 == 0 && player.isAlive()) {
                AABB nearby = AABB.ofSize(player.position(), 88.0D, 64.0D, 88.0D);
                int count = skyCity.getEntitiesOfClass(HumansEntity.class, nearby).size();
                if (count < 8) {
                    triggerHumansEncounter(skyCity, player);
                }
                ensureSkyCityOffice(skyCity);
            }
        }
    }

    /** Makes sure the cobblestone office & its blue-screen portal always exist on spawn island. */
    public static void ensureSkyCityOffice(ServerLevel skyCity) {
        BlockPos screen = SkyCityChunkGenerator.officeScreenPos();
        skyCity.getChunkAt(screen);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos p = screen.offset(dx, dy, 0);
                if (skyCity.getBlockState(p).isAir()) {
                    skyCity.setBlock(p, ModBlocks.OFFICE_PORTAL.get().defaultBlockState(), 3);
                }
            }
        }
        BlockPos floor = screen.below(2);
        if (skyCity.getBlockState(floor).isAir()) {
            skyCity.setBlock(floor, Blocks.OAK_PLANKS.defaultBlockState(), 3);
        }
    }

    private static void tickOldCityDimension(MinecraftServer server) {
        ServerLevel oldCity = server.getLevel(ModDimensions.OLD_CITY);
        if (oldCity == null || oldCity.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(oldCity.players())) {
            // Keep fire-starting items confiscated while inside the wool city
            if (server.getTickCount() % 40 == 0) {
                OldCityFireGuard.confiscateIgnitingItems(player);
                BlockPos pp = player.blockPosition();
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        for (int dy = -2; dy <= 3; dy++) {
                            BlockPos check = pp.offset(dx, dy, dz);
                            if (oldCity.getBlockState(check).is(Blocks.FIRE) || oldCity.getBlockState(check).is(Blocks.SOUL_FIRE)) {
                                oldCity.setBlock(check, Blocks.AIR.defaultBlockState(), 3);
                            }
                        }
                    }
                }
            }
            if (server.getTickCount() % 100 == 0 && !player.isCreative() && !player.isSpectator() && player.isAlive() && !isSpawnProtected(player)) {
                AABB nearby = AABB.ofSize(player.position(), 110.0D, 48.0D, 110.0D);
                int worms = oldCity.getEntitiesOfClass(WoolSandwormEntity.class, nearby).size();
                if (worms < 2 && oldCity.getRandom().nextFloat() < 0.65F) {
                    triggerWoolSandwormEncounter(oldCity, player);
                }
            }
        }
    }

    private static void tickUnderVoidDimension(MinecraftServer server) {
        ServerLevel underVoid = server.getLevel(ModDimensions.UNDER_VOID);
        if (underVoid == null) {
            return;
        }

        // Tick down rapidly disappearing entities inside Under Void
        Iterator<Map.Entry<UUID, Integer>> it = UNDER_VOID_MOB_TTL.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            int nextTtl = entry.getValue() - 1;
            Entity ent = underVoid.getEntity(entry.getKey());
            if (ent == null || !ent.isAlive() || nextTtl <= 0) {
                if (ent != null && ent.isAlive()) {
                    underVoid.sendParticles(ParticleTypes.LARGE_SMOKE, ent.getX(), ent.getY() + 1.0D, ent.getZ(),
                            6, 0.4D, 0.5D, 0.4D, 0.02D);
                    ent.discard();
                }
                it.remove();
            } else {
                entry.setValue(nextTtl);
            }
        }

        if (underVoid.players().isEmpty()) {
            return;
        }

        // Visual beacon particles around center cross (0, 65..70, 0)
        if (server.getTickCount() % 10 == 0) {
            underVoid.sendParticles(ParticleTypes.END_ROD, 0.5D, UnderVoidChunkGenerator.FLOOR_Y + 3.5D, 0.5D,
                    6, 1.4D, 2.0D, 1.4D, 0.01D);
        }

        for (ServerPlayer player : List.copyOf(underVoid.players())) {
            player.fallDistance = 0.0F;
            UUID pid = player.getUUID();

            // 1. Center cross extraction check: stand near (0, y, 0) for 30 seconds (600 ticks)
            double dx = player.getX() - 0.5D;
            double dz = player.getZ() - 0.5D;
            if ((dx * dx + dz * dz) <= 4.5D * 4.5D && player.getY() >= 63.0D && player.getY() <= 76.0D) {
                int hold = UNDER_VOID_CROSS_TICKS.getOrDefault(pid, 0) + 1;
                if (hold >= 600) {
                    UNDER_VOID_CROSS_TICKS.remove(pid);
                    ModDimensions.returnToOverworldFromNewDim(player, "message.under_world.under_void_escape");
                    continue;
                } else {
                    UNDER_VOID_CROSS_TICKS.put(pid, hold);
                    if (hold % 20 == 1 || hold % 20 == 0) {
                        int secLeft = Math.max(1, (600 - hold + 19) / 20);
                        player.displayClientMessage(
                                Component.translatable("message.under_world.under_void_cross_timer", secLeft)
                                        .withStyle(ChatFormatting.WHITE),
                                true
                        );
                    }
                }
            } else {
                UNDER_VOID_CROSS_TICKS.remove(pid);
            }

            // 2. Rapidly spawn and quickly vanish all Under World entities around the player
            if (server.getTickCount() % 12 == 0 && player.isAlive() && !player.isSpectator()) {
                AABB nearby = AABB.ofSize(player.position(), 56.0D, 24.0D, 56.0D);
                int activeModMobs = underVoid.getEntities(player, nearby, UnderWorldEventDirector::isUnderWorldEntity).size();
                if (activeModMobs < 10) {
                    spawnTransientUnderVoidMob(underVoid, player);
                }
            }
        }
    }

    private static void tickPipesDreamsDimension(MinecraftServer server) {
        ServerLevel pipesLevel = server.getLevel(ModDimensions.THE_PIPES_DREAMS);
        if (pipesLevel == null || pipesLevel.players().isEmpty()) {
            return;
        }
        long now = pipesLevel.getGameTime();
        for (ServerPlayer player : List.copyOf(pipesLevel.players())) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            // Falling off the pipes warps to either Sky City or The Fun World
            if (!player.isOnPortalCooldown() && player.getY() < 14.0D) {
                PIPE_MASTER_COUNTDOWNS.remove(player.getUUID());
                player.setPortalCooldown(100);
                player.fallDistance = 0.0F;
                if (pipesLevel.getRandom().nextBoolean()) {
                    ModDimensions.sendToSkyCity(player);
                } else {
                    ModDimensions.sendToFunWorld(player);
                }
                continue;
            }
            if (player.isCreative() || isSpawnProtected(player)) {
                continue;
            }

            UUID pid = player.getUUID();
            AABB box = AABB.ofSize(player.position(), 128.0D, 128.0D, 128.0D);
            boolean hasBoss = !pipesLevel.getEntitiesOfClass(PipeMasterEntity.class, box).isEmpty();
            if (hasBoss) {
                PIPE_MASTER_COUNTDOWNS.remove(pid);
                continue;
            }

            Integer rem = PIPE_MASTER_COUNTDOWNS.get(pid);
            if (rem == null) {
                long cdUntil = PIPE_MASTER_COOLDOWN_UNTIL.getOrDefault(pid, 0L);
                if (now >= cdUntil && server.getTickCount() % 40 == 0 && pipesLevel.getRandom().nextFloat() < 0.45F) {
                    startPipeMasterCountdown(player);
                }
            } else {
                rem--;
                if (rem <= 0) {
                    PIPE_MASTER_COUNTDOWNS.remove(pid);
                    PIPE_MASTER_COOLDOWN_UNTIL.put(pid, now + 2400L);
                    spawnPipeMasterChaser(pipesLevel, player);
                } else {
                    PIPE_MASTER_COUNTDOWNS.put(pid, rem);
                    if (rem % 20 == 0) {
                        int sec = rem / 20;
                        player.displayClientMessage(
                                Component.literal("<pipe_master_200> " + sec + "...").withStyle(ChatFormatting.BLUE),
                                false
                        );
                        pipesLevel.playSound(null, player.blockPosition(), ModSounds.PIPE_MASTER_WARN.get(),
                                SoundSource.HOSTILE, 0.9F, 1.0F + (10 - sec) * 0.04F);
                    }
                }
            }
        }
    }

    public static void startPipeMasterCountdown(ServerPlayer player) {
        PIPE_MASTER_COUNTDOWNS.put(player.getUUID(), 200);
        player.displayClientMessage(
                Component.literal("<pipe_master_200> ").withStyle(ChatFormatting.BLUE)
                        .append(Component.translatable("message.under_world.pipe_master.warn_10s").withStyle(ChatFormatting.BLUE)),
                false
        );
        player.serverLevel().playSound(null, player.blockPosition(), ModSounds.PIPE_MASTER_WARN.get(),
                SoundSource.HOSTILE, 1.35F, 0.92F);
    }

    @Nullable
    public static PipeMasterEntity spawnPipeMasterChaser(ServerLevel level, ServerPlayer player) {
        BlockPos spawnPos = findPipeSpawnSpotAround(level, player);
        if (spawnPos == null) {
            spawnPos = player.blockPosition().offset(12, 1, 0);
        }
        PipeMasterEntity boss = ModEntities.PIPE_MASTER_200.get().create(level);
        if (boss == null) {
            return null;
        }
        boss.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        boss.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
        boss.setTarget(player);
        level.addFreshEntity(boss);

        player.displayClientMessage(
                Component.literal("<pipe_master_200> ").withStyle(ChatFormatting.RED)
                        .append(Component.translatable("message.under_world.pipe_master.arrived").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)),
                false
        );
        level.playSound(null, spawnPos, ModSounds.PIPE_MASTER_WARN.get(), SoundSource.HOSTILE, 2.0F, 0.75F);
        return boss;
    }

    @Nullable
    private static BlockPos findPipeSpawnSpotAround(ServerLevel level, ServerPlayer player) {
        RandomSource rng = level.getRandom();
        for (int attempt = 0; attempt < 48; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 10.0D + rng.nextDouble() * 14.0D;
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            int baseY = Mth.clamp(player.getBlockY(), 28, 160);
            for (int dy = -6; dy <= 10; dy++) {
                BlockPos p = new BlockPos(tx, baseY + dy, tz);
                if (!level.getBlockState(p.below()).isAir()
                        && level.getBlockState(p).isAir()
                        && level.getBlockState(p.above()).isAir()
                        && level.getBlockState(p.above(2)).isAir()) {
                    return p;
                }
            }
        }
        return null;
    }

    private static void tickHallDimension(MinecraftServer server) {
        ServerLevel hall = server.getLevel(ModDimensions.THE_HALL);
        if (hall == null) {
            return;
        }
        // Keep The Hall completely devoid of all entities
        List<Entity> hallRemove = new ArrayList<>();
        for (Entity ent : hall.getAllEntities()) {
            // The Hall strips everything, but a pet who followed his owner in is not "everything"
            if (!(ent instanceof ServerPlayer) && ent instanceof LivingEntity && !isPet(ent)) {
                hallRemove.add(ent);
            }
        }
        for (Entity ent : hallRemove) {
            ent.discard();
        }
        if (hall.players().isEmpty()) {
            return;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        for (ServerPlayer player : List.copyOf(hall.players())) {
            player.fallDistance = 0.0F;
            player.getFoodData().setFoodLevel(20);
            if (player.getY() < 40.0D) {
                player.teleportTo(hall, player.getX(), 65.0D, 0.5D, player.getYRot(), player.getXRot());
            }
            int remaining = data.getHallReturnTimer(player.getUUID());
            if (remaining <= 0) {
                remaining = 1200;
                data.setHallReturnTimer(player.getUUID(), remaining);
            }
            remaining--;
            if (remaining <= 0) {
                ModDimensions.returnFromHallToBed(player);
            } else {
                data.setHallReturnTimer(player.getUUID(), remaining);
                if (server.getTickCount() % 20 == 0) {
                    int secLeft = (remaining + 19) / 20;
                    player.displayClientMessage(
                            Component.translatable("message.under_world.hall_timer", secLeft).withStyle(ChatFormatting.WHITE),
                            true
                    );
                }
            }
        }
    }

    private static void tickBetaAiDimension(MinecraftServer server) {
        ServerLevel betaAi = server.getLevel(ModDimensions.BETA_AI);
        if (betaAi == null || betaAi.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(betaAi.players())) {
            if (!player.isAlive() || player.isSpectator()) continue;
            if (server.getTickCount() % 60 == 0) {
                AABB nearby = AABB.ofSize(player.position(), 80.0D, 64.0D, 80.0D);
                int count = betaAi.getEntitiesOfClass(OlderModelEntity.class, nearby).size();
                if (count < 3) {
                    triggerOlderModelEncounter(betaAi, player);
                }
            }
        }
    }

    @Nullable
    public static OlderModelEntity triggerOlderModelEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 12, 24, false);
        if (pos == null) {
            pos = new BlockPos(player.getBlockX() + 14, com.underworld.mod.world.dimension.BetaAiChunkGenerator.FLOOR_Y + 1, player.getBlockZ());
        }
        OlderModelEntity model = ModEntities.THE_OLDER_MODELS.get().create(level);
        if (model == null) {
            return null;
        }
        model.moveTo(pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        model.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(model);
        return model;
    }

    public static ItemStack createVoidProjectBook() {
        return StructureBuildUtil.createLoreBook("void_project", "the void project", "VUI Archive", 4);
    }

    public static boolean triggerVoidProjectBookEvent(MinecraftServer server, ServerPlayer player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        data.markVoidProjectBook(player.getUUID());
        ItemStack book = createVoidProjectBook();
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        player.serverLevel().playSound(null, player.blockPosition(), ModSounds.VUI_BOOK_APPEAR.get(),
                SoundSource.AMBIENT, 1.3F, 0.92F);
        player.displayClientMessage(
                Component.translatable("message.under_world.void_project_book_received")
                        .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD),
                false
        );
        return true;
    }

    private static void spawnTransientUnderVoidMob(ServerLevel level, ServerPlayer player) {
        RandomSource rng = level.getRandom();
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 7.0D + rng.nextDouble() * 16.0D;
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            if (UnderVoidChunkGenerator.isPillarColumn(tx, tz)) continue;

            EntityType<?>[] pool = {
                    ModEntities.FRIEND.get(),
                    ModEntities.HANDS.get(),
                    ModEntities.TREE_MIMIC.get(),
                    ModEntities.EYES_OF_FUN.get(),
                    ModEntities.SMILE.get(),
                    ModEntities.CLOCK.get(),
                    ModEntities.THE_MIMIC.get(),
                    ModEntities.DEMON_FISH.get(),
                    ModEntities.THE_BALL.get(),
                    ModEntities.LIVING_PYLON.get(),
                    ModEntities.WIND_TURBINE_STALKER.get(),
                    ModEntities.THE_DOT_COM.get(),
                    ModEntities.HUMANS.get(),
                    ModEntities.WOOL_SANDWORM.get()
            };
            EntityType<?> chosen = pool[rng.nextInt(pool.length)];
            Entity ent = chosen.create(level);
            if (ent instanceof Mob mob) {
                BlockPos pos = new BlockPos(tx, UnderVoidChunkGenerator.FLOOR_Y + 1, tz);
                float yaw = (float) (Mth.atan2(player.getZ() - (tz + 0.5D), player.getX() - (tx + 0.5D)) * (180.0D / Math.PI)) - 90.0F;
                mob.moveTo(tx + 0.5D, UnderVoidChunkGenerator.FLOOR_Y + 1.0D, tz + 0.5D, yaw, 0.0F);
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
                level.addFreshEntity(mob);
                UNDER_VOID_MOB_TTL.put(mob.getUUID(), 18 + rng.nextInt(26));
                return;
            }
        }
    }

    private static void tickFreedomDimension(MinecraftServer server) {
        if (server.getTickCount() % 60 != 0) {
            return;
        }
        ServerLevel freedom = server.getLevel(ModDimensions.THE_FREEDOM);
        if (freedom == null || freedom.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(freedom.players())) {
            if (!player.isAlive() || player.isSpectator()) continue;
            AABB box = AABB.ofSize(player.position(), 220.0D, 256.0D, 220.0D);
            List<TheSkyEntity> skies = freedom.getEntitiesOfClass(TheSkyEntity.class, box);
            if (skies.isEmpty()) {
                double ang = freedom.getRandom().nextDouble() * Math.PI * 2.0D;
                double dist = 48.0D + freedom.getRandom().nextDouble() * 34.0D;
                int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
                int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
                TheSkyEntity sky = ModEntities.THE_SKY.get().create(freedom);
                if (sky != null) {
                    sky.moveTo(tx + 0.5D, FreedomChunkGenerator.FLOOR_Y + 1.0D, tz + 0.5D, 0.0F, 0.0F);
                    sky.finalizeSpawn(freedom, freedom.getCurrentDifficultyAt(new BlockPos(tx, FreedomChunkGenerator.FLOOR_Y + 1, tz)),
                            MobSpawnType.EVENT, null, null);
                    freedom.addFreshEntity(sky);
                }
            }
        }
    }

    private static void tickXpDimension(MinecraftServer server) {
        if (server.getTickCount() % 5 != 0) {
            return;
        }
        ServerLevel xpLevel = server.getLevel(ModDimensions.THE_XP);
        if (xpLevel == null || xpLevel.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(xpLevel.players())) {
            BlockPos pPos = player.blockPosition();
            boolean corruptedAny = false;
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    for (int dy = 0; dy <= 7; dy++) {
                        BlockPos check = pPos.offset(dx, dy, dz);
                        if (xpLevel.getBlockState(check).is(ModBlocks.XP_ICON_BLOCK.get())) {
                            corruptedAny = true;
                            xpLevel.setBlock(check, Blocks.AIR.defaultBlockState(), 3);
                            FallingBlockEntity falling = FallingBlockEntity.fall(
                                    xpLevel, check, ModBlocks.XP_ICON_FALLEN.get().defaultBlockState());
                            falling.dropItem = false;
                        }
                    }
                }
            }
            if (corruptedAny) {
                xpLevel.playSound(null, pPos, ModSounds.XP_ERROR.get(), SoundSource.BLOCKS, 1.4F, 0.85F);
            }
        }
    }

    private static void tickBrowserDimension(MinecraftServer server) {
        ServerLevel browser = server.getLevel(ModDimensions.THE_BROWSER);
        if (browser == null || browser.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(browser.players())) {
            String url = BrowserChunkGenerator.getSiteUrl(player.getBlockX(), player.getBlockZ());
            player.displayClientMessage(Component.literal("[Chrome] " + url).withStyle(
                    "http://the-MinECRaT-fREe-downladn.com/".equals(url) ? ChatFormatting.RED : ChatFormatting.AQUA), true);
            // Auto-trigger download trap if standing very close to DOWNLOAD button
            BlockPos pp = player.blockPosition();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        BlockPos scan = pp.offset(dx, dy, dz);
                        if (browser.getBlockState(scan).is(ModBlocks.DOWNLOAD_BUTTON_BLOCK.get())) {
                            BrowserChunkGenerator.activateDownloadTrap(browser, scan, player);
                            triggerDotComTrap(browser, scan, player);
                            return;
                        }
                    }
                }
            }
        }
    }

    /**
     * Falling off the teleporter staircase lands you in your own bed.
     *
     * <p>There is no floor under those stairs, so the check is simply "are you in the
     * teleporter and below the first landing".
     */
    /**
     * The Sky House has no exit block: you break a window and jump out of it.
     *
     * <p>Stepping off the carpet into open air is the exit, so the check is "in the Sky House
     * and below the floor".
     */
    private static void tickSkyHouseFalls(MinecraftServer server) {
        ServerLevel skyHouse = server.getLevel(ModDimensions.SKY_HOUSE);
        if (skyHouse == null || skyHouse.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(skyHouse.players())) {
            if (player.isSpectator() || !player.isAlive() || player.isOnPortalCooldown()) {
                continue;
            }
            // Out through the roof: the framed window at the top of the stairs is the exit the
            // player is told about, so falling from above the ceiling counts as breaking it.
            if (player.getY() > com.underworld.mod.world.dimension.SkyHouseChunkGenerator.CEILING_Y + 0.5D) {
                player.setPortalCooldown(120);
                UUID throughWindow = player.getUUID();
                schedule(1, () -> {
                    ServerPlayer p = server.getPlayerList().getPlayer(throughWindow);
                    if (p != null && p.isAlive()) {
                        ModDimensions.fallOutOfSkyHouse(p);
                    }
                });
                continue;
            }
            if (player.getY() > com.underworld.mod.world.dimension.SkyHouseChunkGenerator.FLOOR_Y - 0.6D) {
                continue;
            }
            player.setPortalCooldown(120);
            UUID id = player.getUUID();
            schedule(1, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null && p.isAlive()) {
                    ModDimensions.fallOutOfSkyHouse(p);
                }
            });
        }
    }

    private static void tickTeleporterFalls(MinecraftServer server) {
        ServerLevel teleporter = server.getLevel(ModDimensions.TELEPORTER);
        if (teleporter == null || teleporter.players().isEmpty()) {
            return;
        }
        for (ServerPlayer player : List.copyOf(teleporter.players())) {
            if (player.isSpectator() || !player.isAlive() || player.isOnPortalCooldown()) {
                continue;
            }
            if (player.getY() > com.underworld.mod.world.dimension.TeleporterStairsChunkGenerator.BASE_Y) {
                continue;
            }
            player.setPortalCooldown(120);
            player.level().playSound(null, player.blockPosition(), ModSounds.STAIRS_WARP.get(),
                    SoundSource.AMBIENT, 1.1F, 1.0F);
            UUID id = player.getUUID();
            schedule(2, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null && p.isAlive()) {
                    ModDimensions.wakeUpInOwnBed(p);
                }
            });
        }
    }

    private static void processScheduledActions() {
        List<Runnable> ready = new ArrayList<>();
        synchronized (SCHEDULED_ACTIONS) {
            Iterator<ScheduledAction> it = SCHEDULED_ACTIONS.iterator();
            while (it.hasNext()) {
                ScheduledAction action = it.next();
                action.ticksRemaining--;
                if (action.ticksRemaining <= 0) {
                    ready.add(action.action);
                    it.remove();
                }
            }
        }
        for (Runnable r : ready) {
            r.run();
        }
    }

    private static void processPendingKicks(MinecraftServer server) {
        List<PendingKick> due = new ArrayList<>();
        synchronized (PENDING_KICKS) {
            Iterator<PendingKick> it = PENDING_KICKS.iterator();
            while (it.hasNext()) {
                PendingKick kick = it.next();
                kick.ticksRemaining--;
                if (kick.ticksRemaining <= 0) {
                    due.add(kick);
                    it.remove();
                }
            }
        }
        for (PendingKick kick : due) {
            ServerPlayer player = server.getPlayerList().getPlayer(kick.playerUuid);
            if (player != null) {
                player.connection.disconnect(kick.reason);
            }
        }
    }

    public static boolean triggerFriendJoinEvent(MinecraftServer server, ServerLevel level, @Nullable ServerPlayer nearPlayer) {
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        data.setFriendHasJoined(true);
        data.setFriendInTabList(true);

        String friendName = UnderWorldConfigHolder.getFriendDisplayName();
        NetworkHandler.syncFriendTabToAll(true, friendName);

        if (UnderWorldConfigHolder.get().friend.friendJoinBroadcast.get()) {
            Component joinMessage = Component.translatable("multiplayer.player.joined", friendName)
                    .withStyle(ChatFormatting.YELLOW);
            server.getPlayerList().broadcastSystemMessage(joinMessage, false);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.playNotifySound(SoundEvents.AMBIENT_CAVE.get(), SoundSource.AMBIENT, 1.3F, 0.8F);
            }
        }

        if (!hasFriendInServer(server, data)) {
            ServerPlayer anchor = nearPlayer != null ? nearPlayer : pickAnyPlayer(level);
            if (anchor != null) {
                spawnFriendNear(level, anchor, data);
            }
        }

        return true;
    }

    private static void spawnFriendNear(ServerLevel level, ServerPlayer anchor, UnderWorldSavedData data) {
        BlockPos pos = findSpawnPosAroundPlayer(level, anchor,
                UnderWorldConfigHolder.getSpawnMinDistance(),
                UnderWorldConfigHolder.getSpawnMaxDistance(),
                true);
        if (pos == null) {
            pos = anchor.blockPosition().offset(18, 0, 0);
        }
        FriendEntity friend = ModEntities.FRIEND.get().create(level);
        if (friend != null) {
            friend.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    level.getRandom().nextFloat() * 360.0F, 0.0F);
            friend.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            level.addFreshEntity(friend);
            data.setFriendEntityUuid(friend.getUUID());
        }
    }

    public static String triggerFriendAmbientChat(MinecraftServer server) {
        String[] pool = AMBIENT_FRIEND_MESSAGES;
        String text = pool[server.overworld().getRandom().nextInt(pool.length)];
        broadcastFriendChat(server, text);
        return text;
    }

    public static void broadcastFriendChat(MinecraftServer server, String text) {
        String friendName = UnderWorldConfigHolder.getFriendDisplayName();
        Component msg = Component.literal("<" + friendName + "> " + text);
        server.getPlayerList().broadcastSystemMessage(msg, false);
    }

    @Nullable
    public static HandsEntity triggerHandsEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player,
                UnderWorldConfigHolder.getSpawnMinDistance(),
                UnderWorldConfigHolder.getSpawnMaxDistance(),
                true);
        if (pos == null) {
            return null;
        }
        HandsEntity hands = ModEntities.HANDS.get().create(level);
        if (hands == null) {
            return null;
        }
        hands.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        hands.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        if (!hands.isDisguised()) {
            hands.setTarget(player);
        }
        level.addFreshEntity(hands);
        return hands;
    }

    @Nullable
    public static HandsEntity triggerHandsMimicEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 10, 18, true);
        if (pos == null) {
            return null;
        }
        HandsEntity hands = ModEntities.HANDS.get().create(level);
        if (hands == null) {
            return null;
        }
        hands.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        hands.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        hands.disguiseRandomly();
        level.addFreshEntity(hands);
        return hands;
    }

    @Nullable
    public static TheCubeEntity triggerTheCubeEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 18, 30, true);
        if (pos == null) {
            return null;
        }
        TheCubeEntity cube = ModEntities.THE_CUBE.get().create(level);
        if (cube == null) {
            return null;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        cube.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        cube.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(cube);
        return cube;
    }

    @Nullable
    public static LoverGamesEntity triggerLoverGamesEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 22, 34, false);
        if (pos == null) {
            return null;
        }
        LoverGamesEntity lover = ModEntities.LOVER_GAMES.get().create(level);
        if (lover == null) {
            return null;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        lover.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        lover.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(lover);
        return lover;
    }

    @Nullable
    public static TheInfectedEntity triggerTheInfectedEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findAheadSurfacePos(level, player, 12, 22);
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 12, 24, false);
        }
        if (pos == null) {
            return null;
        }
        TheInfectedEntity infected = ModEntities.THE_INFECTED.get().create(level);
        if (infected == null) {
            return null;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        infected.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        infected.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(infected);
        return infected;
    }

    @Nullable
    public static CaveGiantSpiderEntity triggerCaveGiantSpiderEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 9, 20, true);
        if (pos == null) {
            return null;
        }
        CaveGiantSpiderEntity spider = ModEntities.CAVE_GIANT_SPIDER.get().create(level);
        if (spider == null) {
            return null;
        }
        spider.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        spider.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(spider);
        return spider;
    }

    @Nullable
    private static BlockPos findAheadSurfacePos(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        double baseYaw = Math.toRadians(player.getYRot());
        double[] angleOffsets = {0.0D, 0.35D, -0.35D, 0.75D, -0.75D};
        for (int dist = minDist; dist <= maxDist; dist += 3) {
            for (double off : angleOffsets) {
                double ang = baseYaw + off;
                int tx = Mth.floor(player.getX() - Math.sin(ang) * dist);
                int tz = Mth.floor(player.getZ() + Math.cos(ang) * dist);
                int hy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
                if (hy > level.getMinBuildHeight() + 2 && hy < level.getMaxBuildHeight() - 3) {
                    BlockPos cand = new BlockPos(tx, hy, tz);
                    if (level.getBlockState(cand).isAir() && level.getBlockState(cand.above()).isAir()
                            && level.getFluidState(cand.below()).isEmpty()) {
                        return cand;
                    }
                }
            }
        }
        return null;
    }

    @Nullable
    public static TreeMimicEntity triggerTreeEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player,
                UnderWorldConfigHolder.getSpawnMinDistance(),
                UnderWorldConfigHolder.getSpawnMaxDistance(),
                false);
        if (pos == null) {
            return null;
        }
        TreeMimicEntity tree = ModEntities.TREE_MIMIC.get().create(level);
        if (tree == null) {
            return null;
        }
        tree.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        tree.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(tree);
        level.playSound(null, pos, SoundEvents.AMBIENT_CAVE.get(), SoundSource.AMBIENT, 1.4F, 0.85F);
        return tree;
    }

    @Nullable
    public static TheSkyEntity triggerTheSkyEncounter(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, minDist, maxDist, false);
        if (pos == null) {
            return null;
        }
        TheSkyEntity sky = ModEntities.THE_SKY.get().create(level);
        if (sky == null) {
            return null;
        }
        sky.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        sky.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(sky);
        return sky;
    }

    @Nullable
    public static EyesOfFunEntity triggerEyesOfFunEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 18, 30, false);
        if (pos == null) {
            return null;
        }
        EyesOfFunEntity eyes = ModEntities.EYES_OF_FUN.get().create(level);
        if (eyes == null) {
            return null;
        }
        eyes.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        eyes.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        eyes.setTarget(player);
        level.addFreshEntity(eyes);
        level.playSound(null, pos, ModSounds.EYES_OF_FUN_SPOT.get(), SoundSource.HOSTILE, 0.9F, 0.95F);
        return eyes;
    }

    @Nullable
    public static SmileEntity triggerSmileEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findMazeCorridorSpotAround(level, player, 24, 38);
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 20, 32, true);
        }
        if (pos == null) {
            return null;
        }
        SmileEntity smile = ModEntities.SMILE.get().create(level);
        if (smile == null) {
            return null;
        }
        smile.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        smile.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        smile.setTarget(player);
        level.addFreshEntity(smile);
        level.playSound(null, pos, ModSounds.SMILE_ROAR.get(), SoundSource.HOSTILE, 2.0F, 0.9F);
        return smile;
    }

    @Nullable
    public static TheTruthEntity triggerTheTruthEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos spawnPos = findAheadSpawnPos(level, player);
        if (spawnPos == null) {
            return null;
        }
        TheTruthEntity truth = ModEntities.THE_TRUTH.get().create(level);
        if (truth == null) {
            return null;
        }
        double dx = player.getX() - (spawnPos.getX() + 0.5D);
        double dz = player.getZ() - (spawnPos.getZ() + 0.5D);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        truth.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, yaw, 0.0F);
        truth.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
        truth.setChasedPlayer(player);
        level.addFreshEntity(truth);
        return truth;
    }

    @Nullable
    public static ClockEntity triggerClockEncounter(ServerLevel level, ServerPlayer player, boolean timeVariant) {
        BlockPos pos;
        if (ModDimensions.isTime(level)) {
            double ang = level.getRandom().nextDouble() * Math.PI * 2.0D;
            int tx = Mth.floor(player.getX() + Math.cos(ang) * 26.0D);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * 26.0D);
            pos = TimeChunkGenerator.findNearestSafeDiscPos(tx, tz);
        } else {
            pos = findSpawnPosAroundPlayer(level, player,
                    UnderWorldConfigHolder.getSpawnMinDistance(),
                    UnderWorldConfigHolder.getSpawnMaxDistance(),
                    false);
        }
        if (pos == null) {
            return null;
        }
        ClockEntity clock = ModEntities.CLOCK.get().create(level);
        if (clock == null) {
            return null;
        }
        clock.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        clock.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        clock.setTimeVariant(timeVariant || ModDimensions.isTime(level));
        level.addFreshEntity(clock);
        return clock;
    }

    @Nullable
    public static TheMimicEntity triggerTheMimicEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 18, 34, false);
        if (pos == null) {
            return null;
        }
        TheMimicEntity mimic = ModEntities.THE_MIMIC.get().create(level);
        if (mimic == null) {
            return null;
        }
        mimic.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        mimic.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(mimic);
        return mimic;
    }

    @Nullable
    public static DemonFishEntity triggerDemonFishEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findWaterSpawnPosAroundPlayer(level, player, 10, 24);
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 10, 22, false);
        }
        if (pos == null) {
            return null;
        }
        DemonFishEntity fish = ModEntities.DEMON_FISH.get().create(level);
        if (fish == null) {
            return null;
        }
        fish.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        fish.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        fish.setTarget(player);
        level.addFreshEntity(fish);
        level.playSound(null, pos, ModSounds.DEMON_FISH_AMBUSH.get(), SoundSource.HOSTILE, 1.5F, 0.85F);
        return fish;
    }

    @Nullable
    public static TheBallEntity triggerTheBallEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 16, 30, false);
        if (pos == null) {
            return null;
        }
        TheBallEntity ball = ModEntities.THE_BALL.get().create(level);
        if (ball == null) {
            return null;
        }
        ball.moveTo(pos.getX() + 0.5D, pos.getY() + 1.8D, pos.getZ() + 0.5D, 0.0F, 0.0F);
        ball.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(ball);
        level.playSound(null, pos, ModSounds.THE_BALL_HUM.get(), SoundSource.AMBIENT, 1.3F, 0.85F);
        return ball;
    }

    @Nullable
    public static HumansEntity triggerHumansEncounter(ServerLevel level, ServerPlayer player) {
        RandomSource rng = level.getRandom();
        BlockPos pos = null;
        if (ModDimensions.isSkyCity(level)) {
            for (int attempt = 0; attempt < 28; attempt++) {
                double ang = rng.nextDouble() * Math.PI * 2.0D;
                double dist = 8.0D + rng.nextDouble() * 34.0D;
                int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
                int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
                int topY = SkyCityChunkGenerator.getIslandTopY(tx, tz);
                if (topY >= 0) {
                    BlockPos cand = new BlockPos(tx, topY + 1, tz);
                    if (level.getBlockState(cand).isAir() && level.getBlockState(cand.above()).isAir()) {
                        pos = cand;
                        break;
                    }
                }
            }
        }
        if (pos == null) {
            pos = findSpawnPosAroundPlayer(level, player, 10, 26, false);
        }
        if (pos == null) {
            return null;
        }
        HumansEntity human = ModEntities.HUMANS.get().create(level);
        if (human == null) {
            return null;
        }
        human.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, rng.nextFloat() * 360.0F, 0.0F);
        human.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(human);
        return human;
    }

    @Nullable
    public static WoolSandwormEntity triggerWoolSandwormEncounter(ServerLevel level, ServerPlayer player) {
        RandomSource rng = level.getRandom();
        double ang = rng.nextDouble() * Math.PI * 2.0D;
        double dist = 16.0D + rng.nextDouble() * 18.0D;
        int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
        int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
        int groundY = ModDimensions.isOldCity(level)
                ? OldCityChunkGenerator.FLOOR_Y + 1
                : level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        BlockPos pos = new BlockPos(tx, groundY, tz);

        WoolSandwormEntity worm = ModEntities.WOOL_SANDWORM.get().create(level);
        if (worm == null) {
            return null;
        }
        worm.moveTo(pos.getX() + 0.5D, groundY - 3.6D, pos.getZ() + 0.5D, rng.nextFloat() * 360.0F, 0.0F);
        worm.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(worm);
        return worm;
    }

    @Nullable
    public static LivingPylonEntity triggerLivingPylonEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 22, 38, false);
        if (pos == null) {
            return null;
        }
        LivingPylonEntity pylon = ModEntities.LIVING_PYLON.get().create(level);
        if (pylon == null) {
            return null;
        }
        pylon.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        pylon.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        pylon.setAutoDespawnAtDay(ModDimensions.isPlains(level));
        level.addFreshEntity(pylon);
        level.playSound(null, pos, ModSounds.PYLON_HUM.get(), SoundSource.HOSTILE, 1.8F, 0.8F);
        return pylon;
    }

    @Nullable
    public static WindTurbineStalkerEntity triggerWindTurbineEncounter(ServerLevel level, ServerPlayer player, boolean awakenImmediately) {
        double ang = level.getRandom().nextDouble() * Math.PI * 2.0D;
        double dist = 24.0D + level.getRandom().nextDouble() * 18.0D;
        int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
        int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
        double spawnY = ModDimensions.isWindOcean(level) ? WindOceanChunkGenerator.SEA_LEVEL - 3.0D : player.getY();
        BlockPos pos = new BlockPos(tx, Mth.floor(spawnY), tz);

        WindTurbineStalkerEntity stalker = ModEntities.WIND_TURBINE_STALKER.get().create(level);
        if (stalker == null) {
            return null;
        }
        stalker.moveTo(pos.getX() + 0.5D, spawnY, pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        stalker.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        if (awakenImmediately) {
            stalker.setAwakened(true);
        }
        level.addFreshEntity(stalker);
        return stalker;
    }

    @Nullable
    public static TheDotComEntity triggerDotComEncounter(ServerLevel level, ServerPlayer player) {
        BlockPos pos = findSpawnPosAroundPlayer(level, player, 16, 26, false);
        if (pos == null) {
            pos = player.blockPosition().offset(12, 0, 0);
        }
        TheDotComEntity dotCom = ModEntities.THE_DOT_COM.get().create(level);
        if (dotCom == null) {
            return null;
        }
        dotCom.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        dotCom.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        dotCom.setTarget(player);
        level.addFreshEntity(dotCom);
        level.playSound(null, pos, ModSounds.DOT_COM_ROAR.get(), SoundSource.HOSTILE, 2.0F, 0.9F);
        return dotCom;
    }

    public static void triggerDotComTrap(ServerLevel level, BlockPos downloadPos, ServerPlayer player) {
        AABB box = AABB.ofSize(Vec3.atCenterOf(downloadPos), 64.0D, 32.0D, 64.0D);
        if (!level.getEntitiesOfClass(TheDotComEntity.class, box).isEmpty()) {
            return;
        }
        TheDotComEntity dotCom = ModEntities.THE_DOT_COM.get().create(level);
        if (dotCom != null) {
            BlockPos spawnPos = downloadPos.offset(8, 0, 0);
            dotCom.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 90.0F, 0.0F);
            dotCom.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
            dotCom.setTarget(player);
            level.addFreshEntity(dotCom);
        }
        level.playSound(null, downloadPos, ModSounds.DOT_COM_ROAR.get(), SoundSource.HOSTILE, 2.4F, 0.85F);
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, downloadPos.getX() + 0.5D, downloadPos.getY() + 1.5D, downloadPos.getZ() + 0.5D,
                40, 2.0D, 1.5D, 2.0D, 0.06D);
        player.displayClientMessage(Component.translatable("message.under_world.dot_com_escaped_left").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
    }

    public static void triggerWelcomeToTheHellEvent(MinecraftServer server, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();

        level.playSound(null, pos, ModSounds.HELL_EVENT.get(), SoundSource.AMBIENT, 2.2F, 0.8F);
        server.getPlayerList().broadcastSystemMessage(
                Component.translatable("message.under_world.welcome_to_the_hell_chat").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD),
                false
        );

        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 25, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 70, 0, false, false));

        for (int i = 0; i < 16; i++) {
            double ang = (Math.PI * 2.0D * i) / 16.0D;
            double px = player.getX() + Math.cos(ang) * 3.5D;
            double pz = player.getZ() + Math.sin(ang) * 3.5D;
            level.sendParticles(ParticleTypes.FLAME, px, player.getY() + 0.4D, pz, 4, 0.2D, 0.5D, 0.2D, 0.04D);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, px, player.getY() + 1.2D, pz, 5, 0.3D, 0.6D, 0.3D, 0.02D);
        }

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(player.getX() + 9.0D, player.getY(), player.getZ() + 9.0D);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }

        Advancement adv = server.getAdvancements().getAdvancement(UnderWorldMod.id("welcome_to_the_hell"));
        if (adv != null) {
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(adv, criterion);
            }
        }
    }

    @Nullable
    public static BlockPos findWaterSpawnPosAroundPlayer(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 32; attempt++) {
            double ang = random.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + random.nextDouble() * (maxDist - minDist);
            int tx = Mth.floor(player.getX() + Math.cos(ang) * dist);
            int tz = Mth.floor(player.getZ() + Math.sin(ang) * dist);
            int surfY = level.getHeight(Heightmap.Types.WORLD_SURFACE, tx, tz);
            for (int dy = 1; dy <= 5; dy++) {
                BlockPos p = new BlockPos(tx, surfY - dy, tz);
                if (level.getFluidState(p).is(FluidTags.WATER)) {
                    return p;
                }
            }
        }
        return null;
    }

    @Nullable
    private static BlockPos findAheadSpawnPos(ServerLevel level, ServerPlayer player) {
        double baseYaw = Math.toRadians(player.getYRot());
        double[] angleOffsets = {0.0D, 0.25D, -0.25D, 0.55D, -0.55D, Math.PI};
        int[] distances = {30, 25, 36, 20};
        boolean surfaceMode = level.canSeeSky(player.blockPosition());

        for (int dist : distances) {
            for (double offset : angleOffsets) {
                double ang = baseYaw + offset;
                double fwdX = -Math.sin(ang);
                double fwdZ = Math.cos(ang);
                int tx = Mth.floor(player.getX() + fwdX * dist);
                int tz = Mth.floor(player.getZ() + fwdZ * dist);

                int y;
                if (surfaceMode) {
                    y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
                    if (y <= level.getMinBuildHeight() + 2 || y >= level.getMaxBuildHeight() - 52) {
                        y = Mth.clamp(player.blockPosition().getY(), level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 52);
                    }
                } else {
                    y = Mth.clamp(player.blockPosition().getY(), level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 52);
                }
                return new BlockPos(tx, y, tz);
            }
        }
        return null;
    }

    private static void syncTruthHudForPlayerDimension(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<? extends TheTruthEntity> active = level.getEntities(
                ModEntities.THE_TRUTH.get(),
                e -> e.isAlive() && e.getTruthState() != TheTruthEntity.STATE_VANISH
        );
        if (!active.isEmpty()) {
            TheTruthEntity truth = active.get(0);
            NetworkHandler.syncTruthHudToPlayer(player, true, truth.getRemainingTicks(), truth.getTotalTicks());
        } else {
            NetworkHandler.syncTruthHudToPlayer(player, false, 0, 600);
        }
    }

    private static void trySpawnTruthPillarForPlayer(MinecraftServer server, UUID playerUuid) {
        ServerPlayer player = server.getPlayerList().getPlayer(playerUuid);
        if (player == null || !player.isAlive()) {
            return;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        if (!data.consumePendingTruthPillar(playerUuid)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int minBase = level.getMinBuildHeight() + 2;
        int maxBase = level.getMaxBuildHeight() - 103;
        int baseY = Mth.clamp(origin.getY(), minBase, maxBase);

        for (int dy = 0; dy < 100; dy++) {
            BlockPos p = new BlockPos(origin.getX(), baseY + dy, origin.getZ());
            level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 3);
        }
        BlockPos standPos = new BlockPos(origin.getX(), baseY + 100, origin.getZ());
        level.setBlock(standPos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(standPos.above(), Blocks.AIR.defaultBlockState(), 3);

        player.fallDistance = 0.0F;
        player.teleportTo(level, standPos.getX() + 0.5D, standPos.getY(), standPos.getZ() + 0.5D,
                player.getYRot(), player.getXRot());
        level.playSound(null, standPos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 2.0F, 0.7F);
    }

    public static void grantSpawnProtection(ServerPlayer player, int ticks) {
        SPAWN_PROTECTION_TICKS.merge(player.getUUID(), Math.max(1, ticks), Math::max);
    }

    private static boolean isSpawnProtected(ServerPlayer player) {
        Integer remaining = SPAWN_PROTECTION_TICKS.get(player.getUUID());
        return remaining != null && remaining > 0;
    }

    /** Counts the spawn protection down once per server tick, for every player. */
    private static void tickSpawnProtection(MinecraftServer server) {
        for (UUID id : List.copyOf(SPAWN_PROTECTION_TICKS.keySet())) {
            Integer remaining = SPAWN_PROTECTION_TICKS.get(id);
            if (remaining == null) {
                continue;
            }
            if (remaining <= 1) {
                SPAWN_PROTECTION_TICKS.remove(id);
            } else {
                SPAWN_PROTECTION_TICKS.put(id, remaining - 1);
            }
        }
    }

    private static boolean isUnderWorldEntity(@Nullable Entity entity) {
        if (entity == null) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key != null && UnderWorldMod.MOD_ID.equals(key.getNamespace());
    }

    /**
     * Keeps exactly one tamed worker per player.
     *
     * <p>Two of them used to be possible: a taming could happen twice, a rebuilt duplicate could
     * appear in another dimension, and from then on both followed the owner around - in the
     * Overworld and even in the Nether. The newest pet wins and the older copies are released.
     */
    public static void enforceSinglePet(MinecraftServer server, UUID ownerId, UUID keepId) {
        for (ServerLevel level : server.getAllLevels()) {
            List<WorkerEntity> copies = level.getEntitiesOfClass(WorkerEntity.class, EVERYTHING,
                    w -> ownerId.equals(w.getOwnerUUID()) && !keepId.equals(w.getUUID()) && !w.isRemoved());
            if (copies.isEmpty()) {
                continue;
            }
            for (WorkerEntity copy : copies) {
                copy.setOwnerUUID(null);
                copy.setTame(false);
                copy.setSitting(false);
                copy.discard();
            }
            UnderWorldMod.LOGGER.info("released {} duplicate worker(s) of {}",
                    copies.size(), ownerId);
        }
        UnderWorldSavedData.get(server).forgetWorkerPets(ownerId);
    }

    /** True for somebody's pet - a worker with an owner. */
    private static boolean isPet(@Nullable Entity entity) {
        return entity instanceof WorkerEntity worker && worker.getOwnerUUID() != null;
    }

    /**
     * Should this entity be cleaned up because the player just died?
     *
     * <p>Tamed pets are <b>never</b> cleaned up - not his own pet, not another player's pet,
     * whatever killed the player and however close they happened to be. A worker keeps a target
     * on whoever he is attacking, so the "this mob was hunting you" check caught him while he
     * was helping, and the 32-block catch-all caught him whenever the killing blow came from
     * another worker or any other Under World entity. A pet is not a spawn-kill threat, so he
     * stays exactly where he is standing.
     */
    private static boolean shouldVanishOnPlayerDeath(Entity entity, ServerPlayer victim, boolean killedByUnderWorld) {
        if (isPet(entity)) {
            return false;
        }
        if (entity instanceof WorkerEntity) {
            // an untamed worker is a monster of this dimension, the usual rules apply to him
            return killedByUnderWorld && entity.distanceToSqr(victim) <= 32.0D * 32.0D;
        }
        if (entity instanceof SmileEntity) {
            return killedByUnderWorld || ModDimensions.isMaze(victim.level());
        }
        if (entity instanceof Mob mob && victim.equals(mob.getTarget())) {
            return true;
        }
        if (entity instanceof FriendEntity || entity instanceof TheInfectedEntity) {
            return false;
        }
        if (!killedByUnderWorld) {
            return false;
        }
        if (entity instanceof TreeMimicEntity tree) {
            return tree.isAwakened() && entity.distanceToSqr(victim) <= 32.0D * 32.0D;
        }
        return entity.distanceToSqr(victim) <= 32.0D * 32.0D;
    }

    private static void discardNearbyHostileUnderWorld(ServerLevel level, ServerPlayer player, double radius) {
        AABB box = AABB.ofSize(player.position(), radius * 2.0D, 32.0D, radius * 2.0D);
        for (Entity nearby : level.getEntities(player, box, UnderWorldEventDirector::isUnderWorldEntity)) {
            if (nearby instanceof FriendEntity || nearby instanceof TheInfectedEntity) {
                continue;
            }
            if (nearby instanceof WorkerEntity worker && worker.getOwnerUUID() != null) {
                // somebody's pet, not a monster
                continue;
            }
            if (nearby instanceof TreeMimicEntity tree && !tree.isAwakened()) {
                continue;
            }
            if (nearby instanceof TheTruthEntity) {
                NetworkHandler.syncTruthHudToPlayer(player, false, 0, 600);
            }
            nearby.discard();
        }
    }

    private static boolean hasActiveTruth(MinecraftServer server) {
        for (ServerLevel lvl : server.getAllLevels()) {
            if (!lvl.getEntities(ModEntities.THE_TRUTH.get(), Entity::isAlive).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static BlockPos findMazeCorridorSpotAround(ServerLevel level, ServerPlayer player, int minDist, int maxDist) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + random.nextDouble() * (maxDist - minDist);
            int tx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int tz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            if (!MazeChunkGenerator.isCorridorAir(tx, tz)) {
                continue;
            }
            BlockPos p = new BlockPos(tx, MazeChunkGenerator.FLOOR_Y + 1, tz);
            if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && level.getBlockState(p.above(2)).isAir()) {
                return p;
            }
        }
        return null;
    }

    @Nullable
    public static BlockPos findSpawnPosAroundPlayer(ServerLevel level, ServerPlayer player, int minDist, int maxDist, boolean allowCave) {
        RandomSource random = level.getRandom();
        int effectiveMin = Math.max(4, Math.min(minDist, maxDist));
        int effectiveMax = Math.max(effectiveMin, maxDist);

        for (int attempt = 0; attempt < 32; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double dist = effectiveMin + random.nextDouble() * (effectiveMax - effectiveMin);
            int tx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int tz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);

            if (ModDimensions.isMaze(level)) {
                if (MazeChunkGenerator.isCorridorAir(tx, tz)) {
                    BlockPos p = new BlockPos(tx, MazeChunkGenerator.FLOOR_Y + 1, tz);
                    if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                        return p;
                    }
                }
                continue;
            }

            if (allowCave && !level.canSeeSky(player.blockPosition())) {
                int baseY = player.blockPosition().getY();
                for (int dy = 0; dy <= 10; dy++) {
                    int[] offsets = dy == 0 ? new int[]{0} : new int[]{dy, -dy};
                    for (int off : offsets) {
                        BlockPos candidate = new BlockPos(tx, baseY + off, tz);
                        if (isValidCaveSpot(level, candidate)) {
                            return candidate;
                        }
                    }
                }
            }

            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
            if (surfaceY > level.getMinBuildHeight() + 1 && surfaceY < level.getMaxBuildHeight() - 2) {
                BlockPos surfacePos = new BlockPos(tx, surfaceY, tz);
                if (level.getBlockState(surfacePos).isAir()
                        && level.getBlockState(surfacePos.above()).isAir()
                        && level.getFluidState(surfacePos.below()).isEmpty()) {
                    return surfacePos;
                }
            }
        }
        return null;
    }

    private static boolean isValidCaveSpot(ServerLevel level, BlockPos pos) {
        if (pos.getY() <= level.getMinBuildHeight() + 1 || pos.getY() >= level.getMaxBuildHeight() - 3) {
            return false;
        }
        return level.getBlockState(pos.below()).isSolidRender(level, pos.below())
                && level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.getBlockState(pos.above(2)).isAir();
    }

    public static boolean hasFriendInServer(MinecraftServer server, UnderWorldSavedData data) {
        UUID tracked = data.getFriendEntityUuid();
        for (ServerLevel lvl : server.getAllLevels()) {
            if (tracked != null) {
                Entity entity = lvl.getEntity(tracked);
                if (entity instanceof FriendEntity && entity.isAlive()) {
                    return true;
                }
            }
            if (!lvl.getEntities(ModEntities.FRIEND.get(), Entity::isAlive).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasNearbyHorrorEntity(ServerLevel level, Vec3 center, double radius) {
        AABB box = AABB.ofSize(center, radius * 2.0D, radius * 2.0D, radius * 2.0D);
        return !level.getEntitiesOfClass(HandsEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TreeMimicEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheSkyEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheTruthEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(ClockEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheMimicEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(DemonFishEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheBallEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(LivingPylonEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(WindTurbineStalkerEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheDotComEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(WoolSandwormEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheCubeEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(LoverGamesEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheInfectedEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(CaveGiantSpiderEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(VoidPlayerEntity.class, box).isEmpty()
                || !level.getEntitiesOfClass(TheJoyEntity.class, box).isEmpty();
    }

    @Nullable
    private static ServerPlayer pickSurvivalPlayer(ServerLevel level) {
        List<ServerPlayer> candidates = level.getPlayers(p -> !p.isCreative() && !p.isSpectator() && p.isAlive());
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(level.getRandom().nextInt(candidates.size()));
    }

    @Nullable
    private static ServerPlayer pickAnyPlayer(ServerLevel level) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return null;
        }
        return players.get(level.getRandom().nextInt(players.size()));
    }
}
