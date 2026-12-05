package com.underworld.mod.client.desktop;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** One client tick of the desktop scares: advances the timers and closes finished windows. */
public final class DesktopEventTick {
    private static boolean warmed;

    private DesktopEventTick() {}

    /** True once per session: the desktop is probed in the background after a world loads. */
    @SubscribeEvent
    public static void onClientTickStart(final TickEvent.ClientTickEvent event) {
        if (warmed || event.phase != TickEvent.Phase.END) {
            return;
        }
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        warmed = true;
        DesktopEventClient.warmUp();
    }

    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        // the window takeovers are also driven by their own timers, so a minimised window still
        // gets restored even if this tick is throttled
        DesktopEventClient.tick();
        com.underworld.mod.event.ClientChatBurst.tick();
    }
}
