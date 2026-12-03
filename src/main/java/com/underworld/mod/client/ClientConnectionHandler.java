package com.underworld.mod.client;

import com.underworld.mod.client.hud.ClientTruthHudState;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientConnectionHandler {
    private ClientConnectionHandler() {}

    @SubscribeEvent
    public static void onClientLogout(final ClientPlayerNetworkEvent.LoggingOut event) {
        ClientTruthHudState.reset();
        ClientFunWorldTimeHandler.reset();
        ClientCoralReefTimeHandler.reset();
        FunFlowerClientState.reset();
    }

    /** Flowers share one day/night answer, computed once a tick instead of per flower. */
    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            FunFlowerClientState.tick();
        }
    }
}
