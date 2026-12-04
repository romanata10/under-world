package com.underworld.mod.client;

import com.underworld.mod.registry.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Writes the rare v2.14.0 structures into the world as the player explores.
 *
 * <p>Client-side on purpose: the barn in the Fun World, the basement in Sky City and the
 * hill portals only have to exist where somebody can walk up to them, and doing it here means
 * no world regeneration and no server round-trips. Each chunk is touched exactly once.
 */
public final class ClientStructureHandler {
    private static final Set<Long> DONE = new HashSet<>();
    /** Client levels don't expose the world seed; a fixed one keeps the layouts stable. */
    private static final long SEED = 0x51A7F9C3L;

    private ClientStructureHandler() {}

    @SubscribeEvent
    public static void onChunkLoad(final ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ClientLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        decorate(level, chunk);
    }

    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.isPaused()) {
            return;
        }
        if (mc.player.tickCount % 20 != 0) {
            return;
        }
        ChunkPos center = new ChunkPos(mc.player.blockPosition());
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                LevelChunk chunk = mc.level.getChunk(center.x + dx, center.z + dz);
                decorate(mc.level, chunk);
            }
        }
    }

    private static void decorate(ClientLevel level, LevelChunk chunk) {
        if (chunk == null) {
            return;
        }
        // Only the dimensions that actually have rare structures
        boolean interesting = ModDimensions.isFunWorld(level) || ModDimensions.isSkyCity(level)
                || ModDimensions.isInfiniteCaves(level) || level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD);
        if (!interesting) {
            return;
        }
        long key = key(level.dimension().location().toString(), chunk.getPos().x, chunk.getPos().z);
        if (!DONE.add(key)) {
            return;
        }
        RareStructureDecorator.decorate(chunk, SEED);
    }

    private static long key(String dimension, int x, int z) {
        return ((long) dimension.hashCode() << 40) ^ ((long) x << 20) ^ (z & 0xFFFFFL);
    }
}
