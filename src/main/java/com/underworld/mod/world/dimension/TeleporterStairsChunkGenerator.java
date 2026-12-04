package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The teleporter staircase, rebuilt from the reference picture.
 *
 * <p>The reference is not a tidy switchback: it is a single flight of thick dark-red slab
 * steps that climbs up and to the right through open blue sky, interrupted by two flat
 * black-and-white checkerboard landings, with two framed "doorways" floating beside it - one
 * showing a red brick corridor, one showing the inside of the Sky House.
 *
 * <p>So the staircase here is laid out exactly like that: one continuous flight climbing
 * north-east, one 11x11 checkerboard landing partway, a second at the top, and a hollow frame
 * on each side holding a portal. Falling off any of it drops you straight out of the clouds.
 */
public class TeleporterStairsChunkGenerator extends ChunkGenerator {
    public static final Codec<TeleporterStairsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, TeleporterStairsChunkGenerator::new)
    );

    /** Where the bottom of the stairs is. */
    public static final int BASE_X = 8;
    public static final int BASE_Z = 8;
    public static final int BASE_Y = 64;
    /** Steps in the whole flight. Matches the long diagonal run of the reference. */
    public static final int STEPS = 26;
    /** Each step is this many blocks deep along Z. */
    public static final int STEP_DEPTH = 2;
    /** Each step rises this much and advances this much along X. */
    public static final int STEP_RISE = 1;
    public static final int STEP_RUN = 2;
    /** The flight is this wide (in X) at the walking surface. */
    public static final int STAIR_WIDTH = 5;
    /** Checkerboard landings at these step indices. */
    public static final int LANDING_A = 9;
    public static final int LANDING_B = 20;
    public static final int LANDING_RADIUS = 5;

    public TeleporterStairsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Y of the walking surface of step {@code index}. */
    public static int stepY(int index) {
        return BASE_Y + index * STEP_RISE;
    }

    /** Z of step {@code index}. */
    public static int stepZ(int index) {
        return BASE_Z + index * STEP_DEPTH;
    }

    /** X of the centre of step {@code index}; the flight drifts sideways as it climbs. */
    public static int stepX(int index) {
        return BASE_X + index * STEP_RUN;
    }

    public static int topY() {
        return stepY(STEPS) + 2;
    }

    /** Kept for the fall check and for the command, which both need "below the stairs". */
    public static int landingY(int index) {
        return stepY(index);
    }

    public static int landingX(int index) {
        return stepX(index);
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random,
                             ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();

        // The staircase lives in a bounded box; the rest of the sky is empty.
        if (minX + 16 < BASE_X - 20 || minX > stepX(STEPS) + 24
                || minZ + 16 < BASE_Z - 20 || minZ > stepZ(STEPS) + 24) {
            return CompletableFuture.completedFuture(chunk);
        }

        BlockState step = ModBlocks.TELEPORTER_STEP.get().defaultBlockState();
        BlockState riser = ModBlocks.TELEPORTER_STEP_SIDE.get().defaultBlockState();
        BlockState white = ModBlocks.TELEPORTER_CHECKER_WHITE.get().defaultBlockState();
        BlockState black = ModBlocks.TELEPORTER_CHECKER_BLACK.get().defaultBlockState();

        for (int i = 0; i <= STEPS; i++) {
            int y = stepY(i);
            int z0 = stepZ(i);
            int x0 = stepX(i);
            // one thick slab per step: walking surface plus two blocks of red underside
            for (int dx = -STAIR_WIDTH / 2; dx <= STAIR_WIDTH / 2; dx++) {
                for (int dz = 0; dz < STEP_DEPTH; dz++) {
                    int wx = x0 + dx;
                    int wz = z0 + dz;
                    setInChunk(chunk, minX, minZ, wx, y, wz, step);
                    setInChunk(chunk, minX, minZ, wx, y - 1, wz, riser);
                    setInChunk(chunk, minX, minZ, wx, y - 2, wz, riser);
                }
            }
            // side rails of the same red slab, one block up, like the reference's thick edges
            if (i % 2 == 0) {
                for (int dz = 0; dz < STEP_DEPTH; dz++) {
                    setInChunk(chunk, minX, minZ, x0 - STAIR_WIDTH / 2, y + 1, z0 + dz, step);
                    setInChunk(chunk, minX, minZ, x0 + STAIR_WIDTH / 2, y + 1, z0 + dz, step);
                }
            }
        }

        // The two checkerboard landings, flat and wide, exactly like the picture.
        for (int index : new int[]{LANDING_A, LANDING_B}) {
            int y = stepY(index);
            int x0 = stepX(index);
            int z0 = stepZ(index);
            for (int dx = -LANDING_RADIUS; dx <= LANDING_RADIUS; dx++) {
                for (int dz = -LANDING_RADIUS; dz <= LANDING_RADIUS; dz++) {
                    boolean checker = Math.floorMod(dx + dz, 2) == 0;
                    setInChunk(chunk, minX, minZ, x0 + dx, y, z0 + dz, checker ? white : black);
                    setInChunk(chunk, minX, minZ, x0 + dx, y - 1, z0 + dz, riser);
                }
            }
        }

        // The floating frames: one at the bottom landing, one at the top, each a portal.
        placeFrame(chunk, minX, minZ, stepX(LANDING_A) - LANDING_RADIUS - 4, stepY(LANDING_A), stepZ(LANDING_A),
                ModBlocks.BRICK_WORLD_EXIT_PORTAL.get().defaultBlockState());
        placeFrame(chunk, minX, minZ, stepX(LANDING_B) + LANDING_RADIUS + 4, stepY(LANDING_B), stepZ(LANDING_B),
                ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState());

        return CompletableFuture.completedFuture(chunk);
    }

    /**
     * One of the framed doorways hanging beside the stairs: a black-bordered frame holding a
     * portal, standing on its own little slab so it does not float unsupported.
     */
    private static void placeFrame(ChunkAccess chunk, int minX, int minZ, int cx, int y, int cz, BlockState inside) {
        BlockState frame = Blocks.BLACK_CONCRETE.defaultBlockState();
        BlockState slab = ModBlocks.TELEPORTER_STEP.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setInChunk(chunk, minX, minZ, cx + dx, y - 1, cz + dz, slab);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 0; dy <= 4; dy++) {
                boolean border = Math.abs(dx) == 3 || dy == 4;
                if (border) {
                    setInChunk(chunk, minX, minZ, cx + dx, y + dy, cz, frame);
                } else if (dy >= 1) {
                    setInChunk(chunk, minX, minZ, cx + dx, y + dy, cz, inside);
                }
            }
        }
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        RandomSource rng = RandomSource.create(level.getSeed() ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L
                + chunk.getPos().z * 0x2545F4914F6CDD1DL));
        // Far-off ledges in the clouds: something to look at, never something to reach.
        if (rng.nextInt(16) == 0) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            int wy = 100 + rng.nextInt(60);
            if (Math.hypot(wx - BASE_X, wz - BASE_Z) > 70) {
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) > 4) {
                            continue;
                        }
                        boolean checker = Math.floorMod(dx + dz, 2) == 0;
                        setInChunk(chunk, minX, minZ, wx + dx, wy, wz + dz, checker
                                ? ModBlocks.TELEPORTER_CHECKER_WHITE.get().defaultBlockState()
                                : ModBlocks.TELEPORTER_CHECKER_BLACK.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private static void setInChunk(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
        int lx = wx - minX;
        int lz = wz - minZ;
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16 && wy >= 0 && wy < 256) {
            chunk.setBlockState(new BlockPos(lx, wy, lz), state, false);
        }
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return 0;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Teleporter");
        info.add("stairs: step " + Mth.clamp((pos.getY() - BASE_Y) / STEP_RISE, 0, STEPS) + " / " + STEPS);
        info.add("falling returns you to your bed");
    }
}
