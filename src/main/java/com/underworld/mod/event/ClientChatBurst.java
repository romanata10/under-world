package com.underworld.mod.event;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The chat half of the "hello" scare, on the client alone.
 *
 * <p>Used when the scare was fired locally and there is no single player server to ask: on a
 * server, or from the main menu. The lines are printed into the local chat exactly as the server
 * would print them - fake joins in the normal format, then the single "im see you" - so the event
 * looks the same no matter which side started it.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientChatBurst {
    private static final int STEP_TICKS = 4;
    private static final int DURATION_TICKS = 20 * 4;
    private static final List<String> QUEUE = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static int tickCounter;
    private static boolean running;

    private ClientChatBurst() {}

    /** Fills the queue with twenty fake joins and starts the timer. */
    public static void begin() {
        synchronized (QUEUE) {
            QUEUE.clear();
            long seed = System.nanoTime();
            Random names = new Random(seed);
            for (int i = 0; i < DURATION_TICKS / STEP_TICKS - 1; i++) {
                QUEUE.add(fakeName(names));
            }
            QUEUE.add("im see you");
            tickCounter = 0;
            running = true;
        }
    }

    /** One client tick; called from the scare ticker. */
    public static void tick() {
        if (!running) {
            return;
        }
        String line;
        boolean last;
        synchronized (QUEUE) {
            if (QUEUE.isEmpty()) {
                running = false;
                return;
            }
            if (tickCounter++ % STEP_TICKS != 0) {
                return;
            }
            line = QUEUE.remove(0);
            last = QUEUE.isEmpty();
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            running = false;
            return;
        }
        String text = last ? line : line + " joined the game";
        mc.gui.getChat().addMessage(Component.literal(text));
    }

    public static void stop() {
        synchronized (QUEUE) {
            QUEUE.clear();
            running = false;
        }
    }

    /** 4-8 letters, then 1-5 digits: the names of the strangers. */
    private static String fakeName(Random random) {
        StringBuilder sb = new StringBuilder();
        int letters = 4 + random.nextInt(5);
        for (int i = 0; i < letters; i++) {
            sb.append((char) ('a' + RANDOM.nextInt(26)));
        }
        int digits = 1 + random.nextInt(5);
        for (int i = 0; i < digits; i++) {
            sb.append((char) ('0' + RANDOM.nextInt(10)));
        }
        return sb.toString();
    }
}
