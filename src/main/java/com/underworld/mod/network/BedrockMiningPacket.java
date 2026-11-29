package com.underworld.mod.network;

import com.underworld.mod.event.UnderWorldEventDirector;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BedrockMiningPacket {
    public static final int ACTION_START = 0;
    public static final int ACTION_ABORT = 1;
    public static final int ACTION_COMPLETE = 2;

    private final BlockPos pos;
    private final int action;

    public BedrockMiningPacket(BlockPos pos, int action) {
        this.pos = pos;
        this.action = action;
    }

    public static void encode(BedrockMiningPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.action);
    }

    public static BedrockMiningPacket decode(FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        int action = buffer.readVarInt();
        return new BedrockMiningPacket(pos, action);
    }

    public static void handle(BedrockMiningPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                UnderWorldEventDirector.handleBedrockMiningPacket(sender, packet.pos, packet.action);
            }
        });
        context.setPacketHandled(true);
    }
}
