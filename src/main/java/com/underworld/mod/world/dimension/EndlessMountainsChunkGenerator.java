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
 * Endless Mountains, rebuilt from the reference photograph.
 *
 * <p>The reference is not a jagged alpine ridge: it is an enormous, quiet, rolling grassland
 * with soft rounded hills, a single dirt track winding up the middle of a valley, one huge
 * lattice power pylon on the horizon, and a deep blue sky with low cloud. Muted olive green,
 * hazy distance, no trees to speak of.
 *
 * <p>So: long low-frequency hills only (nothing sharp), olive grass, one straight dirt track
 * running north from spawn, and transmission pylons placed along it at wide intervals - the
 * line that gives the dimension its whole point of view.
 */
public class EndlessMountainsChunkGenerator extends ChunkGenerator {
    public static final Codec<EndlessMountainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, EndlessMountainsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    public static final int STAIRS_X = 46;
    public static final int STAIRS_Z = 30;
    /** The track runs along this X. */
    public static final int TRACK_X = 8;
    public static final int TRACK_HALF_WIDTH = 1;
    /** A pylon every this many blocks along the track. */
    public static final int PYLON_SPACING = 96;

    public EndlessMountainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /**
     * Soft rolling hills: only two very low frequencies, both sine-based, so there is never a
     * cliff or a peak - exactly the rounded horizon of the reference.
     */
    public static int getSurfaceY(int wx, int wz) {
        double broad = Math.sin(wx * 0.0032D) * Math.cos(wz * 0.0024D) * 11.0D
                + Math.sin((wx * 0.0016D) + (wz * 0.0021D)) * 7.0D;
        double ripple = Math.sin(wx * 0.011D + 1.7D) * Math.cos(wz * 0.0095D) * 2.2D;
        double valley = -Math.exp(-Math.pow((wx - TRACK_X) / 26.0D, 2.0D)) * 3.0D;
        return Mth.clamp((int) Math.round(72.0D + broad + ripple + valley), 56, 108);
    }

    public static boolean isTrack(int wx) {
        return Math.abs(wx - TRACK_X) <= TRACK_HALF_WIDTH;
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
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return 62;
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

        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState grass = ModBlocks.MOUNTAIN_GRASS_BLOCK.get().defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState track = Blocks.DIRT_PATH.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surface = getSurfaceY(wx, wz);
                boolean onTrack = isTrack(wx);
                for (int y = -64; y <= surface; y++) {
                    pos.set(lx, y, lz);
                    if (y <= -60) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y < surface - 3) {
                        chunk.setBlockState(pos, y < -16 ? deepslate : stone, false);
                    } else if (y < surface) {
                        chunk.setBlockState(pos, dirt, false);
                    } else {
                        chunk.setBlockState(pos, onTrack ? track : grass, false);
                    }
                }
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
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 0x2545F4914F6CDD1DL + cz * 0x9E3779B97F4A7C15L));

        // The transmission line: a lattice pylon every PYLON_SPACING blocks along the track.
        int pylonZ = Math.floorDiv(minZ, PYLON_SPACING) * PYLON_SPACING;
        if (pylonZ >= minZ - 8 && pylonZ <= minZ + 16) {
            int baseY = getSurfaceY(TRACK_X + 6, pylonZ);
            placePylon(chunk, minX, minZ, TRACK_X + 6, baseY, pylonZ);
        }

        // Very sparse shrubs, never trees: the reference horizon is clean.
        for (int i = 0; i < 4; i++) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            if (isTrack(wx)) {
                continue;
            }
            int y = getSurfaceY(wx, wz);
            if (rng.nextInt(5) == 0) {
                setInChunk(chunk, minX, minZ, wx, y + 1, wz, Blocks.GRASS.defaultBlockState());
            } else if (rng.nextInt(9) == 0) {
                setInChunk(chunk, minX, minZ, wx, y + 1, wz, Blocks.DANDELION.defaultBlockState());
            }
        }

        // The stone stairway back up to Sky City.
        if (STAIRS_X >= minX && STAIRS_X < minX + 16 && STAIRS_Z >= minZ && STAIRS_Z < minZ + 16) {
            placeSkyStairs(chunk, minX, minZ);
        }

        // A portal back into the Infinite Caves, at a fixed spot near spawn.
        if (44 >= minX && 44 < minX + 16 && -6 >= minZ && -6 < minZ + 16) {
            int y = getSurfaceY(44, -6);
            for (int dy = 0; dy < 3; dy++) {
                setInChunk(chunk, minX, minZ, 44, y + 1 + dy, -6, ModBlocks.INFINITE_CAVES_PORTAL.get().defaultBlockState());
            }
            setInChunk(chunk, minX, minZ, 44, y, -6, Blocks.STONE_BRICKS.defaultBlockState());
        }
    }

    /**
     * A lattice transmission pylon: four splayed legs, three cross-arms, and the catenary wires
     * running away along the line. The reference has exactly one of these, huge, dead ahead.
     */
    private static void placePylon(ChunkAccess chunk, int minX, int minZ, int cx, int baseY, int cz) {
        BlockState steel = ModBlocks.PYLON_STEEL.get().defaultBlockState();
        int height = 34;
        for (int y = 0; y <= height; y++) {
            double taper = 1.0D - (double) y / height * 0.72D;
            int half = Math.max(1, (int) Math.round(3.0D * taper));
            setInChunk(chunk, minX, minZ, cx - half, baseY + y, cz - half, steel);
            setInChunk(chunk, minX, minZ, cx + half, baseY + y, cz - half, steel);
            setInChunk(chunk, minX, minZ, cx - half, baseY + y, cz + half, steel);
            setInChunk(chunk, minX, minZ, cx + half, baseY + y, cz + half, steel);
            if (y % 6 == 0) {
                for (int dx = -half; dx <= half; dx++) {
                    setInChunk(chunk, minX, minZ, cx + dx, baseY + y, cz - half, steel);
                    setInChunk(chunk, minX, minZ, cx + dx, baseY + y, cz + half, steel);
                }
                for (int dz = -half; dz <= half; dz++) {
                    setInChunk(chunk, minX, minZ, cx - half, baseY + y, cz + dz, steel);
                    setInChunk(chunk, minX, minZ, cx + half, baseY + y, cz + dz, steel);
                }
            }
        }
        // three cross-arms with insulators
        for (int armY : new int[]{baseY + 18, baseY + 24, baseY + 30}) {
            for (int dx = -9; dx <= 9; dx++) {
                setInChunk(chunk, minX, minZ, cx + dx, armY, cz, steel);
            }
            for (int dx : new int[]{-9, -5, 5, 9}) {
                setInChunk(chunk, minX, minZ, cx + dx, armY - 1, cz, Blocks.GLASS.defaultBlockState());
            }
        }
    }

    private static void placeSkyStairs(ChunkAccess chunk, int minX, int minZ) {
        int baseY = getSurfaceY(STAIRS_X, STAIRS_Z);
        for (int step = 0; step < 40; step++) {
            int y = baseY + step;
            setInChunk(chunk, minX, minZ, STAIRS_X, y, STAIRS_Z, Blocks.STONE_BRICKS.defaultBlockState());
            setInChunk(chunk, minX, minZ, STAIRS_X + 1, y, STAIRS_Z, Blocks.STONE_BRICKS.defaultBlockState());
            if (step % 8 == 0) {
                setInChunk(chunk, minX, minZ, STAIRS_X, y + 1, STAIRS_Z, Blocks.AIR.defaultBlockState());
                setInChunk(chunk, minX, minZ, STAIRS_X + 1, y + 1, STAIRS_Z, Blocks.AIR.defaultBlockState());
            }
        }
        // the cloud gate at the top takes you back to Sky City
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, STAIRS_X, baseY + 40 + dy, STAIRS_Z,
                    ModBlocks.MOUNTAIN_SKY_GATE.get().defaultBlockState());
        }
    }

    private static void setInChunk(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
        int lx = wx - minX;
        int lz = wz - minZ;
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16 && wy >= -64 && wy < 320) {
            chunk.setBlockState(new BlockPos(lx, wy, lz), state, false);
        }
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
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y <= -60) {
                states[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < surface - 3) {
                states[i] = Blocks.STONE.defaultBlockState();
            } else if (y < surface) {
                states[i] = Blocks.DIRT.defaultBlockState();
            } else if (y == surface) {
                states[i] = isTrack(x) ? Blocks.DIRT_PATH.defaultBlockState()
                        : ModBlocks.MOUNTAIN_GRASS_BLOCK.get().defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Endless Mountains");
        info.add("surface: " + getSurfaceY(pos.getX(), pos.getZ()));
    }
}
