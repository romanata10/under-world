package com.underworld.mod.client.desktop;

import com.underworld.mod.event.HelloChatSpam;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * The client-only glue for {@link HelloChatSpam#beginLocal()}.
 *
 * <p>Lives on the client side so the server-side class stays loadable on a dedicated server: in
 * single player there is a server object right here in this JVM, and the burst can go through the
 * normal chat path; anywhere else it falls back to printing into the local chat.
 */
public final class LocalHello {
    private LocalHello() {}

    public static void begin() {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        ServerPlayer self = mc.player == null ? null : mc.player.getGameProfile() == null ? null
                : server == null ? null : server.getPlayerList().getPlayer(mc.player.getUUID());
        if (server != null && self != null) {
            HelloChatSpam.begin(server, self);
        } else {
            com.underworld.mod.event.ClientChatBurst.begin();
        }
    }
}
