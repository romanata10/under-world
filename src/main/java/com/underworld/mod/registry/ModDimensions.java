package com.underworld.mod.registry;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.world.UnderWorldSavedData;
import com.underworld.mod.world.dimension.EndlessMountainsChunkGenerator;
import com.underworld.mod.world.dimension.HouseInPlainsChunkGenerator;
import com.underworld.mod.world.dimension.SkyHouseChunkGenerator;
import com.underworld.mod.world.dimension.TeleporterStairsChunkGenerator;
import com.underworld.mod.world.dimension.BetaAiChunkGenerator;
import com.underworld.mod.world.dimension.BrickWorldChunkGenerator;
import com.underworld.mod.world.dimension.BrowserChunkGenerator;
import com.underworld.mod.world.dimension.CoralReefChunkGenerator;
import com.underworld.mod.world.dimension.ErrorChunkGenerator;
import com.underworld.mod.world.dimension.FreedomChunkGenerator;
import com.underworld.mod.world.dimension.FunWorldChunkGenerator;
import com.underworld.mod.world.dimension.HallChunkGenerator;
import com.underworld.mod.world.dimension.HouseChunkGenerator;
import com.underworld.mod.world.dimension.OfficeChunkGenerator;
import com.underworld.mod.world.dimension.InfiniteCavesChunkGenerator;
import com.underworld.mod.world.dimension.MazeChunkGenerator;
import com.underworld.mod.world.dimension.OldCityChunkGenerator;
import com.underworld.mod.world.dimension.PipesDreamsChunkGenerator;
import com.underworld.mod.world.dimension.PlainsChunkGenerator;
import com.underworld.mod.world.dimension.PlaygroundChunkGenerator;
import com.underworld.mod.world.dimension.SkyCityChunkGenerator;
import com.underworld.mod.world.dimension.TheVoidChunkGenerator;
import com.underworld.mod.world.dimension.TimeChunkGenerator;
import com.underworld.mod.world.dimension.UnderVoidChunkGenerator;
import com.underworld.mod.world.dimension.VoidcraftChunkGenerator;
import com.underworld.mod.world.dimension.WindOceanChunkGenerator;
import com.underworld.mod.world.dimension.XpDesktopChunkGenerator;
import com.underworld.mod.world.structure.StructureBuildUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModDimensions {
    public static final ResourceKey<Level> THE_FUN_WORLD =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_fun_world"));
    public static final ResourceKey<Level> MAZE =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("maze"));
    public static final ResourceKey<Level> THE_ERROR =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_error"));
    public static final ResourceKey<Level> THE_TIME =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_time"));
    public static final ResourceKey<Level> THE_PLAINS =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_plains"));
    public static final ResourceKey<Level> THE_WIND_OCEAN =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_wind_ocean"));
    public static final ResourceKey<Level> THE_XP =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_xp"));
    public static final ResourceKey<Level> THE_BROWSER =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_browser"));
    public static final ResourceKey<Level> SKY_CITY =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("sky_city"));
    public static final ResourceKey<Level> OLD_CITY =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("old_city"));
    public static final ResourceKey<Level> UNDER_VOID =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("under_void"));
    public static final ResourceKey<Level> THE_FREEDOM =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_freedom"));
    public static final ResourceKey<Level> THE_PIPES_DREAMS =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_pipes_dreams"));
    public static final ResourceKey<Level> THE_HALL =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_hall"));
    public static final ResourceKey<Level> BETA_AI =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("beta_ai_test_01_void_underinternet_404"));
    public static final ResourceKey<Level> THE_VOID =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_void"));
    public static final ResourceKey<Level> THE_OTHER_BRICK_WORLD =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_other_brick_world"));
    public static final ResourceKey<Level> THE_CORAL_REEF =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_coral_reef"));
    public static final ResourceKey<Level> INFINITE_CAVES =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("infinite_caves"));
    public static final ResourceKey<Level> VOIDCRAFT =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("voidcraft"));
    public static final ResourceKey<Level> THE_PLAYGROUND =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_playground"));
    public static final ResourceKey<Level> THE_HOUSE =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_house"));
    public static final ResourceKey<Level> THE_OFFICE =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("the_office"));

    // v2.14.0: the three new dimensions plus the teleporter stairwell
    public static final ResourceKey<Level> HOUSE_IN_PLAINS =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("house_in_plains"));
    public static final ResourceKey<Level> SKY_HOUSE =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("sky_house"));
    public static final ResourceKey<Level> ENDLESS_MOUNTAINS =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("endless_mountains"));
    public static final ResourceKey<Level> TELEPORTER =
            ResourceKey.create(Registries.DIMENSION, UnderWorldMod.id("teleporter"));

    public static final ResourceKey<DimensionType> THE_FUN_WORLD_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_fun_world"));
    public static final ResourceKey<DimensionType> MAZE_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("maze"));
    public static final ResourceKey<DimensionType> THE_ERROR_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_error"));
    public static final ResourceKey<DimensionType> THE_TIME_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_time"));
    public static final ResourceKey<DimensionType> THE_PLAINS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_plains"));
    public static final ResourceKey<DimensionType> THE_WIND_OCEAN_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_wind_ocean"));
    public static final ResourceKey<DimensionType> THE_XP_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_xp"));
    public static final ResourceKey<DimensionType> THE_BROWSER_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_browser"));
    public static final ResourceKey<DimensionType> SKY_CITY_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("sky_city"));
    public static final ResourceKey<DimensionType> OLD_CITY_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("old_city"));
    public static final ResourceKey<DimensionType> UNDER_VOID_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("under_void"));
    public static final ResourceKey<DimensionType> THE_FREEDOM_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_freedom"));
    public static final ResourceKey<DimensionType> THE_PIPES_DREAMS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_pipes_dreams"));
    public static final ResourceKey<DimensionType> THE_HALL_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_hall"));
    public static final ResourceKey<DimensionType> BETA_AI_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("beta_ai_test_01_void_underinternet_404"));
    public static final ResourceKey<DimensionType> THE_VOID_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_void"));
    public static final ResourceKey<DimensionType> THE_OTHER_BRICK_WORLD_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_other_brick_world"));
    public static final ResourceKey<DimensionType> THE_CORAL_REEF_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_coral_reef"));
    public static final ResourceKey<DimensionType> INFINITE_CAVES_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("infinite_caves"));
    public static final ResourceKey<DimensionType> VOIDCRAFT_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("voidcraft"));
    public static final ResourceKey<DimensionType> THE_PLAYGROUND_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_playground"));
    public static final ResourceKey<DimensionType> THE_HOUSE_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_house"));
    public static final ResourceKey<DimensionType> THE_OFFICE_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("the_office"));

    public static final ResourceKey<DimensionType> HOUSE_IN_PLAINS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("house_in_plains"));
    public static final ResourceKey<DimensionType> SKY_HOUSE_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("sky_house"));
    public static final ResourceKey<DimensionType> ENDLESS_MOUNTAINS_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("endless_mountains"));
    public static final ResourceKey<DimensionType> TELEPORTER_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, UnderWorldMod.id("teleporter"));

    private ModDimensions() {}

    public static boolean isFunWorld(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_FUN_WORLD);
    }

    public static boolean isMaze(@Nullable Level level) {
        return level != null && level.dimension().equals(MAZE);
    }

    public static boolean isError(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_ERROR);
    }

    public static boolean isTime(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_TIME);
    }

    public static boolean isPlains(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_PLAINS);
    }

    public static boolean isWindOcean(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_WIND_OCEAN);
    }

    public static boolean isXp(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_XP);
    }

    public static boolean isBrowser(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_BROWSER);
    }

    public static boolean isSkyCity(@Nullable Level level) {
        return level != null && level.dimension().equals(SKY_CITY);
    }

    public static boolean isOldCity(@Nullable Level level) {
        return level != null && level.dimension().equals(OLD_CITY);
    }

    public static boolean isUnderVoid(@Nullable Level level) {
        return level != null && level.dimension().equals(UNDER_VOID);
    }

    public static boolean isFreedom(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_FREEDOM);
    }

    public static boolean isPipesDreams(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_PIPES_DREAMS);
    }

    public static boolean isHall(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_HALL);
    }

    public static boolean isBetaAi(@Nullable Level level) {
        return level != null && level.dimension().equals(BETA_AI);
    }

    public static boolean isTheVoid(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_VOID);
    }

    public static boolean isOtherBrickWorld(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_OTHER_BRICK_WORLD);
    }

    public static boolean isCoralReef(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_CORAL_REEF);
    }

    public static boolean isInfiniteCaves(@Nullable Level level) {
        return level != null && level.dimension().equals(INFINITE_CAVES);
    }

    public static boolean isVoidcraft(@Nullable Level level) {
        return level != null && level.dimension().equals(VOIDCRAFT);
    }

    public static boolean isThePlayground(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_PLAYGROUND);
    }

    public static boolean isPlayground(@Nullable Level level) {
        return isThePlayground(level);
    }

    public static boolean isTheHouse(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_HOUSE);
    }

    public static boolean isTheOffice(@Nullable Level level) {
        return level != null && level.dimension().equals(THE_OFFICE);
    }

    public static boolean isHouseInPlains(@Nullable Level level) {
        return level != null && level.dimension().equals(HOUSE_IN_PLAINS);
    }

    public static boolean isSkyHouse(@Nullable Level level) {
        return level != null && level.dimension().equals(SKY_HOUSE);
    }

    public static boolean isEndlessMountains(@Nullable Level level) {
        return level != null && level.dimension().equals(ENDLESS_MOUNTAINS);
    }

    public static boolean isTeleporter(@Nullable Level level) {
        return level != null && level.dimension().equals(TELEPORTER);
    }

    /** The new dimensions are open by default; a config switch can close each one. */
    public static boolean isNewDimensionEnabled(@Nullable Level level) {
        return true;
    }

    public static boolean isAnyUnderWorldDimension(@Nullable Level level) {
        return level != null && UnderWorldMod.MOD_ID.equals(level.dimension().location().getNamespace());
    }

    public static boolean sendToFunWorld(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) {
            return false;
        }
        ServerLevel dest = server.getLevel(THE_FUN_WORLD);
        if (dest == null || player.level() == dest) {
            return false;
        }
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        int spawnX = 8;
        int spawnZ = 8;
        int surfaceY = FunWorldChunkGenerator.getSurfaceY(spawnX, spawnZ);
        BlockPos landPos = new BlockPos(spawnX, surfaceY + 1, spawnZ);

        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.FUN_GRASS_BLOCK.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), player.getYRot(), player.getXRot()));
        dest.playSound(null, landPos, ModSounds.FUN_WORLD_WARP.get(), SoundSource.AMBIENT, 1.4F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.fun_world_escape_hint"), true);
        return true;
    }

    public static boolean sendToMaze(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) {
            return false;
        }
        ServerLevel dest = server.getLevel(MAZE);
        if (dest == null || player.level() == dest) {
            return false;
        }
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(10, MazeChunkGenerator.FLOOR_Y + 1, 10);
        dest.getChunkAt(landPos);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), player.getYRot(), 0.0F));
        dest.playSound(null, landPos, ModSounds.MAZE_PORTAL.get(), SoundSource.AMBIENT, 1.4F, 0.9F);
        return true;
    }

    public static boolean sendToError(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) {
            return false;
        }
        ServerLevel dest = server.getLevel(THE_ERROR);
        if (dest == null || player.level() == dest) {
            return false;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            data.saveReturnPos(player.getUUID(), player.blockPosition());
        }
        int duration = UnderWorldConfigHolder.getErrorStayDurationTicks();
        data.setErrorReturnTimer(player.getUUID(), duration);

        int spawnX = 8;
        int spawnZ = 8;
        int surfaceY = ErrorChunkGenerator.getSurfaceYAt(spawnX, spawnZ);
        if (surfaceY <= -64) {
            surfaceY = ErrorChunkGenerator.getBaseSurfaceY(spawnX, spawnZ);
        }
        BlockPos landPos = new BlockPos(spawnX, surfaceY + 1, spawnZ);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.ERROR_GROUND.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), player.getYRot(), player.getXRot()));
        dest.playSound(null, landPos, ModSounds.ERROR_WARP.get(), SoundSource.AMBIENT, 1.35F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.error_entered"), true);
        return true;
    }

    public static boolean sendToTime(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) {
            return false;
        }
        ServerLevel dest = server.getLevel(THE_TIME);
        if (dest == null || player.level() == dest) {
            return false;
        }
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(8, TimeChunkGenerator.BASE_DISC_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.CLOCK_FACE_BLOCK.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), player.getYRot(), 0.0F));
        dest.playSound(null, landPos, ModSounds.TIME_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.95F);
        player.displayClientMessage(Component.translatable("message.under_world.time_entered"), true);
        return true;
    }

    public static boolean returnToOverworld(ServerPlayer player) {
        return returnToOverworldWithEffect(player, Component.translatable("message.under_world.maze_escape"),
                ModSounds.MAZE_PORTAL.get(), 1.1F, 1.15F);
    }

    public static boolean returnFromError(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            UnderWorldSavedData.get(server).clearErrorReturnTimer(player.getUUID());
        }
        return returnToOverworldWithEffect(player, Component.translatable("message.under_world.error_escape"),
                ModSounds.ERROR_WARP.get(), 1.2F, 1.1F);
    }

    public static boolean returnToOverworldFromTime(ServerPlayer player) {
        return returnToOverworldWithEffect(player, Component.translatable("message.under_world.time_escape"),
                ModSounds.TIME_WARP.get(), 1.25F, 1.1F);
    }

    public static boolean sendToPlains(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_PLAINS);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        int spawnX = 8;
        int spawnZ = PlainsChunkGenerator.getPathZ(spawnX);
        int surfaceY = PlainsChunkGenerator.getSurfaceY(spawnX, spawnZ);
        BlockPos landPos = new BlockPos(spawnX, surfaceY + 1, spawnZ);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.PLAINS_PATH_BLOCK.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.PYLON_HUM.get(), SoundSource.AMBIENT, 1.35F, 0.9F);
        player.displayClientMessage(Component.translatable("message.under_world.plains_entered"), true);
        return true;
    }

    public static boolean sendToWindOcean(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_WIND_OCEAN);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos boatPos = new BlockPos(8, WindOceanChunkGenerator.SEA_LEVEL, 8);
        dest.getChunkAt(boatPos);

        player.stopRiding();
        player.fallDistance = 0.0F;
        Entity moved = player.changeDimension(dest, fixedTeleporter(
                new Vec3(boatPos.getX() + 0.5D, WindOceanChunkGenerator.SEA_LEVEL + 0.85D, boatPos.getZ() + 0.5D), -90.0F, 0.0F));
        if (moved instanceof ServerPlayer destPlayer) {
            java.util.UUID pid = destPlayer.getUUID();
            UnderWorldEventDirector.schedule(2, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(pid);
                if (p != null && p.isAlive() && p.level() == dest) {
                    Boat boat = EntityType.BOAT.create(dest);
                    if (boat != null) {
                        boat.setVariant(Boat.Type.OAK);
                        boat.moveTo(p.getX(), WindOceanChunkGenerator.SEA_LEVEL + 0.25D, p.getZ(), p.getYRot(), 0.0F);
                        dest.addFreshEntity(boat);
                        p.startRiding(boat, true);
                    }
                    dest.playSound(null, p.blockPosition(), ModSounds.TURBINE_WHOOSH.get(), SoundSource.AMBIENT, 1.4F, 0.85F);
                    p.displayClientMessage(Component.translatable("message.under_world.wind_ocean_entered"), true);
                }
            });
        }
        return true;
    }

    public static boolean sendToXp(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_XP);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(0, XpDesktopChunkGenerator.DESKTOP_Y + 1, 6);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 180.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.XP_STARTUP.get(), SoundSource.AMBIENT, 1.4F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.xp_entered"), true);
        return true;
    }

    public static boolean sendToBrowser(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_BROWSER);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(6, BrowserChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.BROWSER_TILE.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 180.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.XP_STARTUP.get(), SoundSource.AMBIENT, 1.25F, 1.15F);
        player.displayClientMessage(Component.translatable("message.under_world.browser_entered"), true);
        return true;
    }

    public static boolean sendToSkyCity(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(SKY_CITY);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(SkyCityChunkGenerator.SPAWN_X, 65, SkyCityChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.GRASS_BLOCK.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 0.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.SKY_CITY_WARP.get(), SoundSource.AMBIENT, 1.35F, 1.05F);
        player.displayClientMessage(Component.translatable("message.under_world.sky_city_entered"), true);
        return true;
    }

    public static boolean sendToOldCity(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(OLD_CITY);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        // Spawn on the toy-carpet lawn near the road and first wool house
        BlockPos landPos = new BlockPos(8, OldCityChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.LIME_WOOL.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -45.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.OLD_CITY_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.95F);
        player.displayClientMessage(Component.translatable("message.under_world.old_city_entered"), true);
        return true;
    }

    public static boolean sendToUnderVoid(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(UNDER_VOID);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            // Save surface-safe return pos so returning later never drops player back into the bedrock void hole
            int hy = player.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    player.getBlockX(), player.getBlockZ());
            BlockPos safeOverworld = new BlockPos(player.getBlockX(), Math.max(player.level().getMinBuildHeight() + 8, hy), player.getBlockZ());
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), safeOverworld);
        }
        // Spawn away from (0, 65, 0) so player has to navigate through foggy pillars to reach the center cross
        BlockPos landPos = new BlockPos(64, UnderVoidChunkGenerator.FLOOR_Y + 1, 64);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.VOID_FLOOR.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 135.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.UNDER_VOID_WARP.get(), SoundSource.AMBIENT, 1.4F, 0.75F);
        player.displayClientMessage(Component.translatable("message.under_world.under_void_entered"), true);
        return true;
    }

    public static boolean sendToFreedom(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_FREEDOM);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(8, FreedomChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -45.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.FREEDOM_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.9F);
        player.displayClientMessage(Component.translatable("message.under_world.freedom_entered"), true);
        return true;
    }

    public static boolean sendToPipesDreams(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_PIPES_DREAMS);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(PipesDreamsChunkGenerator.SPAWN_X, PipesDreamsChunkGenerator.SPAWN_Y, PipesDreamsChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.PIPE_WHITE.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.PIPES_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.95F);
        player.displayClientMessage(Component.translatable("message.under_world.pipes_dreams_entered"), true);
        return true;
    }

    public static boolean sendToHall(ServerPlayer player, boolean confiscateInventory) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_HALL);
        if (dest == null || player.level() == dest) return false;
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            data.saveReturnPos(player.getUUID(), player.blockPosition());
        }
        if (confiscateInventory) {
            List<CompoundTag> captured = new ArrayList<>();
            int size = player.getInventory().getContainerSize();
            for (int slot = 0; slot < size; slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (!stack.isEmpty()) {
                    CompoundTag entry = stack.save(new CompoundTag());
                    entry.putInt("HallSlot", slot);
                    captured.add(entry);
                    player.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            }
            if (!captured.isEmpty()) {
                data.setConfiscatedHallItems(player.getUUID(), captured);
            }
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        }
        data.setHallReturnTimer(player.getUUID(), 1200); // 1 minute = 1200 ticks

        BlockPos landPos = new BlockPos(0, HallChunkGenerator.FLOOR_Y + 1, 0);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.FUN_GRASS_BLOCK.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
        player.setAirSupply(player.getMaxAirSupply());
        player.clearFire();
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.HALL_WARP.get(), SoundSource.AMBIENT, 1.3F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.hall_entered"), false);
        return true;
    }

    public static boolean returnFromHallToBed(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) return false;
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        data.clearHallReturnTimer(player.getUUID());

        BlockPos bedPos = player.getRespawnDimension().equals(Level.OVERWORLD) ? player.getRespawnPosition() : null;
        BlockPos destPos = bedPos != null ? bedPos : overworld.getSharedSpawnPos();
        overworld.getChunkAt(destPos);
        if (bedPos != null) {
            BlockPos bedside = findSafeStandNear(overworld, bedPos);
            if (bedside != null) {
                destPos = bedside;
            } else if (!isSafeStandPos(overworld, destPos)) {
                int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, destPos).getY();
                destPos = new BlockPos(destPos.getX(), Math.max(overworld.getMinBuildHeight() + 4, hy), destPos.getZ());
            }
        } else if (!isSafeStandPos(overworld, destPos)) {
            int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, destPos).getY();
            destPos = new BlockPos(destPos.getX(), Math.max(overworld.getMinBuildHeight() + 4, hy), destPos.getZ());
        }

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
        player.setAirSupply(player.getMaxAirSupply());
        player.setPortalCooldown(120);
        player.changeDimension(overworld, fixedTeleporter(
                new Vec3(destPos.getX() + 0.5D, destPos.getY() + 0.1D, destPos.getZ() + 0.5D),
                player.getYRot(), player.getXRot()));

        restoreHallItems(player, data);
        overworld.playSound(null, destPos, ModSounds.HALL_WARP.get(), SoundSource.AMBIENT, 1.15F, 1.15F);
        player.displayClientMessage(Component.translatable("message.under_world.hall_returned"), false);
        return true;
    }

    public static void restoreHallItems(ServerPlayer player, UnderWorldSavedData data) {
        List<CompoundTag> captured = data.popConfiscatedHallItems(player.getUUID());
        if (captured.isEmpty()) return;
        for (CompoundTag entry : captured) {
            int slot = entry.contains("HallSlot") ? entry.getInt("HallSlot") : -1;
            ItemStack stack = ItemStack.of(entry);
            if (stack.isEmpty()) continue;
            if (slot >= 0 && slot < player.getInventory().getContainerSize()
                    && player.getInventory().getItem(slot).isEmpty()) {
                player.getInventory().setItem(slot, stack);
            } else if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }

    public static boolean sendToBetaAi(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(BETA_AI);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(8, BetaAiChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.BLACK_CONCRETE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
        player.setAirSupply(player.getMaxAirSupply());
        player.clearFire();
        player.removeAllEffects();
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.BETA_AI_WARP.get(), SoundSource.AMBIENT, 1.4F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.beta_ai_entered"), false);
        return true;
    }

    public static boolean sendToTheVoid(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_VOID);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            int hy = player.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    player.getBlockX(), player.getBlockZ());
            BlockPos safeOverworld = new BlockPos(player.getBlockX(), Math.max(player.level().getMinBuildHeight() + 8, hy), player.getBlockZ());
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), safeOverworld);
        }

        BlockPos landPos = new BlockPos(8, TheVoidChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.WHITE_CONCRETE.defaultBlockState());
        ensureTheVoidSpawnStructures(dest);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.VOID_WARP.get(), SoundSource.AMBIENT, 1.4F, 0.72F);
        player.displayClientMessage(Component.translatable("message.under_world.the_void_entered"), true);
        return true;
    }

    public static void ensureTheVoidSpawnStructures(ServerLevel dest) {
        // 1. Chest right next to spawn containing the lore book explaining "the void"
        BlockPos chestPos = new BlockPos(11, TheVoidChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(chestPos);
        if (!dest.getBlockState(chestPos).is(Blocks.CHEST)) {
            ItemStack book = StructureBuildUtil.createLoreBook("the_void_note", "the void", "???", 4);
            BoundingBox chestBox = new BoundingBox(
                    chestPos.getX(), chestPos.getY(), chestPos.getZ(),
                    chestPos.getX(), chestPos.getY(), chestPos.getZ());
            StructureBuildUtil.placeChestWithItems(dest, chestBox, chestPos, Direction.WEST, dest.getRandom(), null, book);
        }

        // 2. Iron door + stone button + Overworld exit portal booth at (34, 65, 8)
        BlockPos doorBase = new BlockPos(34, TheVoidChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(doorBase);
        dest.getChunkAt(doorBase.offset(1, 0, 0));
        if (!dest.getBlockState(doorBase).is(Blocks.IRON_DOOR)
                || !dest.getBlockState(doorBase.east()).is(ModBlocks.THE_VOID_EXIT_PORTAL.get())) {
            dest.setBlock(new BlockPos(34, TheVoidChunkGenerator.FLOOR_Y + 1, 7), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            dest.setBlock(new BlockPos(34, TheVoidChunkGenerator.FLOOR_Y + 2, 7), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            dest.setBlock(new BlockPos(33, TheVoidChunkGenerator.FLOOR_Y + 2, 7),
                    Blocks.STONE_BUTTON.defaultBlockState()
                            .setValue(ButtonBlock.FACE, AttachFace.WALL)
                            .setValue(ButtonBlock.FACING, Direction.WEST), 3);
            dest.setBlock(doorBase, Blocks.IRON_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.EAST)
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 3);
            dest.setBlock(doorBase.above(), Blocks.IRON_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.EAST)
                    .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 3);
            dest.setBlock(doorBase.east(), ModBlocks.THE_VOID_EXIT_PORTAL.get().defaultBlockState(), 3);
            dest.setBlock(doorBase.east().above(), ModBlocks.THE_VOID_EXIT_PORTAL.get().defaultBlockState(), 3);
        }
    }

    public static boolean sendToOtherBrickWorld(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_OTHER_BRICK_WORLD);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }

        BlockPos landPos = new BlockPos(BrickWorldChunkGenerator.SPAWN_X, BrickWorldChunkGenerator.FLOOR_Y + 1, BrickWorldChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.BRICK_STUD_PATH.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        // Face North (-Z, yaw = 180) looking directly at the classic Roblox house, yellow slide, pine trees & colored builds
        player.changeDimension(dest, fixedTeleporter(new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 180.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.BRICK_WORLD_WARP.get(), SoundSource.AMBIENT, 1.3F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.brick_world_entered"), true);
        return true;
    }

    public static boolean sendToCoralReef(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_CORAL_REEF);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }

        int spawnX = 8;
        int spawnZ = 8;
        int floorY = CoralReefChunkGenerator.getFloorY(spawnX, spawnZ);
        int waterSpawnY = Math.min(CoralReefChunkGenerator.SEA_LEVEL - 4, floorY + 5);
        BlockPos landPos = new BlockPos(spawnX, waterSpawnY, spawnZ);
        dest.getChunkAt(landPos);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.setAirSupply(player.getMaxAirSupply());
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.WATER_BREATHING, 300, 0, false, false, true));
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.CORAL_REEF_WARP.get(), SoundSource.AMBIENT, 1.35F, 1.05F);
        player.displayClientMessage(Component.translatable("message.under_world.coral_reef_entered"), true);
        return true;
    }

    /**
     * Triggered when a player dies to a DemonFish inside The Coral Reef: cancels death,
     * preserves ALL player inventory/resources/experience, restores health, and returns them to The Wind Ocean.
     */
    public static boolean returnFromCoralReefToWindOcean(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved()) return false;
        ServerLevel windOcean = server.getLevel(THE_WIND_OCEAN);
        if (windOcean == null || player.level() == windOcean) return false;

        BlockPos boatPos = new BlockPos(8, WindOceanChunkGenerator.SEA_LEVEL, 8);
        windOcean.getChunkAt(boatPos);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setHealth(player.getMaxHealth());
        player.setAirSupply(player.getMaxAirSupply());
        player.clearFire();
        player.setPortalCooldown(100);

        Entity moved = player.changeDimension(windOcean, fixedTeleporter(
                new Vec3(boatPos.getX() + 0.5D, WindOceanChunkGenerator.SEA_LEVEL + 0.85D, boatPos.getZ() + 0.5D),
                -90.0F, 0.0F));
        if (moved instanceof ServerPlayer destPlayer) {
            java.util.UUID pid = destPlayer.getUUID();
            UnderWorldEventDirector.schedule(2, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(pid);
                if (p != null && p.isAlive() && p.level() == windOcean) {
                    Boat boat = EntityType.BOAT.create(windOcean);
                    if (boat != null) {
                        boat.setVariant(Boat.Type.OAK);
                        boat.moveTo(p.getX(), WindOceanChunkGenerator.SEA_LEVEL + 0.25D, p.getZ(), p.getYRot(), 0.0F);
                        windOcean.addFreshEntity(boat);
                        p.startRiding(boat, true);
                    }
                    windOcean.playSound(null, p.blockPosition(), ModSounds.CORAL_REEF_WARP.get(),
                            SoundSource.AMBIENT, 1.3F, 0.85F);
                    p.displayClientMessage(Component.translatable("message.under_world.coral_reef_returned"), false);
                }
            });
        }
        return true;
    }

    public static boolean sendToInfiniteCaves(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(INFINITE_CAVES);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(InfiniteCavesChunkGenerator.SPAWN_X,
                InfiniteCavesChunkGenerator.SPAWN_Y, InfiniteCavesChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.COBBLESTONE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.INFINITE_CAVES_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.85F);
        player.displayClientMessage(Component.translatable("message.under_world.infinite_caves_entered"), true);
        return true;
    }

    public static boolean sendToVoidcraft(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(VOIDCRAFT);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(8, VoidcraftChunkGenerator.FLOOR_Y + 1, 14);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.ITS_NOT_GRASS.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -90.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.VOIDCRAFT_WARP.get(), SoundSource.AMBIENT, 1.4F, 0.72F);
        player.displayClientMessage(Component.translatable("message.under_world.voidcraft_entered"), true);
        return true;
    }

    public static boolean sendToPlayground(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_PLAYGROUND);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(8, PlaygroundChunkGenerator.FLOOR_Y + 1, 8);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, ModBlocks.PLAYGROUND_TILE_RED.get().defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(80);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -45.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.PLAYGROUND_WARP.get(), SoundSource.AMBIENT, 1.35F, 1.0F);
        player.displayClientMessage(Component.translatable("message.under_world.playground_entered"), true);
        return true;
    }

    public static boolean sendToTheHouse(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_HOUSE);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(HouseChunkGenerator.SPAWN_X, HouseChunkGenerator.FLOOR_Y + 1,
                HouseChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.GRASS_BLOCK.defaultBlockState());
        // Entrance arrives in the flower room; the shaft sits in the neighbouring sector
        dest.getChunkAt(new BlockPos(HouseChunkGenerator.SHAFT_X, HouseChunkGenerator.SHAFT_BOTTOM_Y,
                HouseChunkGenerator.SHAFT_Z));

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -45.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.HOUSE_WARP.get(), SoundSource.AMBIENT, 1.4F, 0.78F);
        player.displayClientMessage(Component.translatable("message.under_world.the_house_entered"), true);
        return true;
    }

    public static boolean sendToHouseEntrance(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_HOUSE);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(HouseChunkGenerator.SHAFT_X, HouseChunkGenerator.SHAFT_TOP_Y,
                HouseChunkGenerator.SHAFT_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.COBBLESTONE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), 180.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.HOUSE_WARP.get(), SoundSource.AMBIENT, 1.4F, 0.7F);
        player.displayClientMessage(Component.translatable("message.under_world.the_house_entered"), true);
        return true;
    }

    public static boolean returnFromTheHouse(ServerPlayer player) {
        return returnToOverworldWithEffect(player, Component.translatable("message.under_world.the_house_escaped"),
                ModSounds.HOUSE_GATE.get(), 1.3F, 1.1F);
    }

    public static boolean sendToTheOffice(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(THE_OFFICE);
        if (dest == null || player.level() == dest) return false;
        if (player.level().dimension().equals(Level.OVERWORLD)) {
            UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        }
        BlockPos landPos = new BlockPos(OfficeChunkGenerator.SPAWN_X, OfficeChunkGenerator.FLOOR_Y + 1,
                OfficeChunkGenerator.SPAWN_Z);
        dest.getChunkAt(landPos);
        ensureClearStandArea(dest, landPos, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(dest, fixedTeleporter(
                new Vec3(landPos.getX() + 0.5D, landPos.getY(), landPos.getZ() + 0.5D), -45.0F, 0.0F));
        dest.playSound(null, landPos, ModSounds.OFFICE_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.95F);
        player.displayClientMessage(Component.translatable("message.under_world.the_office_entered"), true);
        return true;
    }

    /** Random spot somewhere in Voidcraft — used by the red bed after v2.10.0. */
    public static boolean sendToRandomVoidcraftSpot(ServerPlayer player, ServerLevel voidcraft) {
        if (voidcraft == null || player.isRemoved() || !player.isAlive()) return false;
        var random = voidcraft.getRandom();
        BlockPos found = null;
        for (int attempt = 0; attempt < 48 && found == null; attempt++) {
            int sectorX = random.nextInt(9) - 4;
            int sectorZ = random.nextInt(9) - 4;
            int baseX = sectorX * VoidcraftChunkGenerator.SECTOR_SIZE;
            int baseZ = sectorZ * VoidcraftChunkGenerator.SECTOR_SIZE;
            int tx = baseX + 12 + random.nextInt(8);
            int tz = baseZ + 12 + random.nextInt(8);
            for (int dy = 0; dy <= 2; dy++) {
                BlockPos cand = new BlockPos(tx, VoidcraftChunkGenerator.FLOOR_Y + 1 + dy, tz);
                voidcraft.getChunkAt(cand);
                if (isSafeStandPos(voidcraft, cand)) {
                    found = cand;
                    break;
                }
            }
        }
        if (found == null) {
            found = new BlockPos(8, VoidcraftChunkGenerator.FLOOR_Y + 1, 14);
            ensureClearStandArea(voidcraft, found, ModBlocks.ITS_NOT_GRASS.get().defaultBlockState());
        }

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(120);
        player.changeDimension(voidcraft, fixedTeleporter(
                new Vec3(found.getX() + 0.5D, found.getY(), found.getZ() + 0.5D),
                player.getRandom().nextFloat() * 360.0F, 0.0F));
        voidcraft.playSound(null, found, ModSounds.VOIDCRAFT_BED_WAKE.get(), SoundSource.AMBIENT, 1.25F, 0.9F);
        player.displayClientMessage(Component.translatable("message.under_world.voidcraft_bed_random"), true);
        return true;
    }

    public static boolean wakeUpFromVoidcraft(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null || player.level() == overworld) return false;

        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        BlockPos bedPos = player.getRespawnDimension().equals(Level.OVERWORLD) ? player.getRespawnPosition() : null;
        BlockPos target = bedPos != null ? bedPos : data.getReturnPos(player.getUUID());
        if (target == null) {
            target = overworld.getSharedSpawnPos();
        }
        overworld.getChunkAt(target);
        BlockPos safePos = findSafeStandNear(overworld, target);
        if (safePos == null) {
            safePos = findUnderVoidTopSurfaceExit(overworld, target);
        }

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(120);
        player.changeDimension(overworld, fixedTeleporter(
                new Vec3(safePos.getX() + 0.5D, safePos.getY() + 0.1D, safePos.getZ() + 0.5D),
                player.getYRot(), player.getXRot()));
        overworld.playSound(null, safePos, ModSounds.VOIDCRAFT_BED_WAKE.get(), SoundSource.AMBIENT, 1.2F, 1.15F);
        player.displayClientMessage(Component.translatable("message.under_world.voidcraft_wake"), false);
        return true;
    }

    public static boolean sendToNetherAfterVoidPlayer(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        UnderWorldSavedData.get(server).consumePendingNetherWarp(player.getUUID());
        ServerLevel nether = server.getLevel(Level.NETHER);
        if (nether == null) return false;

        int baseX = 0;
        int baseZ = 0;
        nether.getChunkAt(new BlockPos(baseX, 64, baseZ));
        BlockPos safe = null;
        for (int r = 0; r <= 12 && safe == null; r += 2) {
            for (int y = 90; y >= 34 && safe == null; y--) {
                BlockPos cand = new BlockPos(baseX + r, y, baseZ);
                if (isSafeStandPos(nether, cand)) {
                    safe = cand;
                }
            }
        }
        if (safe == null) {
            safe = new BlockPos(baseX, 66, baseZ);
            ensureClearStandArea(nether, safe, Blocks.NETHERRACK.defaultBlockState());
        }

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(nether, fixedTeleporter(
                new Vec3(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D), player.getYRot(), 0.0F));
        nether.playSound(null, safe, ModSounds.VOID_PLAYER_KICK.get(), SoundSource.HOSTILE, 1.3F, 0.75F);
        player.displayClientMessage(Component.translatable("message.under_world.void_player_nether_warp"), false);
        return true;
    }

    // ------------------------------------------------------------------ v2.14.0

    /** Into the endless plain with the one house on the horizon. */
    public static boolean sendToHouseInPlains(ServerPlayer player) {
        return sendToSimple(player, HOUSE_IN_PLAINS,
                HouseInPlainsChunkGenerator.SPAWN_X + 0.5D,
                HouseInPlainsChunkGenerator.FLOOR_Y + 1.0D,
                HouseInPlainsChunkGenerator.SPAWN_Z + 6.5D,
                180.0F, "message.under_world.house_in_plains_entered");
    }

    /** Into the endless beige corridor. */
    public static boolean sendToSkyHouse(ServerPlayer player) {
        return sendToSimple(player, SKY_HOUSE,
                SkyHouseChunkGenerator.SPAWN_X + 0.5D,
                SkyHouseChunkGenerator.FLOOR_Y + 1.0D,
                SkyHouseChunkGenerator.SPAWN_Z + 0.5D,
                0.0F, "message.under_world.sky_house_entered");
    }

    /** Out of the Sky House the only way there is: through a smashed window into the sky. */
    public static boolean fallOutOfSkyHouse(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel skyCity = server.getLevel(SKY_CITY);
        if (skyCity == null) return false;
        BlockPos land = new BlockPos(SkyCityChunkGenerator.SPAWN_X,
                SkyCityChunkGenerator.getIslandTopY(SkyCityChunkGenerator.SPAWN_X,
                        SkyCityChunkGenerator.SPAWN_Z) + 1,
                SkyCityChunkGenerator.SPAWN_Z);
        skyCity.getChunkAt(land);
        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(skyCity, fixedTeleporter(
                new Vec3(land.getX() + 0.5D, land.getY(), land.getZ() + 0.5D), player.getYRot(), 0.0F));
        skyCity.playSound(null, land, ModSounds.SKY_CITY_WARP.get(), SoundSource.AMBIENT, 1.3F, 1.25F);
        player.displayClientMessage(Component.translatable("message.under_world.sky_house_fallen"), true);
        return true;
    }

    public static boolean sendToEndlessMountains(ServerPlayer player) {
        return sendToSimple(player, ENDLESS_MOUNTAINS,
                EndlessMountainsChunkGenerator.SPAWN_X + 0.5D,
                EndlessMountainsChunkGenerator.getSurfaceY(EndlessMountainsChunkGenerator.SPAWN_X,
                        EndlessMountainsChunkGenerator.SPAWN_Z) + 1.0D,
                EndlessMountainsChunkGenerator.SPAWN_Z + 0.5D,
                0.0F, "message.under_world.endless_mountains_entered");
    }

    public static boolean sendToEndlessMountainsFromCaves(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel caves = server.getLevel(INFINITE_CAVES);
        if (caves == null) return false;
        UnderWorldSavedData.get(server).saveReturnPos(player.getUUID(), player.blockPosition());
        return sendToEndlessMountains(player);
    }

    /** The red staircase in the clouds. */
    public static boolean sendToTeleporter(ServerPlayer player) {
        return sendToSimple(player, TELEPORTER,
                TeleporterStairsChunkGenerator.BASE_X + 0.5D,
                TeleporterStairsChunkGenerator.BASE_Y + 1.0D,
                TeleporterStairsChunkGenerator.BASE_Z + 0.5D,
                180.0F, "message.under_world.teleporter_entered");
    }

    /**
     * Falling off the staircase: you wake up at home.
     *
     * <p>Not a respawn, not a death - the bed simply catches you wherever it is.
     */
    public static boolean wakeUpInOwnBed(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) return false;
        BlockPos bed = player.getRespawnPosition();
        BlockPos land;
        if (bed != null && player.getRespawnDimension().equals(Level.OVERWORLD)) {
            land = bed.above();
        } else {
            land = server.overworld().getSharedSpawnPos().above();
        }
        overworld.getChunkAt(land);
        ensureClearStandArea(overworld, land, Blocks.GRASS_BLOCK.defaultBlockState());
        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(overworld, fixedTeleporter(
                new Vec3(land.getX() + 0.5D, land.getY(), land.getZ() + 0.5D), player.getYRot(), 0.0F));
        player.displayClientMessage(Component.translatable("message.under_world.teleporter_fell"), true);
        return true;
    }

    /** Shared implementation for the straightforward "go there and stand at this spot" warps. */
    private static boolean sendToSimple(ServerPlayer player, ResourceKey<Level> dimension,
                                        double x, double y, double z, float yaw, String messageKey) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) return false;
        ServerLevel dest = server.getLevel(dimension);
        if (dest == null || player.level() == dest) return false;
        BlockPos land = BlockPos.containing(x, y, z);
        dest.getChunkAt(land);
        ensureClearStandArea(dest, land, Blocks.GRASS_BLOCK.defaultBlockState());
        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(100);
        player.changeDimension(dest, fixedTeleporter(new Vec3(x, y, z), yaw, 0.0F));
        dest.playSound(null, land, ModSounds.FUN_WORLD_WARP.get(), SoundSource.AMBIENT, 1.15F, 1.0F);
        player.displayClientMessage(Component.translatable(messageKey), true);
        return true;
    }

    public static boolean sendToRandomDimension(ServerPlayer player) {
        ResourceKey<Level> current = player.level().dimension();
        List<Function<ServerPlayer, Boolean>> pool = new ArrayList<>();
        if (!current.equals(THE_FUN_WORLD)) pool.add(ModDimensions::sendToFunWorld);
        if (!current.equals(MAZE)) pool.add(ModDimensions::sendToMaze);
        if (!current.equals(THE_ERROR)) pool.add(ModDimensions::sendToError);
        if (!current.equals(THE_TIME)) pool.add(ModDimensions::sendToTime);
        if (!current.equals(THE_PLAINS)) pool.add(ModDimensions::sendToPlains);
        if (!current.equals(THE_WIND_OCEAN)) pool.add(ModDimensions::sendToWindOcean);
        if (!current.equals(THE_XP)) pool.add(ModDimensions::sendToXp);
        if (!current.equals(THE_BROWSER)) pool.add(ModDimensions::sendToBrowser);
        if (!current.equals(SKY_CITY)) pool.add(ModDimensions::sendToSkyCity);
        if (!current.equals(OLD_CITY)) pool.add(ModDimensions::sendToOldCity);
        if (!current.equals(UNDER_VOID)) pool.add(ModDimensions::sendToUnderVoid);
        if (!current.equals(THE_FREEDOM)) pool.add(ModDimensions::sendToFreedom);
        if (!current.equals(THE_PIPES_DREAMS)) pool.add(ModDimensions::sendToPipesDreams);
        if (!current.equals(THE_VOID)) pool.add(ModDimensions::sendToTheVoid);
        if (!current.equals(THE_OTHER_BRICK_WORLD)) pool.add(ModDimensions::sendToOtherBrickWorld);
        if (!current.equals(THE_CORAL_REEF)) pool.add(ModDimensions::sendToCoralReef);
        if (!current.equals(INFINITE_CAVES)) pool.add(ModDimensions::sendToInfiniteCaves);
        if (!current.equals(VOIDCRAFT)) pool.add(ModDimensions::sendToVoidcraft);
        if (!current.equals(THE_PLAYGROUND)) pool.add(ModDimensions::sendToPlayground);
        if (!current.equals(THE_HOUSE)) pool.add(ModDimensions::sendToTheHouse);
        if (!current.equals(THE_OFFICE)) pool.add(ModDimensions::sendToTheOffice);
        if (!current.equals(HOUSE_IN_PLAINS)) pool.add(ModDimensions::sendToHouseInPlains);
        if (!current.equals(SKY_HOUSE)) pool.add(ModDimensions::sendToSkyHouse);
        if (!current.equals(ENDLESS_MOUNTAINS)) pool.add(ModDimensions::sendToEndlessMountains);
        if (pool.isEmpty()) {
            return false;
        }
        int pick = player.getRandom().nextInt(pool.size());
        return pool.get(pick).apply(player);
    }

    public static boolean returnToOverworldFromNewDim(ServerPlayer player, String messageKey) {
        return returnToOverworldWithEffect(player, Component.translatable(messageKey),
                ModSounds.XP_STARTUP.get(), 1.2F, 1.0F);
    }

    private static boolean returnToOverworldWithEffect(ServerPlayer player, Component message,
                                                       SoundEvent sound, float volume, float pitch) {
        MinecraftServer server = player.getServer();
        if (server == null || player.isRemoved() || !player.isAlive()) {
            return false;
        }
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null || player.level() == overworld) {
            return false;
        }
        boolean fromUnderVoid = isUnderVoid(player.level()) || isTheVoid(player.level()) || isVoidcraft(player.level());
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        data.clearErrorReturnTimer(player.getUUID());
        BlockPos saved = data.getReturnPos(player.getUUID());
        BlockPos target = saved != null ? saved : overworld.getSharedSpawnPos();

        BlockPos safeTarget = fromUnderVoid
                ? findUnderVoidTopSurfaceExit(overworld, target)
                : findOffsetPortalSafeExit(overworld, target);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.setPortalCooldown(120);
        player.changeDimension(overworld, fixedTeleporter(new Vec3(safeTarget.getX() + 0.5D, safeTarget.getY(), safeTarget.getZ() + 0.5D), player.getYRot(), player.getXRot()));
        overworld.playSound(null, safeTarget, sound, SoundSource.AMBIENT, volume, pitch);
        player.displayClientMessage(message, false);
        return true;
    }

    /**
     * When exiting Under Void back to the Overworld, always place the player on the
     * very top Overworld surface (MOTION_BLOCKING_NO_LEAVES) 5-10 blocks away from the bedrock hole.
     */
    private static BlockPos findUnderVoidTopSurfaceExit(ServerLevel overworld, BlockPos holePos) {
        int[] radii = {7, 8, 6, 9, 10, 5};
        int[][] dirs = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        BlockPos fallback = null;
        for (int r : radii) {
            for (int[] d : dirs) {
                double len = Math.hypot(d[0], d[1]);
                int cx = holePos.getX() + (int) Math.round(r * d[0] / len);
                int cz = holePos.getZ() + (int) Math.round(r * d[1] / len);
                BlockPos col = new BlockPos(cx, 64, cz);
                overworld.getChunkAt(col);
                int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col).getY();
                hy = Math.max(overworld.getMinBuildHeight() + 8, Math.min(overworld.getMaxBuildHeight() - 4, hy));
                BlockPos candidate = new BlockPos(cx, hy, cz);
                if (fallback == null) {
                    fallback = candidate;
                }
                if (isSafeStandPos(overworld, candidate) && hasNoNearbyPortal(overworld, candidate, 3)) {
                    return candidate;
                }
            }
        }
        if (fallback == null) {
            int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, holePos.offset(7, 0, 0)).getY();
            fallback = new BlockPos(holePos.getX() + 7, Math.max(overworld.getMinBuildHeight() + 8, hy), holePos.getZ());
        }
        ensureSafeSurfaceFloor(overworld, fallback);
        return fallback;
    }

    /**
     * When exiting any other dimension back to the Overworld, spawn ~10 blocks away from
     * the saved entry portal so the player never lands right inside the portal trigger again.
     */
    private static BlockPos findOffsetPortalSafeExit(ServerLevel overworld, BlockPos entryPos) {
        int[] radii = {10, 11, 9, 12, 8};
        for (int r : radii) {
            for (int step = 0; step < 16; step++) {
                double angle = (Math.PI * 2.0D * step) / 16.0D;
                int cx = entryPos.getX() + (int) Math.round(Math.cos(angle) * r);
                int cz = entryPos.getZ() + (int) Math.round(Math.sin(angle) * r);
                overworld.getChunkAt(new BlockPos(cx, Math.max(64, entryPos.getY()), cz));

                // First try staying near the same elevation if entry was inside a building/cave
                for (int dy = 0; dy <= 5; dy++) {
                    int[] offsets = dy == 0 ? new int[]{0} : new int[]{dy, -dy};
                    for (int off : offsets) {
                        BlockPos local = new BlockPos(cx, entryPos.getY() + off, cz);
                        if (local.getY() > overworld.getMinBuildHeight() + 4 && local.getY() < overworld.getMaxBuildHeight() - 4
                                && isSafeStandPos(overworld, local)
                                && hasNoNearbyPortal(overworld, local, 3)) {
                            return local;
                        }
                    }
                }

                // Otherwise try top surface at this ~10-block offset
                int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(cx, 64, cz)).getY();
                hy = Math.max(overworld.getMinBuildHeight() + 4, Math.min(overworld.getMaxBuildHeight() - 4, hy));
                BlockPos top = new BlockPos(cx, hy, cz);
                if (isSafeStandPos(overworld, top) && hasNoNearbyPortal(overworld, top, 3)) {
                    return top;
                }
            }
        }
        // Fallback: surface 10 blocks East of entry
        BlockPos fbCol = new BlockPos(entryPos.getX() + 10, 64, entryPos.getZ());
        overworld.getChunkAt(fbCol);
        int hy = overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fbCol).getY();
        BlockPos fb = new BlockPos(fbCol.getX(), Math.max(overworld.getMinBuildHeight() + 6, hy), fbCol.getZ());
        ensureSafeSurfaceFloor(overworld, fb);
        return fb;
    }

    @Nullable
    private static BlockPos findSafeStandNear(ServerLevel level, BlockPos center) {
        if (isSafeStandPos(level, center)) {
            return center;
        }
        for (int r = 1; r <= 3; r++) {
            for (int dy = 0; dy <= 1; dy++) {
                int[] yOffsets = dy == 0 ? new int[]{0} : new int[]{1, -1};
                for (int yOff : yOffsets) {
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                            BlockPos cand = center.offset(dx, yOff, dz);
                            if (isSafeStandPos(level, cand)) {
                                return cand;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean isSafeStandPos(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        if (below.isAir() || !below.getFluidState().isEmpty() || below.is(Blocks.LAVA) || below.is(Blocks.FIRE)) {
            return false;
        }
        if (!below.isSolidRender(level, pos.below()) && below.getCollisionShape(level, pos.below()).isEmpty()) {
            return false;
        }
        return feet.getCollisionShape(level, pos).isEmpty()
                && feet.getFluidState().isEmpty()
                && head.getCollisionShape(level, pos.above()).isEmpty()
                && head.getFluidState().isEmpty();
    }

    private static boolean hasNoNearbyPortal(ServerLevel level, BlockPos pos, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    Block block = level.getBlockState(pos.offset(dx, dy, dz)).getBlock();
                    if (isPortalTriggerBlock(block)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean isPortalTriggerBlock(Block block) {
        return block == ModBlocks.MAZE_PORTAL.get()
                || block == ModBlocks.MAZE_TELEPORTER.get()
                || block == ModBlocks.TIME_PORTAL.get()
                || block == ModBlocks.PLAINS_PORTAL_GRASS.get()
                || block == ModBlocks.WIND_TURBINE_PORTAL.get()
                || block == ModBlocks.OIL_RIG_PORTAL.get()
                || block == ModBlocks.CHROME_PORTAL.get()
                || block == ModBlocks.BROWSER_EXIT_PORTAL.get()
                || block == ModBlocks.SKY_CLOUD_PORTAL.get()
                || block == ModBlocks.OLD_CITY_FUN_PORTAL.get()
                || block == ModBlocks.FREEDOM_PORTAL.get()
                || block == ModBlocks.PIPES_PORTAL.get()
                || block == ModBlocks.THE_VOID_EXIT_PORTAL.get()
                || block == ModBlocks.BRICK_WORLD_EXIT_PORTAL.get()
                || block == ModBlocks.CORAL_REEF_PORTAL.get()
                || block == ModBlocks.INFINITE_CAVES_PORTAL.get()
                || block == ModBlocks.CAVES_OLD_CITY_PORTAL.get()
                || block == ModBlocks.PLAYGROUND_PORTAL.get()
                || block == ModBlocks.PLAYGROUND_EXIT_PORTAL.get()
                || block == ModBlocks.HOUSE_PORTAL.get()
                || block == ModBlocks.OFFICE_PORTAL.get()
                || block == ModBlocks.HOUSE_GATE.get()
                || block == Blocks.NETHER_PORTAL
                || block == Blocks.END_PORTAL;
    }

    private static void ensureSafeSurfaceFloor(ServerLevel level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.isAir() || !below.getFluidState().isEmpty()) {
            level.setBlock(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        }
        if (!level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
        if (!level.getBlockState(pos.above()).isAir()) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void ensureClearStandArea(ServerLevel level, BlockPos pos, net.minecraft.world.level.block.state.BlockState floorBlock) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos below = pos.offset(dx, -1, dz);
                if (level.getBlockState(below).isAir()) {
                    level.setBlock(below, floorBlock, 3);
                }
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos clear = pos.offset(dx, dy, dz);
                    if (!level.getBlockState(clear).isAir()) {
                        level.setBlock(clear, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private static ITeleporter fixedTeleporter(Vec3 pos, float yaw, float pitch) {
        return new ITeleporter() {
            @Override
            public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float entityYaw,
                                      Function<Boolean, Entity> repositionEntity) {
                return repositionEntity.apply(false);
            }

            @Override
            public PortalInfo getPortalInfo(Entity entity, ServerLevel destWorld,
                                            Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return new PortalInfo(pos, Vec3.ZERO, yaw, pitch);
            }

            @Override
            public boolean playTeleportSound(ServerPlayer player, ServerLevel sourceWorld, ServerLevel destWorld) {
                return false;
            }
        };
    }
}
