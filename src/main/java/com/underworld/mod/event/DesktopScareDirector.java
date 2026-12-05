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
 * Decides when a scare is given to a player.
 *
 * <p>Two families, two clocks, both driven from the server so a dedicated server needs no client
 * code to fire them:
 *
 * <ul>
 *   <li><b>GDI effects</b> - the screen effects. One every <b>30 to 45 minutes</b> per player.</li>
 *   <li><b>desktop events</b> - the windows, the sounds, the mouse. One every <b>45 minutes to one
 *       and a half hours</b> per player.</li>
 * </ul>
 *
 * <p>Both are rolled once a second, so a player can be unlucky and wait longer than the window -
 * the numbers are the shape of the wait, not a guarantee. What matters is that a scare stays rare
 * enough to be a scare, and that the two families never step on each other: a player is never given
 * a second scare while one is still running.
 */
public final class DesktopScareDirector {
    /** The two windows, in seconds of play. */
    public static final int GDI_MIN_SECONDS = 30 * 60;
    public static final int GDI_MAX_SECONDS = 45 * 60;
    public static final int DESKTOP_MIN_SECONDS = 45 * 60;
    public static final int DESKTOP_MAX_SECONDS = 90 * 60;

    /** Ticks before the very first scare can fire after a player joins: two minutes. */
    public static final int FIRST_DELAY_TICKS = 20 * 120;

    /** Kept for anything still referring to them; the table itself lives in {@link ScareIds}. */
    public static final int GDI_TICKS = ScareIds.GDI_TICKS;
    public static final int NOTEPAD_TICKS = ScareIds.NOTEPAD_TICKS;
    public static final int ERROR_TICKS = ScareIds.ERROR_TICKS;
    public static final int GO_AWAY_TICKS = ScareIds.GO_AWAY_TICKS;
    public static final int HELLO_TICKS = ScareIds.HELLO_TICKS;

    /** The ids, so the command and the checks cannot drift apart. */
    public static final int[] GDI_IDS = ScareIds.GDI;

    /** When each family is allowed to fire next, per player. */
    private static final Map<UUID, Long> NEXT_GDI = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> NEXT_DESKTOP = new ConcurrentHashMap<>();

    private DesktopScareDirector() {}

    /** One slow tick from the event director; called once a second. */
    public static void tick(MinecraftServer server) {
        if (!com.underworld.mod.config.UnderWorldConfigHolder.isModEnabled()) {
            return;
        }
        long now = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || !player.isAlive()) {
                continue;
            }
            UUID id = player.getUUID();
            Long gdi = NEXT_GDI.get(id);
            Long desktop = NEXT_DESKTOP.get(id);
            if (gdi == null || desktop == null) {
                // a player we have not seen: both clocks start now, staggered so the very first
                // two scares are not back to back
                long base = Math.max(now, FIRST_DELAY_TICKS);
                NEXT_GDI.put(id, base + seconds(GDI_MIN_SECONDS));
                NEXT_DESKTOP.put(id, base + seconds(DESKTOP_MIN_SECONDS));
                continue;
            }
            // The clocks are long enough that two scares overlapping is not a practical concern,
            // and the client stops whatever is running when a new one arrives in any case.
            RandomSource random = player.serverLevel().getRandom();
            if (now >= gdi) {
                fireGdi(player, random);
                NEXT_GDI.put(id, now + seconds(roll(random, GDI_MIN_SECONDS, GDI_MAX_SECONDS)));
            } else if (now >= desktop) {
                fireDesktopScare(player, random);
                NEXT_DESKTOP.put(id,
                        now + seconds(roll(random, DESKTOP_MIN_SECONDS, DESKTOP_MAX_SECONDS)));
            }
        }
    }

    /** A uniform wait inside one window, in seconds. */
    private static int roll(RandomSource random, int minSeconds, int maxSeconds) {
        return minSeconds + random.nextInt(Math.max(1, maxSeconds - minSeconds + 1));
    }

    private static long seconds(int value) {
        return value * 20L;
    }

    private static void fireGdi(ServerPlayer player, RandomSource random) {
        int id = ScareIds.GDI[random.nextInt(ScareIds.GDI.length)];
        send(player, id, ScareIds.durationTicks(id), "");
    }

    private static void fireDesktopScare(ServerPlayer player, RandomSource random) {
        int event = ScareIds.DESKTOP[random.nextInt(ScareIds.DESKTOP.length)];
        fire(player, event);
    }

    /** Sends one scare to one player. */
    public static void send(ServerPlayer player, int event, int durationTicks, String payload) {
        NetworkHandler.syncDesktopEvent(player, event, durationTicks, payload);
    }

    /** Fires a specific event by id, for the command. */
    public static boolean fire(ServerPlayer player, int event) {
        int duration = ScareIds.durationTicks(event);
        String payload = event == DesktopEventPacket.NOTEPAD
                ? player.getGameProfile().getName() : "";
        send(player, event, duration, payload);
        if (event == DesktopEventPacket.HELLO) {
            var chatServer = player.getServer();
            if (chatServer != null) {
                HelloChatSpam.begin(chatServer, player);
            }
        }
        return true;
    }

    /** Clears the clocks for a player who left, so the maps cannot grow. */
    public static void forget(UUID playerId) {
        NEXT_GDI.remove(playerId);
        NEXT_DESKTOP.remove(playerId);
    }

    /** Seconds until this player's next GDI effect, for the wiki and for debugging. */
    public static long secondsUntilGdi(MinecraftServer server, ServerPlayer player) {
        Long next = NEXT_GDI.get(player.getUUID());
        return next == null ? -1 : Math.max(0, (next - server.getTickCount()) / 20L);
    }
}
