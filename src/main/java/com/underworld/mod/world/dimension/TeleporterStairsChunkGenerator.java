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
 * The teleporter staircase of image-60.
 *
 * <p>Reading the reference again, carefully: it is one <em>narrow</em> flight of thick dark-red
 * slabs, maybe three blocks wide, climbing steeply in a zig-zag - up, a black-and-white
 * checkerboard landing, a switchback, up again, another landing. Two framed panels hang beside
 * it in open sky: a brick doorway on one side, a room of the Sky House on the other.
 *
 * <p>So: a real switchback with two landings, narrow treads, thick red undersides, wide open
 * sky, and two framed portals floating off the flights. Fall off any of it and you wake up in
 * your own bed.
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
    /** Steps in one flight, before the landing. */
    public static final int FLIGHT_STEPS = 9;
    /** Number of flights in the whole climb. */
    public static final int FLIGHTS = 4;
    /** Each tread: this deep in the direction of travel. */
    public static final int STEP_DEPTH = 2;
    /** Each tread: this much rise. */
    public static final int STEP_RISE = 1;
    /** The flight is three blocks wide, like the reference. */
    public static final int STAIR_HALF_WIDTH = 1;
    /** Landings are square, this is the half-width. */
    public static final int LANDING_RADIUS = 3;
    /** How far the underside hangs below the tread. */
    public static final int THICKNESS = 2;

    public TeleporterStairsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Y of the walking surface of tread {@code index}. */
    public static int stepY(int index) {
        return BASE_Y + index * STEP_RISE;
    }

    /**
     * World Z of tread {@code index}: every tread advances the same way, so the climb always
     * goes forward even when the flights double back.
     */
    public static int stepZ(int index) {
        return BASE_Z + index * STEP_DEPTH;
    }

    /**
     * X of the centre of tread {@code index}. Flights alternate direction, which is what makes
     * the reference picture a switchback: climb east, landing, climb west, landing.
     */
    public static int stepX(int index) {
        int flight = index / FLIGHT_STEPS;
        int within = index % FLIGHT_STEPS;
        int span = 2 * (FLIGHT_STEPS - 1);
        return (flight % 2 == 0) ? BASE_X + within * 2 : BASE_X + span - within * 2;
    }

    public static int topY() {
        return stepY(FLIGHT_STEPS * FLIGHTS) + 2;
    }

    /** The landing at the top of flight {@code flight} (0..FLIGHTS-1). */
    public static int landingIndex(int flight) {
        return Math.min(FLIGHT_STEPS * FLIGHTS - 1, (flight + 1) * FLIGHT_STEPS - 1);
    }

    public static int landingY(int flight) {
        return stepY(landingIndex(flight));
    }

    public static int landingZ(int flight) {
        return stepZ(landingIndex(flight));
    }

    public static int landingX(int flight) {
        return stepX(landingIndex(flight));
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

        // the whole climb lives in a bounded box; everything outside it is flat empty sky
        int farX = BASE_X + 2 * (FLIGHT_STEPS - 1) + LANDING_RADIUS + 12;
        if (minX + 16 < BASE_X - LANDING_RADIUS - 12 || minX > farX
                || minZ + 16 < BASE_Z - LANDING_RADIUS - 4
                || minZ > stepZ(FLIGHT_STEPS * FLIGHTS) + LANDING_RADIUS + 12) {
            return CompletableFuture.completedFuture(chunk);
        }

        BlockState step = ModBlocks.TELEPORTER_STEP.get().defaultBlockState();
        BlockState riser = ModBlocks.TELEPORTER_STEP_SIDE.get().defaultBlockState();
        BlockState white = ModBlocks.TELEPORTER_CHECKER_WHITE.get().defaultBlockState();
        BlockState black = ModBlocks.TELEPORTER_CHECKER_BLACK.get().defaultBlockState();

        for (int flight = 0; flight < FLIGHTS; flight++) {
            int start = flight * FLIGHT_STEPS;
            for (int i = start; i < start + FLIGHT_STEPS; i++) {
                int y = stepY(i);
                int z0 = stepZ(i);
                int x0 = stepX(i);
                for (int dx = -STAIR_HALF_WIDTH; dx <= STAIR_HALF_WIDTH; dx++) {
                    for (int dz = 0; dz < STEP_DEPTH; dz++) {
                        // the tread, then a thick slab of red under it
                        setInChunk(chunk, minX, minZ, x0 + dx, y, z0 + dz, step);
                        for (int d = 1; d <= THICKNESS; d++) {
                            setInChunk(chunk, minX, minZ, x0 + dx, y - d, z0 + dz, riser);
                        }
                    }
                }
            }

            // the landing at the top of the flight: a flat checkerboard, wider than the tread
            int y = landingY(flight);
            int x0 = landingX(flight);
            int z0 = landingZ(flight);
            for (int dx = -LANDING_RADIUS; dx <= LANDING_RADIUS; dx++) {
                for (int dz = -LANDING_RADIUS; dz <= LANDING_RADIUS; dz++) {
                    boolean checker = Math.floorMod(dx + dz, 2) == 0;
                    setInChunk(chunk, minX, minZ, x0 + dx, y, z0 + dz, checker ? white : black);
                    for (int d = 1; d <= THICKNESS; d++) {
                        setInChunk(chunk, minX, minZ, x0 + dx, y - d, z0 + dz, riser);
                    }
                }
            }
        }

        // A framed panel beside EVERY landing, one dimension each, exactly like the two panels
        // of the reference: you climb a floor and a door to somewhere else is hanging in the
        // sky next to it. Stepping through one is the only way off the staircase besides
        // falling, and falling puts you back in your own bed.
        BlockState[] panels = new BlockState[]{
                ModBlocks.BRICK_WORLD_EXIT_PORTAL.get().defaultBlockState(),
                ModBlocks.SKY_HOUSE_PORTAL.get().defaultBlockState(),
                ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState(),
                ModBlocks.ENDLESS_MOUNTAINS_PORTAL.get().defaultBlockState()
        };
        for (int flight = 0; flight < FLIGHTS; flight++) {
            int side = (flight % 2 == 0) ? -1 : 1;
            int px = landingX(flight) + side * (LANDING_RADIUS + 4);
            placeFrame(chunk, minX, minZ, px, landingY(flight), landingZ(flight),
                    panels[flight % panels.length]);
        }

        return CompletableFuture.completedFuture(chunk);
    }

    /** A framed panel of another world, standing on its own little red ledge. */
    private static void placeFrame(ChunkAccess chunk, int minX, int minZ, int cx, int y, int cz, BlockState inside) {
        BlockState frame = ModBlocks.SKY_HOUSE_FRAME.get().defaultBlockState();
        BlockState slab = ModBlocks.TELEPORTER_STEP.get().defaultBlockState();
        // a one-block walkway back toward the landing, so the panel can be reached calmly
        // instead of only by jumping at it from the top of the flight
        if (cx < BASE_X) {
            for (int x = cx + 3; x <= cx + LANDING_RADIUS + 4; x++) {
                setInChunk(chunk, minX, minZ, x, y - 1, cz, slab);
            }
        } else {
            for (int x = cx - LANDING_RADIUS - 4; x <= cx - 3; x++) {
                setInChunk(chunk, minX, minZ, x, y - 1, cz, slab);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setInChunk(chunk, minX, minZ, cx + dx, y - 1, cz + dz, slab);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = 0; dy <= 4; dy++) {
                boolean border = Math.abs(dx) == 3 || dy == 4 || dy == 0;
                if (border) {
                    setInChunk(chunk, minX, minZ, cx + dx, y + dy, cz, frame);
                } else {
                    setInChunk(chunk, minX, minZ, cx + dx, y + dy, cz, inside);
                }
            }
        }
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        RandomSource rng = RandomSource.create(level.getSeed()
                ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L + chunk.getPos().z * 0x2545F4914F6CDD1DL));

        // a handful of detached checkerboard islands drifting in the clouds, far away
        if (rng.nextInt(22) == 0) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            int wy = 96 + rng.nextInt(70);
            if (Math.hypot(wx - BASE_X, wz - BASE_Z) > 60) {
                int r = 2 + rng.nextInt(2);
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) > r + 1) {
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
        info.add("stairs: step " + Mth.clamp((pos.getY() - BASE_Y) / STEP_RISE, 0, FLIGHT_STEPS * FLIGHTS)
                + " / " + (FLIGHT_STEPS * FLIGHTS));
        info.add("falling returns you to your bed");
    }
}
