package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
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
 * "teleporter": a red staircase in the clouds, and nothing else for a thousand blocks.
 *
 * <p>Each landing is a teleporter to a different dimension. Fall off and you wake up in your
 * own bed in the Overworld - there is no floor to fall onto.
 */
public class TeleporterStairsChunkGenerator extends ChunkGenerator {
    public static final Codec<TeleporterStairsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, TeleporterStairsChunkGenerator::new)
    );

    public static final int BASE_X = 8;
    public static final int BASE_Z = 8;
    public static final int BASE_Y = 64;
    /** How many landings (each is a step of the switchback). */
    public static final int LANDINGS = 7;
    public static final int STEP_RUN = 4;

    public TeleporterStairsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Y of the nth landing. */
    public static int landingY(int index) {
        return BASE_Y + index * 5 + 2;
    }

    /** X of the nth landing (a switchback, so the staircase stays over one spot). */
    public static int landingX(int index) {
        return BASE_X + 6 + (index % 2 == 0 ? index * 3 : -index * 3);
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
        BlockState step = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState trim = Blocks.RED_WOOL.defaultBlockState();

        // The staircase only exists around the spawn sector; the rest of the sky is empty.
        if (minX + 16 < -80 || minX > 160 || minZ + 16 < -40 || minZ > 80) {
            return CompletableFuture.completedFuture(chunk);
        }

        // First flight: from the bottom landing up to the first switchback
        for (int i = 0; i < LANDINGS; i++) {
            int y = landingY(i);
            int x0 = landingX(i);
            int x1 = i + 1 < LANDINGS ? landingX(i + 1) : x0;
            int from = Math.min(x0, x1);
            int to = Math.max(x0, x1);
            for (int x = from; x <= to; x++) {
                int height = y - (int) Math.round((double) (Math.abs(x - x0)) / Math.max(1, Math.abs(x1 - x0)) * 4.0D);
                for (int dz = -1; dz <= 1; dz++) {
                    setInChunk(chunk, minX, minZ, x, height, BASE_Z + dz, step);
                    setInChunk(chunk, minX, minZ, x, height - 1, BASE_Z + dz, trim);
                }
            }
            // landing platform with checkerboard trim
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    BlockState floor = ((dx + dz) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState()
                            : Blocks.BLACK_CONCRETE.defaultBlockState();
                    setInChunk(chunk, minX, minZ, x0 + dx, y, BASE_Z + dz, floor);
                }
            }
            // gate at the back of each landing (filled in by the director with the matching portal)
            for (int dy = 1; dy <= 3; dy++) {
                setInChunk(chunk, minX, minZ, x0, y + dy, BASE_Z + 3, Blocks.AIR.defaultBlockState());
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        RandomSource rng = RandomSource.create(level.getSeed() ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L
                + chunk.getPos().z * 0x2545F4914F6CDD1DL));
        // floating islands of picture frames, far away, so the sky is not quite empty
        if (rng.nextInt(14) == 0) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            int wy = 90 + rng.nextInt(60);
            if (Math.hypot(wx, wz) > 90) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        setInChunk(chunk, minX, minZ, wx + dx, wy, wz + dz, Blocks.RED_CONCRETE.defaultBlockState());
                    }
                }
                setInChunk(chunk, minX, minZ, wx, wy + 1, wz, Blocks.SMOOTH_QUARTZ.defaultBlockState());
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
        info.add("falling returns you to your bed");
    }
}
