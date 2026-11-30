package com.underworld.mod.network;

import com.underworld.mod.client.ClientCoralReefTimeHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CoralReefTimeSyncPacket {
    private final long dayTime;
    private final int speedMultiplier;

    public CoralReefTimeSyncPacket(long dayTime, int speedMultiplier) {
        this.dayTime = dayTime;
        this.speedMultiplier = speedMultiplier;
    }

    public static void encode(CoralReefTimeSyncPacket pkt, FriendlyByteBuf buf) {
        buf.writeVarLong(pkt.dayTime);
        buf.writeVarInt(pkt.speedMultiplier);
    }

    public static CoralReefTimeSyncPacket decode(FriendlyByteBuf buf) {
        return new CoralReefTimeSyncPacket(buf.readVarLong(), buf.readVarInt());
    }

    public static void handle(CoralReefTimeSyncPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientCoralReefTimeHandler.handleSync(pkt.dayTime, pkt.speedMultiplier)));
        ctx.setPacketHandled(true);
    }
}
