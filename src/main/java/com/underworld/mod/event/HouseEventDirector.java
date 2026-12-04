package com.underworld.mod.event;

import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * The little nastinesses of v2.14.0, all of them "house" flavoured.
 *
 * <ul>
 *   <li><b>doors</b> - a door in The House slams open on its own, and something is behind it.</li>
 *   <li><b>chests</b> - a chest bursts open, lid thrown back, contents untouched.</li>
 * </ul>
 *
 * <p>Both are announcements, not attacks: nothing is taken, nothing is spawned that can hurt,
 * the world just makes a noise where a noise should not be.
 */
public final class HouseEventDirector {
    private HouseEventDirector() {}

    /** Called every 20 ticks from the main director. */
    public static void tick(MinecraftServer server) {
        ServerLevel house = server.getLevel(ModDimensions.THE_HOUSE);
        if (house != null && !house.players().isEmpty() && house.getRandom().nextInt(9) == 0) {
            slamOpenDoor(house);
        }
        ServerLevel office = server.getLevel(ModDimensions.THE_OFFICE);
        if (office != null && !office.players().isEmpty() && office.getRandom().nextInt(12) == 0) {
            burstChest(office);
        }
        ServerLevel skyHouse = server.getLevel(ModDimensions.SKY_HOUSE);
        if (skyHouse != null && !skyHouse.players().isEmpty() && skyHouse.getRandom().nextInt(14) == 0) {
            slamOpenDoor(skyHouse);
        }
    }

    /** Command entry: slam a door next to this player. */
    public static boolean forceDoorSlam(ServerLevel level, ServerPlayer player) {
        return slamOpenDoor(level, player);
    }

    /** Command entry: burst a chest next to this player. */
    public static boolean forceChestSlam(ServerLevel level, ServerPlayer player) {
        return burstChest(level, player);
    }

    /** Throws a door open somewhere within sight of a player. */
    private static void slamOpenDoor(ServerLevel level) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
        slamOpenDoor(level, player);
    }

    /** The actual slam, for one specific player. */
    private static boolean slamOpenDoor(ServerLevel level, ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 96; attempt++) {
            BlockPos pos = origin.offset(level.getRandom().nextInt(24) - 12,
                    level.getRandom().nextInt(6) - 2,
                    level.getRandom().nextInt(24) - 12);
            if (!(level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) {
                continue;
            }
            net.minecraft.world.level.block.state.BlockState state = level.getBlockState(pos);
            if (!state.hasProperty(net.minecraft.world.level.block.DoorBlock.OPEN)) {
                continue;
            }
            boolean open = state.getValue(net.minecraft.world.level.block.DoorBlock.OPEN);
            level.setBlock(pos, state.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, !open), 10);
            level.playSound(null, pos, !open ? ModSounds.DOOR_SLAM.get()
                            : net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN,
                    SoundSource.BLOCKS, 1.4F, !open ? 0.85F : 1.1F);
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    10, 0.3D, 0.4D, 0.3D, 0.01D);
            if (!open) {
                // the one that opened gets a very quiet whisper next to it
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMBIENT_CAVE.get(),
                        SoundSource.AMBIENT, 0.35F, 0.6F);
            }
            return true;
        }
        return false;
    }

    /** A chest lid flies open. Nothing disappears from it. */
    private static void burstChest(ServerLevel level) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer player = players.get(level.getRandom().nextInt(players.size()));
        burstChest(level, player);
    }

    /** The actual burst, for one specific player. */
    private static boolean burstChest(ServerLevel level, ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 96; attempt++) {
            BlockPos pos = origin.offset(level.getRandom().nextInt(20) - 10,
                    level.getRandom().nextInt(5) - 2,
                    level.getRandom().nextInt(20) - 10);
            if (!level.getBlockState(pos).is(Blocks.CHEST)) {
                continue;
            }
            level.playSound(null, pos, ModSounds.CHEST_SLAM.get(), SoundSource.BLOCKS, 1.3F, 0.9F);
            level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                    16, 0.35D, 0.25D, 0.35D, 0.02D);
            level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
            // the client shows the lid via the block event a chest normally sends
            level.blockEvent(pos, level.getBlockState(pos).getBlock(), 1, 1);
            return true;
        }
        return false;
    }
}
