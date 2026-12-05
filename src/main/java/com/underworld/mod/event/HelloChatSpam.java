package com.underworld.mod.event;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The "hello" scare: for four seconds the chat fills with fake players joining.
 *
 * <p>Deliberately <b>not</b> real players: nothing is added to the tab list, no player object is
 * created, and no packet pretends somebody logged in. The lines are ordinary chat messages with
 * the join format, which is enough - the player reads "xxxx1234 joined the game" twenty times and
 * then, at the end, a single "im see you". That keeps it harmless for a real server while still
 * being exactly as unsettling as the reference asks for.
 */
public final class HelloChatSpam {
    /** How long the spam runs. */
    public static final int DURATION_TICKS = 20 * 4;
    /** One name every this many ticks: twenty names in four seconds. */
    private static final int STEP_TICKS = 4;
    /** With this many ticks left, the burst ends with the single line "im see you". */
    private static final int LAST_WORDS_TICKS = 8;

    private static final List<Pending> PENDING = new ArrayList<>();

    private record Pending(MinecraftServer server, UUID target, int remaining, int nextIn,
                           RandomSource random) {
    }

    private HelloChatSpam() {}

    /** Starts a four-second burst of fake joins for one player. */
    public static void begin(MinecraftServer server, ServerPlayer player) {
        synchronized (PENDING) {
            PENDING.removeIf(p -> p.target().equals(player.getUUID()));
            PENDING.add(new Pending(server, player.getUUID(), DURATION_TICKS, 0,
                    server.overworld().getRandom()));
        }
    }

    /**
     * Starts the burst for this client when the scare was fired locally.
     *
     * <p>The client classes never appear in this file's bytecode - the call goes through
     * {@code DistExecutor} - so this class still loads on a dedicated server.
     */
    public static void beginLocal() {
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> com.underworld.mod.client.desktop.LocalHello::begin);
    }

    /** Called every server tick from the director. */
    public static void tick(MinecraftServer server) {
        List<Pending> ready = new ArrayList<>();
        synchronized (PENDING) {
            if (PENDING.isEmpty()) {
                return;
            }
            for (int i = PENDING.size() - 1; i >= 0; i--) {
                Pending p = PENDING.get(i);
                if (p.server() != server) {
                    continue;
                }
                int remaining = p.remaining() - 1;
                int nextIn = p.nextIn() - 1;
                if (remaining < 0) {
                    PENDING.remove(i);
                    continue;
                }
                if (nextIn > 0) {
                    PENDING.set(i, new Pending(p.server(), p.target(), remaining, nextIn, p.random()));
                    continue;
                }
                PENDING.set(i, new Pending(p.server(), p.target(), remaining, STEP_TICKS, p.random()));
                ready.add(p);
            }
        }
        for (Pending p : ready) {
            ServerPlayer target = server.getPlayerList().getPlayer(p.target());
            if (target == null) {
                continue;
            }
            if (p.remaining() <= LAST_WORDS_TICKS) {
                // the last line of the whole thing
                if (p.remaining() == LAST_WORDS_TICKS) {
                    target.sendSystemMessage(Component.literal("<" + fakeName(p.random())
                            + "> im see you").withStyle(net.minecraft.ChatFormatting.GRAY));
                }
                continue;
            }
            target.sendSystemMessage(Component.literal(fakeName(p.random())
                    + " joined the game").withStyle(net.minecraft.ChatFormatting.YELLOW));
        }
    }

    private static String fakeName(RandomSource random) {
        // a 4-8 letter handle then 1-5 digits, e.g. "qwrtb" or "kasemvnt12"
        int letters = 4 + random.nextInt(5);
        int digits = 1 + random.nextInt(5);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < letters; i++) {
            sb.append((char) ('a' + random.nextInt(26)));
        }
        for (int i = 0; i < digits; i++) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }

    /** Drops everything for a player who left. */
    public static void forget(UUID playerId) {
        synchronized (PENDING) {
            PENDING.removeIf(p -> p.target().equals(playerId));
        }
    }
}
