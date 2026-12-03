package com.underworld.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Whether flowers are currently in their night look.
 *
 * <p>Working this out from the level inside every flower render was a per-flower, per-frame
 * modulo plus a range check - and there are thousands of flowers. The answer is the same for
 * all of them, so it is computed once per client tick and read as a boolean afterwards.
 */
public final class FunFlowerClientState {
    private static volatile boolean nightLook = false;

    private FunFlowerClientState() {}

    /** Called once per client tick. */
    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            nightLook = false;
            return;
        }
        long time = level.getDayTime() % 24000L;
        nightLook = time >= 12500L && time <= 23500L;
    }

    /** Cached answer, safe to read from the render thread. */
    public static boolean isNightLook() {
        return nightLook;
    }

    public static void reset() {
        nightLook = false;
    }
}
