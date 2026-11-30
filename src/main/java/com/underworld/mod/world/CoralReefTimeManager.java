package com.underworld.mod.world;

import com.underworld.mod.config.UnderWorldConfigHolder;
import com.underworld.mod.network.NetworkHandler;
import com.underworld.mod.registry.ModDimensions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;

import javax.annotation.Nullable;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Independent 2x-speed day/night clock for the Coral Reef dimension.
 */
public final class CoralReefTimeManager {
    public static final int SPEED_MULTIPLIER = 2;

    private static volatile long serverCoralReefDayTime = 1000L;
    private static volatile WeakReference<MinecraftServer> activeServer = new WeakReference<>(null);
    private static final List<WeakReference<Object>> CORAL_REEF_LEVEL_DATA = new ArrayList<>();

    private CoralReefTimeManager() {}

    public static void registerCoralReefData(@Nullable Object levelData) {
        if (levelData == null) {
            return;
        }
        synchronized (CORAL_REEF_LEVEL_DATA) {
            Iterator<WeakReference<Object>> it = CORAL_REEF_LEVEL_DATA.iterator();
            while (it.hasNext()) {
                Object existing = it.next().get();
                if (existing == null) {
                    it.remove();
                } else if (existing == levelData) {
                    return;
                }
            }
            CORAL_REEF_LEVEL_DATA.add(new WeakReference<>(levelData));
        }
    }

    public static boolean isCoralReefData(@Nullable Object levelData) {
        if (levelData == null) {
            return false;
        }
        synchronized (CORAL_REEF_LEVEL_DATA) {
            for (int i = 0, n = CORAL_REEF_LEVEL_DATA.size(); i < n; i++) {
                if (CORAL_REEF_LEVEL_DATA.get(i).get() == levelData) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void bindServer(MinecraftServer server) {
        activeServer = new WeakReference<>(server);
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        serverCoralReefDayTime = data.getCoralReefDayTime();
    }

    public static void unbindServer() {
        activeServer = new WeakReference<>(null);
        serverCoralReefDayTime = 1000L;
        synchronized (CORAL_REEF_LEVEL_DATA) {
            CORAL_REEF_LEVEL_DATA.clear();
        }
    }

    public static long getServerDayTime() {
        return serverCoralReefDayTime;
    }

    public static void setServerDayTime(long newTime) {
        long clamped = Math.max(0L, newTime);
        serverCoralReefDayTime = clamped;
        MinecraftServer server = activeServer.get();
        if (server != null) {
            UnderWorldSavedData.get(server).setCoralReefDayTime(clamped);
            syncToCoralReefPlayers(server);
        }
    }

    public static void tickServer(MinecraftServer server) {
        activeServer = new WeakReference<>(server);
        ServerLevel reefLevel = server.getLevel(ModDimensions.THE_CORAL_REEF);
        if (reefLevel == null) {
            return;
        }

        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        long current = data.getCoralReefDayTime();
        int mult = Math.max(1, UnderWorldConfigHolder.getCoralReefTimeSpeedMultiplier());
        if (reefLevel.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            current += mult;
            data.setCoralReefDayTime(current);
        }
        serverCoralReefDayTime = current;
        reefLevel.updateSkyBrightness();

        if (server.getTickCount() % 20 == 0 && !reefLevel.players().isEmpty()) {
            syncToCoralReefPlayers(server);
        }
    }

    public static void syncToPlayer(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        UnderWorldSavedData data = UnderWorldSavedData.get(server);
        serverCoralReefDayTime = data.getCoralReefDayTime();
        int mult = Math.max(1, UnderWorldConfigHolder.getCoralReefTimeSpeedMultiplier());
        NetworkHandler.syncCoralReefTimeToPlayer(player, serverCoralReefDayTime, mult);
    }

    public static void syncToCoralReefPlayers(@Nullable MinecraftServer server) {
        if (server == null) {
            return;
        }
        ServerLevel reefLevel = server.getLevel(ModDimensions.THE_CORAL_REEF);
        if (reefLevel == null || reefLevel.players().isEmpty()) {
            return;
        }
        int mult = Math.max(1, UnderWorldConfigHolder.getCoralReefTimeSpeedMultiplier());
        for (ServerPlayer player : reefLevel.players()) {
            NetworkHandler.syncCoralReefTimeToPlayer(player, serverCoralReefDayTime, mult);
        }
    }
}
