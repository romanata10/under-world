package com.underworld.mod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * A desktop scare: the server tells one client to break out of Minecraft and paint something on
 * the whole monitor.
 *
 * <p>Everything the client needs to know is here - which event, how long it lasts, and one string
 * of payload (a player name for the Notepad note, nothing for the rest) - so a dedicated server
 * can drive the whole thing without ever knowing how the effect is drawn.
 */
public class DesktopEventPacket {
    /** The event ids, kept in one place so the command, the director and the client agree. */
    public static final int NOTEPAD = 0;
    public static final int ERROR_STORM = 1;
    public static final int GO_AWAY = 2;
    public static final int HELLO = 3;

    private final int event;
    private final int durationTicks;
    private final String payload;

    public DesktopEventPacket(int event, int durationTicks, String payload) {
        this.event = event;
        this.durationTicks = durationTicks;
        this.payload = payload == null ? "" : payload;
    }

    public int event() {
        return this.event;
    }

    public int durationTicks() {
        return this.durationTicks;
    }

    public String payload() {
        return this.payload;
    }

    public static void encode(DesktopEventPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.event);
        buffer.writeVarInt(packet.durationTicks);
        buffer.writeUtf(packet.payload, 200);
    }

    public static DesktopEventPacket decode(FriendlyByteBuf buffer) {
        return new DesktopEventPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(200));
    }

    public static void handle(DesktopEventPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.underworld.mod.client.desktop.DesktopEventClient
                        .begin(packet.event, packet.durationTicks, packet.payload)));
        context.setPacketHandled(true);
    }
}
