package com.underworld.mod.event;

import com.underworld.mod.network.DesktopEventPacket;
import com.underworld.mod.network.NetworkHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decides when a scare leaves Minecraft and paints on the player's desktop.
 *
 * <p>Two families, and both are driven from here so a dedicated server needs no client code to
 * fire them:
 *
 * <ul>
 *   <li><b>GDI effects</b> (ids 10-16): the tunnel, the melt, the colour inversion, the rain of
 *       Minecraft icons, the rainbow wash, the spinning screen and the shatter. Short, four to
 *       six seconds, and they never repeat back to back.</li>
 *   <li><b>window scares</b> (ids 0-3): Notepad typing your name, a storm of explorer.exe errors,
 *       the red GO AWAY with the repeating ding, and the quiet little "hello" that turns into a
 *       chat full of strangers.</li>
 * </ul>
 *
 * <p>Each player gets at most one scare at a time, with a long gap afterwards. The whole family is
 * rare on purpose: a scare that fires every minute stops being a scare.
 */
public final class DesktopScareDirector {
    /** Ticks between two scares for the same player: about six minutes. */
    public static final int GAP_TICKS = 20 * 60 * 6;
    /** Ticks before the very first scare can fire after a player joins. */
    public static final int FIRST_DELAY_TICKS = 20 * 90;
    /** Duration of each GDI effect, in ticks. */
    public static final int GDI_TICKS = 20 * 5;
    /** Duration of the four window scares, in ticks. */
    public static final int NOTEPAD_TICKS = 20 * 13;
    public static final int ERROR_TICKS = 20 * 9;
    public static final int GO_AWAY_TICKS = 20 * 4;
    public static final int HELLO_TICKS = 20 * 4;

    private static final Map<UUID, Long> LAST_SCARE = new ConcurrentHashMap<>();

    /** The ids, so the command and the checks cannot drift apart. */
    public static final int[] GDI_IDS = {10, 11, 12, 13, 14, 15, 16};

    private DesktopScareDirector() {}

    /** One slow tick from the event director. */
    public static void tick(MinecraftServer server) {
        if (!com.underworld.mod.config.UnderWorldConfigHolder.isModEnabled()) {
            return;
        }
        long now = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || !player.isAlive()) {
                continue;
            }
            Long last = LAST_SCARE.get(player.getUUID());
            long since = last == null ? now : now - last;
            if (since < (last == null ? FIRST_DELAY_TICKS : GAP_TICKS)) {
                continue;
            }
            RandomSource random = player.serverLevel().getRandom();
            // 1 in 400 checks; the check runs once a second, so roughly one scare per player
            // every seven minutes on top of the gap above
            if (random.nextInt(400) != 0) {
                continue;
            }
            // the window scares are the rarer half: three out of four scares are a GDI effect
            if (random.nextInt(4) == 0) {
                fireWindowScare(player, random);
            } else {
                fireGdi(player, random);
            }
            LAST_SCARE.put(player.getUUID(), now);
        }
    }

    private static void fireGdi(ServerPlayer player, RandomSource random) {
        int id = GDI_IDS[random.nextInt(GDI_IDS.length)];
        send(player, id, GDI_TICKS, "");
    }

    private static void fireWindowScare(ServerPlayer player, RandomSource random) {
        int event = switch (random.nextInt(4)) {
            case 0 -> DesktopEventPacket.NOTEPAD;
            case 1 -> DesktopEventPacket.ERROR_STORM;
            case 2 -> DesktopEventPacket.GO_AWAY;
            default -> DesktopEventPacket.HELLO;
        };
        // fire() also starts the chat burst of the hello scare, so there is one code path
        fire(player, event);
    }

    /** Sends one scare to one player. */
    public static void send(ServerPlayer player, int event, int durationTicks, String payload) {
        NetworkHandler.syncDesktopEvent(player, event, durationTicks, payload);
    }

    /** Fires a specific event by id, for the command. */
    public static boolean fire(ServerPlayer player, int event) {
        int duration = switch (event) {
            case DesktopEventPacket.NOTEPAD -> NOTEPAD_TICKS;
            case DesktopEventPacket.ERROR_STORM -> ERROR_TICKS;
            case DesktopEventPacket.GO_AWAY -> GO_AWAY_TICKS;
            case DesktopEventPacket.HELLO -> HELLO_TICKS;
            default -> GDI_TICKS;
        };
        String payload = event == DesktopEventPacket.NOTEPAD
                ? player.getGameProfile().getName() : "";
        send(player, event, duration, payload);
        if (event == DesktopEventPacket.HELLO) {
            var chatServer = player.getServer();
            if (chatServer != null) {
                HelloChatSpam.begin(chatServer, player);
            }
        }
        var cmdLevel = player.serverLevel();
        if (cmdLevel != null) {
            LAST_SCARE.put(player.getUUID(), cmdLevel.getGameTime());
        }
        return true;
    }

    /** Clears the per-player cooldown (used when a player leaves, so the map cannot grow). */
    public static void forget(UUID playerId) {
        LAST_SCARE.remove(playerId);
    }
}
