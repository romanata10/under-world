package com.underworld.mod.client.desktop;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** One client tick of the desktop scares: advances the timers and closes finished windows. */
public final class DesktopEventTick {
    private DesktopEventTick() {}

    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        DesktopEventClient.tick();
    }
}
