package com.underworld.mod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Tells the client that the moon has opened an eye tonight. */
public class MoonEyeSyncPacket {
    private final boolean open;

    public MoonEyeSyncPacket(boolean open) {
        this.open = open;
    }

    public static void encode(MoonEyeSyncPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.open);
    }

    public static MoonEyeSyncPacket decode(FriendlyByteBuf buffer) {
        return new MoonEyeSyncPacket(buffer.readBoolean());
    }

    public static void handle(MoonEyeSyncPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.underworld.mod.client.dimension.MoonEyeRenderer.setOpen(packet.open)));
        context.setPacketHandled(true);
    }
}
