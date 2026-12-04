package com.underworld.mod.world;

import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.world.dimension.FunWorldChunkGenerator;
import com.underworld.mod.world.dimension.HouseChunkGenerator;
import com.underworld.mod.world.dimension.InfiniteCavesChunkGenerator;
import com.underworld.mod.world.dimension.SkyCityChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.Set;

/**
 * The rare structures of v2.14.0, placed into the live world.
 *
 * <p>They are written by the server as players explore rather than by the chunk generator, so
 * an existing world gets them too - nothing has to be regenerated. Each chunk is decorated at
 * most once per session, and only chunks that are already loaded are touched.
 *
 * <ul>
 *   <li>Fun World: a red barn with a door into the endless plain.</li>
 *   <li>Sky City: a little house with a basement, and a window full of sky in its far wall.</li>
 *   <li>Overworld: a grassy hill with a stone mouth that leads to the endless mountains.</li>
 *   <li>Infinite Caves: a mossy gate into the mountains.</li>
 *   <li>The House: a smashed window with blue sky behind it.</li>
 * </ul>
 */
public final class RareStructures {
    private static final Set<Long> DONE = new HashSet<>();

    private RareStructures() {}

    public static void tick(ServerLevel level) {
        if (level.players().isEmpty()) {
            return;
        }
        for (net.minecraft.server.level.ServerPlayer player : level.players()) {
            ChunkPos center = new ChunkPos(player.blockPosition());
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int cx = center.x + dx;
                    int cz = center.z + dz;
                    long key = key(level, cx, cz);
                    if (DONE.contains(key)) {
                        continue;
                    }
                    LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                    if (chunk == null) {
                        continue;
                    }
                    DONE.add(key);
                    decorate(level, cx, cz);
                }
            }
        }
    }

    private static long key(ServerLevel level, int cx, int cz) {
        return ((long) level.dimension().location().toString().hashCode() << 42)
                ^ ((long) cx << 21) ^ (cz & 0x1FFFFFL);
    }

    private static void decorate(ServerLevel level, int cx, int cz) {
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 0x9E3779B97F4A7C15L
                + cz * 0x2545F4914F6CDD1DL));
        if (ModDimensions.isFunWorld(level)) {
            barnInFunWorld(level, cx, cz, rng);
        } else if (ModDimensions.isSkyCity(level)) {
            basementInSkyCity(level, cx, cz, rng);
        } else if (ModDimensions.isInfiniteCaves(level)) {
            mountainGateInCaves(level, cx, cz, rng);
        } else if (ModDimensions.isTheHouse(level)) {
            brokenWindowInHouse(level, cx, cz, rng);
        } else if (level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            hillPortalInOverworld(level, cx, cz, rng);
        }
    }

    private static void put(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
    }

    // ------------------------------------------------------------------ Fun World barn

    private static void barnInFunWorld(ServerLevel level, int cx, int cz, RandomSource rng) {
        if (rng.nextInt(220) != 0) {
            return;
        }
        int minX = cx * 16;
        int minZ = cz * 16;
        int surface = FunWorldChunkGenerator.getSurfaceY(minX + 8, minZ + 8);
        BlockPos base = new BlockPos(minX + 4, surface + 1, minZ + 4);
        BlockState wall = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState trim = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        BlockState portal = ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState();

        for (int dx = 0; dx <= 7; dx++) {
            for (int dz = 0; dz <= 7; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 7 || dz == 0 || dz == 7;
                    if (dy == 0) {
                        put(level, pos, Blocks.OAK_PLANKS.defaultBlockState());
                    } else if (dy == 5) {
                        put(level, pos, roof);
                    } else if (edge) {
                        boolean door = dz == 0 && (dx == 3 || dx == 4) && dy <= 2;
                        put(level, pos, door ? Blocks.AIR.defaultBlockState() : (dy == 4 ? trim : wall));
                    } else {
                        put(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        put(level, base.offset(1, 1, 5), Blocks.HAY_BLOCK.defaultBlockState());
        put(level, base.offset(2, 1, 5), Blocks.HAY_BLOCK.defaultBlockState());
        put(level, base.offset(6, 1, 2), Blocks.IRON_BLOCK.defaultBlockState());
        // the back wall is not a wall: it is the way into the endless plain
        for (int dy = 1; dy <= 3; dy++) {
            put(level, base.offset(6, dy, 6), portal);
        }
        put(level, base.offset(5, 1, 6), Blocks.OAK_FENCE.defaultBlockState());
    }

    // ------------------------------------------------------------------ Sky City basement

    private static void basementInSkyCity(ServerLevel level, int cx, int cz, RandomSource rng) {
        if (rng.nextInt(160) != 0) {
            return;
        }
        int minX = cx * 16;
        int minZ = cz * 16;
        int top = SkyCityChunkGenerator.getIslandTopY(minX + 8, minZ + 8);
        if (top < 0) {
            return;
        }
        BlockPos base = new BlockPos(minX + 3, top, minZ + 3);
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();

        for (int dx = 0; dx <= 5; dx++) {
            for (int dz = 0; dz <= 5; dz++) {
                for (int dy = 1; dy <= 3; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 5 || dz == 0 || dz == 5;
                    boolean door = dz == 0 && dx == 2 && dy <= 2;
                    if (dy == 3) {
                        put(level, pos, stone);
                    } else if (edge) {
                        put(level, pos, door ? Blocks.AIR.defaultBlockState() : stone);
                    } else {
                        put(level, pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                for (int dy = -4; dy <= -1; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 4 || dz == 0 || dz == 4;
                    put(level, pos, edge && dy > -4 ? stone : Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (int dy = -4; dy <= 1; dy++) {
            put(level, base.offset(2, dy, 1), Blocks.LADDER.defaultBlockState());
            if (dy > -4) {
                put(level, base.offset(3, dy, 1), Blocks.AIR.defaultBlockState());
            }
        }
        put(level, base.offset(1, -4, 2), Blocks.CHEST.defaultBlockState());
        put(level, base.offset(3, -3, 3), Blocks.LANTERN.defaultBlockState());
        // the far wall of the basement is a window with the sky behind it
        for (int dy = -3; dy <= -1; dy++) {
            put(level, base.offset(1, dy, 3), ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ Overworld hill portal

    private static void hillPortalInOverworld(ServerLevel level, int cx, int cz, RandomSource rng) {
        if (rng.nextInt(1400) != 0) {
            return;
        }
        int minX = cx * 16;
        int minZ = cz * 16;
        int wx = minX + 6;
        int wz = minZ + 6;
        int groundY = level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
        if (groundY < level.getMinBuildHeight() + 6 || groundY > level.getMaxBuildHeight() - 8) {
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.2D) {
                    continue;
                }
                int height = (int) Math.round(3.0D - dist);
                for (int dy = 0; dy < height; dy++) {
                    put(level, new BlockPos(wx + dx, groundY + dy, wz + dz), Blocks.STONE.defaultBlockState());
                }
            }
        }
        for (int dy = 1; dy <= 3; dy++) {
            put(level, new BlockPos(wx, groundY + dy, wz - 3),
                    ModBlocks.ENDLESS_MOUNTAINS_PORTAL.get().defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ Caves -> mountains gate

    private static void mountainGateInCaves(ServerLevel level, int cx, int cz, RandomSource rng) {
        if (rng.nextInt(150) != 0) {
            return;
        }
        int minX = cx * 16;
        int minZ = cz * 16;
        BlockPos base = new BlockPos(minX + 5, InfiniteCavesChunkGenerator.SPAWN_Y, minZ + 5);
        for (int dy = 0; dy <= 3; dy++) {
            put(level, base.offset(0, dy, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            put(level, base.offset(2, dy, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        }
        put(level, base.offset(1, 3, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        for (int dy = 1; dy <= 2; dy++) {
            put(level, base.offset(1, dy, 0), ModBlocks.ENDLESS_MOUNTAINS_PORTAL.get().defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ House broken window

    private static void brokenWindowInHouse(ServerLevel level, int cx, int cz, RandomSource rng) {
        if (rng.nextInt(40) != 0) {
            return;
        }
        BlockPos base = new BlockPos(cx * 16 + 4, HouseChunkGenerator.FLOOR_Y + 1, cz * 16 + 4);
        BlockState wall = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int dx = 0; dx <= 5; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                put(level, base.offset(dx, dy, 0), wall);
            }
        }
        for (int dx = 1; dx <= 3; dx++) {
            for (int dy = 1; dy <= 2; dy++) {
                put(level, base.offset(dx, dy, 0), dx == 2 && dy == 2
                        ? Blocks.GLASS.defaultBlockState()
                        : ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState());
            }
        }
        put(level, base.offset(0, 0, 0), Blocks.GLASS_PANE.defaultBlockState());
        put(level, base.offset(5, 3, 0), Blocks.GLASS_PANE.defaultBlockState());
    }
}
