package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.block.FunFlowerBlock;
import com.underworld.mod.block.FunPlantBlock;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class FunWorldChunkGenerator extends ChunkGenerator {
    public static final Codec<FunWorldChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, FunWorldChunkGenerator::new)
    );

    public FunWorldChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static int getSurfaceY(int wx, int wz) {
        double h1 = Math.sin(wx * 0.028D) * Math.cos(wz * 0.026D) * 6.5D;
        double h2 = Math.sin((wx + wz) * 0.015D) * 3.5D;
        double h3 = Math.cos(wx * 0.07D - wz * 0.05D) * 1.6D;
        return Mth.clamp((int) Math.round(72.0D + h1 + h2 + h3), 64, 88);
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getGenDepth() {
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = ModBlocks.FUN_DIRT.get().defaultBlockState();
        BlockState grass = ModBlocks.FUN_GRASS_BLOCK.get().defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surfaceY = getSurfaceY(wx, wz);

                pos.set(lx, -64, lz);
                chunk.setBlockState(pos, bedrock, false);

                for (int y = -63; y < surfaceY - 3; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, stone, false);
                }
                for (int y = surfaceY - 3; y < surfaceY; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, dirt, false);
                }
                pos.set(lx, surfaceY, lz);
                chunk.setBlockState(pos, grass, false);
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 341873128712L + cz * 132897987541L));

        boolean hasMazeGateway = (cx == 5 && cz == 0)
                || (Math.floorMod(cx, 12) == 5 && Math.floorMod(cz, 12) == 0);
        boolean hasPlaygroundShrine = !hasMazeGateway && ((cx == -4 && cz == 4)
                || (Math.floorMod(cx, 14) == 10 && Math.floorMod(cz, 14) == 4));

        if (hasMazeGateway) {
            placeMazeGatewayInChunk(chunk, minX, minZ);
        } else if (hasPlaygroundShrine) {
            placePlaygroundEntranceInChunk(chunk, minX, minZ);
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < PLANT_ATTEMPTS_PER_CHUNK; i++) {
            int lx = rng.nextInt(16);
            int lz = rng.nextInt(16);
            if ((hasMazeGateway || hasPlaygroundShrine) && lx >= 2 && lx <= 12 && lz >= 2 && lz <= 12) {
                continue;
            }
            int wx = minX + lx;
            int wz = minZ + lz;
            int surfaceY = getSurfaceY(wx, wz);

            // Reading is local to this chunk; writing is not - see the note below.
            pos.set(lx, surfaceY, lz);
            if (!isPlantableGround(chunk.getBlockState(pos))) {
                continue;
            }
            pos.set(lx, surfaceY + 1, lz);
            if (!chunk.getBlockState(pos).isAir()) {
                continue;
            }
            BlockState plant = plantFor(rng.nextInt(100));
            pos.set(wx, surfaceY + 1, wz);
            level.setBlock(pos, plant, 2);
        }
    }

    /**
     * How many plant spots a chunk gets.
     *
     * <p>Every flower is an animated GeckoLib block entity, so plant density is directly
     * frame time and network payload. This used to be one random spot per attempt (56 per
     * chunk, and before that 30 more from a bugged pass that piled them near spawn), which
     * looked like a solid carpet and tanked fps and ping. 12 attempts is a meadow with visible
     * grass, not a snowstorm of block entities.
     */
    public static final int PLANT_ATTEMPTS_PER_CHUNK = 12;

    /** A chunk with more plants than this came from the old over-dense generator. */
    public static final int THIN_THRESHOLD = 18;

    /**
     * Plants for one chunk, computed exactly the way decoration computes them (same seed,
     * same draw order), but written with real world coordinates.
     *
     * <p>Used to repair chunks that were generated by the buggy version of
     * {@link #applyBiomeDecoration} that wrote local coordinates into the world and therefore
     * piled every plant of the dimension into the 16x16 block at the origin. On a freshly
     * generated chunk this places nothing new, because the decoration pass already filled the
     * same spots - every candidate is skipped by the "is the block above still air" test.
     */
    public static int resowChunk(ServerLevel level, ChunkPos chunkPos) {
        LevelChunk loaded = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
        if (loaded == null) {
            return 0;
        }
        int cx = chunkPos.x;
        int cz = chunkPos.z;
        int minX = chunkPos.getMinBlockX();
        int minZ = chunkPos.getMinBlockZ();
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 341873128712L + cz * 132897987541L));

        boolean hasMazeGateway = (cx == 5 && cz == 0)
                || (Math.floorMod(cx, 12) == 5 && Math.floorMod(cz, 12) == 0);
        boolean hasPlaygroundShrine = !hasMazeGateway && ((cx == -4 && cz == 4)
                || (Math.floorMod(cx, 14) == 10 && Math.floorMod(cz, 14) == 4));

        int placed = 0;
        for (int i = 0; i < PLANT_ATTEMPTS_PER_CHUNK; i++) {
            int lx = rng.nextInt(16);
            int lz = rng.nextInt(16);
            if ((hasMazeGateway || hasPlaygroundShrine) && lx >= 2 && lx <= 12 && lz >= 2 && lz <= 12) {
                continue;
            }
            int wx = minX + lx;
            int wz = minZ + lz;
            int surfaceY = getSurfaceY(wx, wz);

            BlockPos.MutableBlockPos groundPos = new BlockPos.MutableBlockPos(wx, surfaceY, wz);
            if (!isPlantableGround(loaded.getBlockState(groundPos))) {
                continue;
            }
            BlockPos.MutableBlockPos plantPos = new BlockPos.MutableBlockPos(wx, surfaceY + 1, wz);
            if (!loaded.getBlockState(plantPos).isAir()) {
                continue;
            }
            BlockState plant = plantFor(rng.nextInt(100));
            // flag 2: no neighbour updates (this is decoration), but the block entity that the
            // entity-rendered plants need *is* created, which is what makes them visible.
            if (level.setBlock(plantPos, plant, 2)) {
                placed++;
            }
        }
        return placed;
    }

    /**
     * Thins an already generated chunk down to the current plant density.
     *
     * <p>Worlds made by 2.13.0 and earlier have 30-56 plants per chunk instead of 12. Those
     * chunks are not regenerated, so they keep their animated block entities forever, and a
     * dense patch of them is exactly what made The Fun World stutter and eat bandwidth. This
     * walks the chunk, finds the plants and removes all but every {@code keepEvery}-th one, so
     * the density becomes the same as a freshly generated chunk.
     *
     * @return how many plants were removed
     */
    public static int thinChunk(ServerLevel level, ChunkPos chunkPos, int keepEvery) {
        if (keepEvery <= 1) {
            return 0;
        }
        // getChunkNow returns null instead of blocking on a load: this runs on the server tick
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
        if (chunk == null) {
            return 0;
        }
        List<BlockPos> plants = new ArrayList<>();
        chunk.findBlocks(state -> state.getBlock() instanceof FunPlantBlock
                        || state.getBlock() instanceof FunFlowerBlock,
                (pos, state) -> plants.add(pos.immutable()));
        // Idempotent: a chunk that is already at the new density is left alone, so this can be
        // re-run on every pass (and after every restart) without eating the meadow away.
        if (plants.size() <= THIN_THRESHOLD) {
            return 0;
        }
        int removed = 0;
        for (int i = 0; i < plants.size(); i++) {
            // deterministic: every keepEvery-th plant stays, the rest goes
            if (i % keepEvery == 0) {
                continue;
            }
            BlockPos pos = plants.get(i);
            if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3)) {
                // dropping the plant item for hundreds of removed flowers would spam the world
                // with entities, and the player did not break these - so nothing drops.
                removed++;
            }
        }
        return removed;
    }

    /** Grass *and* dirt: the meadow has bare dirt patches that looked empty without plants. */
    public static boolean isPlantableGround(BlockState state) {
        return state.is(ModBlocks.FUN_GRASS_BLOCK.get()) || state.is(ModBlocks.FUN_DIRT.get());
    }

    /**
     * Shared plant roll so runtime re-seeding can pick exactly the same things.
     *
     * <p>The weights are deliberately grass-heavy. A grass tuft or a mushroom is a baked block
     * model (one quad), while every flower is an animated GeckoLib block entity: it needs a
     * block entity, a renderer instance, an animation controller and a per-frame head rotation.
     * The old split put 59% of all plants on that far more expensive path, which is what turned
     * the meadow into a stutterfest. Flowers are now 30% and grass is 58%.
     */
    public static BlockState plantFor(int roll) {
        if (roll < 58) {
            return ModBlocks.FUN_GRASS_TUFT.get().defaultBlockState();
        } else if (roll < 66) {
            return ModBlocks.FUN_YELLOW_FLOWER.get().defaultBlockState();
        } else if (roll < 72) {
            return ModBlocks.FUN_BLUE_FLOWER.get().defaultBlockState();
        } else if (roll < 78) {
            return ModBlocks.FUN_FLAT_RED_FLOWER.get().defaultBlockState();
        } else if (roll < 83) {
            return ModBlocks.FUN_FLAT_BLUE_FLOWER.get().defaultBlockState();
        } else if (roll < 88) {
            return ModBlocks.FUN_FLAT_WHITE_FLOWER.get().defaultBlockState();
        } else if (roll < 94) {
            return ModBlocks.FUN_MUSHROOM_BLUE.get().defaultBlockState();
        }
        return ModBlocks.FUN_MUSHROOM_RED.get().defaultBlockState();
    }

    private void placeMazeGatewayInChunk(ChunkAccess chunk, int minX, int minZ) {
        int baseY = getSurfaceY(minX + 7, minZ + 7);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState brick = ModBlocks.MAZE_BRICK.get().defaultBlockState();
        BlockState floor = ModBlocks.MAZE_FLOOR.get().defaultBlockState();
        BlockState ceiling = ModBlocks.MAZE_CEILING.get().defaultBlockState();
        BlockState portal = ModBlocks.MAZE_PORTAL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState dirt = ModBlocks.FUN_DIRT.get().defaultBlockState();

        // Build a 9x6x9 ruin strictly inside local [3..11] x [3..11]
        for (int lx = 3; lx <= 11; lx++) {
            for (int lz = 3; lz <= 11; lz++) {
                // Fill foundation down into hills
                for (int y = baseY - 6; y <= baseY; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, y == baseY ? floor : dirt, false);
                }
                for (int y = baseY + 1; y <= baseY + 6; y++) {
                    pos.set(lx, y, lz);
                    boolean isPerimeter = (lx == 3 || lx == 11 || lz == 3 || lz == 11);
                    boolean isDoorway = (lz == 3 && lx >= 6 && lx <= 8 && y <= baseY + 3);
                    if (y == baseY + 5) {
                        chunk.setBlockState(pos, ceiling, false);
                    } else if (y == baseY + 6) {
                        chunk.setBlockState(pos, isPerimeter ? brick : air, false);
                    } else if (isPerimeter && !isDoorway) {
                        chunk.setBlockState(pos, brick, false);
                    } else if (lz == 9 && lx >= 6 && lx <= 8 && y >= baseY + 1 && y <= baseY + 3) {
                        chunk.setBlockState(pos, portal, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
            }
        }
    }

    private void placePlaygroundEntranceInChunk(ChunkAccess chunk, int minX, int minZ) {
        int baseY = getSurfaceY(minX + 7, minZ + 7);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState dirt = ModBlocks.FUN_DIRT.get().defaultBlockState();
        BlockState redMat = ModBlocks.PLAYGROUND_TILE_RED.get().defaultBlockState();
        BlockState blueMat = ModBlocks.PLAYGROUND_TILE_BLUE.get().defaultBlockState();
        BlockState yellowMat = ModBlocks.PLAYGROUND_TILE_YELLOW.get().defaultBlockState();
        BlockState greenMat = ModBlocks.PLAYGROUND_TILE_GREEN.get().defaultBlockState();
        BlockState pRed = ModBlocks.PLAYGROUND_PLASTIC_RED.get().defaultBlockState();
        BlockState pBlue = ModBlocks.PLAYGROUND_PLASTIC_BLUE.get().defaultBlockState();
        BlockState pYellow = ModBlocks.PLAYGROUND_PLASTIC_YELLOW.get().defaultBlockState();
        BlockState portal = ModBlocks.PLAYGROUND_PORTAL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Build an open colorful 9x9 soft-play gazebo with a Playground Portal ring at its center
        for (int lx = 3; lx <= 11; lx++) {
            for (int lz = 3; lz <= 11; lz++) {
                for (int y = baseY - 5; y < baseY; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, dirt, false);
                }
                int pat = ((lx - 3) / 2 + (lz - 3) / 2) & 3;
                BlockState floorTile = switch (pat) {
                    case 0 -> redMat;
                    case 1 -> blueMat;
                    case 2 -> yellowMat;
                    default -> greenMat;
                };
                pos.set(lx, baseY, lz);
                chunk.setBlockState(pos, floorTile, false);

                boolean isCorner = (lx == 3 || lx == 11) && (lz == 3 || lz == 11);
                boolean isCenter = (lx >= 6 && lx <= 8 && lz >= 6 && lz <= 8);
                for (int y = baseY + 1; y <= baseY + 5; y++) {
                    pos.set(lx, y, lz);
                    if (y == baseY + 5) {
                        boolean centerHole = (lx == 7 && lz == 7);
                        chunk.setBlockState(pos, centerHole
                                ? ModBlocks.PLAYGROUND_CEILING_LIGHT.get().defaultBlockState()
                                : ((lx + lz) % 2 == 0 ? pYellow : pBlue), false);
                    } else if (isCorner) {
                        chunk.setBlockState(pos, pRed, false);
                    } else if (isCenter && lx == 7 && (lz == 7) && y <= baseY + 3) {
                        chunk.setBlockState(pos, portal, false);
                    } else if (isCenter && (lx == 6 || lx == 8) && lz == 7 && y <= baseY + 4) {
                        chunk.setBlockState(pos, y == baseY + 4 ? pYellow : pBlue, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
            }
        }
        // Small glowing portal core at (7, baseY + 1..3, 7) with doorway frame
        for (int y = baseY + 1; y <= baseY + 3; y++) {
            pos.set(7, y, 7);
            chunk.setBlockState(pos, portal, false);
        }
        pos.set(7, baseY + 4, 7);
        chunk.setBlockState(pos, pYellow, false);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return getSurfaceY(x, z) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int surface = getSurfaceY(x, z);
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] column = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == minY) {
                column[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < surface - 3) {
                column[i] = Blocks.STONE.defaultBlockState();
            } else if (y < surface) {
                column[i] = ModBlocks.FUN_DIRT.get().defaultBlockState();
            } else if (y == surface) {
                column[i] = ModBlocks.FUN_GRASS_BLOCK.get().defaultBlockState();
            } else {
                column[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("FunWorld Height: " + getSurfaceY(pos.getX(), pos.getZ()));
    }
}
