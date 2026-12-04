package com.underworld.mod.client;

import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.world.dimension.FunWorldChunkGenerator;
import com.underworld.mod.world.dimension.HouseChunkGenerator;
import com.underworld.mod.world.dimension.InfiniteCavesChunkGenerator;
import com.underworld.mod.world.dimension.SkyCityChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The rare structures of v2.14.0, written by the client as it explores.
 *
 * <p>They are not part of world generation on purpose: a barn in the meadow or a basement
 * under a Sky City island only has to exist in the world the player actually sees, and this
 * way nothing has to be regenerated for worlds that already exist.
 */
public final class RareStructureDecorator {
    private RareStructureDecorator() {}

    /** Called for every loaded chunk; returns true if anything was written. */
    public static boolean decorate(ChunkAccess chunk, long seed) {
        RandomSource rng = RandomSource.create(seed ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L
                + chunk.getPos().z * 0x2545F4914F6CDD1DL));
        boolean wrote = false;
        wrote |= barnInFunWorld(chunk, rng);
        wrote |= basementInSkyCity(chunk, rng);
        wrote |= hillPortalInOverworld(chunk, rng);
        wrote |= mountainGateInCaves(chunk, rng);
        wrote |= brokenWindowInHouse(chunk, rng);
        return wrote;
    }

    // ------------------------------------------------------------------ Fun World barn

    private static boolean barnInFunWorld(ChunkAccess chunk, RandomSource rng) {
        if (chunk.getPos().x < -4096 || chunk.getPos().x > 4096) {
            return false;
        }
        // one chunk in 220, and never twice in the same spot
        if (rng.nextInt(220) != 0) {
            return false;
        }
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int surface = FunWorldChunkGenerator.getSurfaceY(minX + 8, minZ + 8);
        int baseY = Math.max(surface, chunk.getMinBuildHeight() + 4);
        BlockPos base = new BlockPos(minX + 4, baseY + 1, minZ + 4);
        BlockState wall = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState trim = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();

        for (int dx = 0; dx <= 7; dx++) {
            for (int dz = 0; dz <= 7; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 7 || dz == 0 || dz == 7;
                    if (dy == 0) {
                        chunk.setBlockState(pos, Blocks.OAK_PLANKS.defaultBlockState(), false);
                    } else if (dy == 5) {
                        chunk.setBlockState(pos, roof, false);
                    } else if (edge) {
                        boolean door = dz == 0 && (dx == 3 || dx == 4) && dy <= 2;
                        chunk.setBlockState(pos, door ? Blocks.AIR.defaultBlockState()
                                : (dy == 4 ? trim : wall), false);
                    } else {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                    }
                }
            }
        }
        // hay, a tractor-hood and the shimmering door in the back wall
        chunk.setBlockState(base.offset(1, 1, 5), Blocks.HAY_BLOCK.defaultBlockState(), false);
        chunk.setBlockState(base.offset(2, 1, 5), Blocks.HAY_BLOCK.defaultBlockState(), false);
        chunk.setBlockState(base.offset(6, 1, 2), Blocks.IRON_BLOCK.defaultBlockState(), false);
        // the barn door at the back is not a door: it is the way into the endless plain
        for (int dy = 1; dy <= 3; dy++) {
            chunk.setBlockState(base.offset(6, dy, 6),
                    ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState(), false);
        }
        chunk.setBlockState(base.offset(5, 1, 6), Blocks.OAK_FENCE.defaultBlockState(), false);
        return true;
    }

    // ------------------------------------------------------------------ Sky City basement

    private static boolean basementInSkyCity(ChunkAccess chunk, RandomSource rng) {
        if (rng.nextInt(160) != 0) {
            return false;
        }
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int top = SkyCityChunkGenerator.getIslandTopY(minX + 8, minZ + 8);
        if (top < 0) {
            return false;
        }
        BlockPos base = new BlockPos(minX + 3, top, minZ + 3);
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        // the little house on top with a trapdoor
        for (int dx = 0; dx <= 5; dx++) {
            for (int dz = 0; dz <= 5; dz++) {
                for (int dy = 1; dy <= 3; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 5 || dz == 0 || dz == 5;
                    boolean door = dz == 0 && dx == 2 && dy <= 2;
                    if (dy == 3) {
                        chunk.setBlockState(pos, Blocks.STONE_BRICKS.defaultBlockState(), false);
                    } else if (edge) {
                        chunk.setBlockState(pos, door ? Blocks.AIR.defaultBlockState() : stone, false);
                    } else {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                    }
                }
            }
        }
        // the basement under it, with the way to the Sky House
        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                for (int dy = -4; dy <= -1; dy++) {
                    BlockPos pos = base.offset(dx, dy, dz);
                    boolean edge = dx == 0 || dx == 4 || dz == 0 || dz == 4;
                    chunk.setBlockState(pos, edge && dy > -4 ? stone : Blocks.AIR.defaultBlockState(), false);
                }
            }
        }
        chunk.setBlockState(base.offset(2, -4, 2), Blocks.STONE_BRICKS.defaultBlockState(), false);
        // ladder down through the trapdoor
        for (int dy = -1; dy <= 1; dy++) {
            chunk.setBlockState(base.offset(2, dy, 1), Blocks.LADDER.defaultBlockState(), false);
        }
        for (int dy = -4; dy <= -1; dy++) {
            chunk.setBlockState(base.offset(3, dy, 1), Blocks.AIR.defaultBlockState(), false);
            chunk.setBlockState(base.offset(2, dy, 1), Blocks.LADDER.defaultBlockState(), false);
        }
        for (int dy = -3; dy <= -1; dy++) {
            chunk.setBlockState(base.offset(3, dy, 3), Blocks.AIR.defaultBlockState(), false);
        }
        chunk.setBlockState(base.offset(3, -3, 3), Blocks.LANTERN.defaultBlockState(), false);
        chunk.setBlockState(base.offset(1, -3, 1), Blocks.CHEST.defaultBlockState(), false);
        // the far wall of the basement is a window with a sky behind it
        for (int dy = -3; dy <= -1; dy++) {
            chunk.setBlockState(base.offset(1, dy, 3),
                    ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState(), false);
        }
        return true;
    }

    // ------------------------------------------------------------------ Overworld hill portal

    private static boolean hillPortalInOverworld(ChunkAccess chunk, RandomSource rng) {
        if (rng.nextInt(1400) != 0) {
            return false;
        }
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int wx = minX + 6;
        int wz = minZ + 6;
        int groundY = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, 6, 6)
                + chunk.getMinBuildHeight();
        if (groundY < chunk.getMinBuildHeight() + 6 || groundY > chunk.getMaxBuildHeight() - 8) {
            return false;
        }
        // a grassy mound with a stone mouth
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > 3.2D) {
                    continue;
                }
                int height = (int) Math.round(3.0D - dist);
                for (int dy = 0; dy < height; dy++) {
                    chunk.setBlockState(new BlockPos(wx + dx, groundY + dy, wz + dz),
                            Blocks.STONE.defaultBlockState(), false);
                }
            }
        }
        for (int dy = 1; dy <= 3; dy++) {
            chunk.setBlockState(new BlockPos(wx, groundY + dy, wz - 3),
                    ModBlocks.ENDLESS_MOUNTAINS_PORTAL.get().defaultBlockState(), false);
        }
        return true;
    }

    // ------------------------------------------------------------------ House broken window

    private static boolean brokenWindowInHouse(ChunkAccess chunk, RandomSource rng) {
        if (rng.nextInt(40) != 0) {
            return false;
        }
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos base = new BlockPos(minX + 4, HouseChunkGenerator.FLOOR_Y + 1, minZ + 4);
        BlockState wall = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int dx = 0; dx <= 5; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                chunk.setBlockState(base.offset(dx, dy, 0), wall, false);
            }
        }
        // the window itself: smashed, with sky showing through the hole
        for (int dx = 1; dx <= 3; dx++) {
            for (int dy = 1; dy <= 2; dy++) {
                chunk.setBlockState(base.offset(dx, dy, 0),
                        dx == 2 && dy == 2 ? Blocks.GLASS.defaultBlockState()
                                : ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState(), false);
            }
        }
        chunk.setBlockState(base.offset(0, 0, 0), Blocks.GLASS_PANE.defaultBlockState(), false);
        chunk.setBlockState(base.offset(5, 3, 0), Blocks.GLASS_PANE.defaultBlockState(), false);
        return true;
    }

    // ------------------------------------------------------------------ Caves -> mountains gate

    private static boolean mountainGateInCaves(ChunkAccess chunk, RandomSource rng) {
        if (rng.nextInt(150) != 0) {
            return false;
        }
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int y = InfiniteCavesChunkGenerator.SPAWN_Y;
        BlockPos base = new BlockPos(minX + 5, y + 1, minZ + 5);
        for (int dy = 0; dy <= 3; dy++) {
            chunk.setBlockState(base.offset(0, dy, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
            chunk.setBlockState(base.offset(2, dy, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
        }
        chunk.setBlockState(base.offset(1, 3, 0), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), false);
        for (int dy = 1; dy <= 2; dy++) {
            chunk.setBlockState(base.offset(1, dy, 0),
                    ModBlocks.ENDLESS_MOUNTAINS_PORTAL.get().defaultBlockState(), false);
        }
        return true;
    }
}
