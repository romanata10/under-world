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
 * Endless mountains: nothing but mountains, forever.
 *
 * <p>Ridged noise over a wandering ridgeline, plus small sparse forests in the valleys. The
 * tunnels people keep finding are the caves the noise leaves behind, not carved ones - there
 * is no carver here, so what you see is what the heightmap says.
 */
public class EndlessMountainsChunkGenerator extends ChunkGenerator {
    public static final Codec<EndlessMountainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, EndlessMountainsChunkGenerator::new)
    );

    /** Roughly where you land when entering from the Caves. */
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** A stone stair back up into Sky City, in the first mountain ring. */
    public static final int STAIRS_X = 46;
    public static final int STAIRS_Z = 30;

    public EndlessMountainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Height of the terrain at a world column. */
    public static int getSurfaceY(int wx, int wz) {
        double ridge = ridged(wx * 0.0060D, wz * 0.0060D)
                * 74.0D * Math.min(1.0D, Math.hypot(wx, wz) / 260.0D);
        double hills = Math.sin(wx * 0.031D) * Math.cos(wz * 0.027D) * 5.0D
                + Math.sin((wx + wz) * 0.019D) * 4.0D;
        double base = 74.0D + hills;
        return Mth.clamp((int) Math.round(base + ridge), 40, 240);
    }

    /** Ridged multifractal-ish noise built from a cheap value hash, no dependency on the seed. */
    private static double ridged(double x, double z) {
        double sum = 0.0D;
        double amp = 1.0D;
        double freq = 1.0D;
        double norm = 0.0D;
        for (int octave = 0; octave < 5; octave++) {
            double n = Math.abs(valueNoise(x * freq, z * freq));
            sum += (1.0D - n) * amp;
            norm += amp;
            amp *= 0.55D;
            freq *= 2.07D;
        }
        return norm == 0.0D ? 0.0D : sum / norm;
    }

    private static double valueNoise(double x, double z) {
        int xi = Mth.floor(x);
        int zi = Mth.floor(z);
        double fx = x - xi;
        double fz = z - zi;
        double u = fx * fx * (3.0D - 2.0D * fx);
        double v = fz * fz * (3.0D - 2.0D * fz);
        double a = hash(xi, zi);
        double b = hash(xi + 1, zi);
        double c = hash(xi, zi + 1);
        double d = hash(xi + 1, zi + 1);
        return Mth.lerp(u, Mth.lerp(v, a, c), Mth.lerp(v, b, d)) * 2.0D - 1.0D;
    }

    private static double hash(int x, int z) {
        long h = x * 0x9E3779B97F4A7C15L + z * 0xC2B2AE3D27D4EB4FL;
        h ^= (h >>> 29);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 32);
        return (double) (h & 0xFFFFFFL) / (double) 0xFFFFFFL;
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
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surface = getSurfaceY(wx, wz);
                int dirtDepth = surface > 120 ? 1 : 3;
                for (int y = -64; y <= surface; y++) {
                    pos.set(lx, y, lz);
                    if (y <= -60) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y < surface - dirtDepth) {
                        chunk.setBlockState(pos, y < -16 ? deepslate : stone, false);
                    } else if (y < surface) {
                        chunk.setBlockState(pos, Blocks.DIRT.defaultBlockState(), false);
                    } else {
                        chunk.setBlockState(pos, surface > 150 ? snow : grass, false);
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

        // A small forest in the occasional valley
        if (Math.floorMod(cx * 31 + cz * 17, 7) == 0) {
            int trees = 3 + rng.nextInt(5);
            for (int i = 0; i < trees; i++) {
                int lx = 2 + rng.nextInt(12);
                int lz = 2 + rng.nextInt(12);
                int wx = minX + lx;
                int wz = minZ + lz;
                int y = getSurfaceY(wx, wz);
                if (y < 110) {
                    placeSpruce(chunk, minX, minZ, new BlockPos(wx, y + 1, wz), rng);
                }
            }
        }

        // Sparse boulders so the slopes read as rocky
        for (int i = 0; i < 3; i++) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            int y = getSurfaceY(wx, wz);
            setInChunk(chunk, minX, minZ, wx, y, wz, rng.nextBoolean() ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
                    : Blocks.COBBLESTONE.defaultBlockState());
        }

        // The stone stairway back up to Sky City, once
        if (STAIRS_X >= minX && STAIRS_X < minX + 16 && STAIRS_Z >= minZ && STAIRS_Z < minZ + 16) {
            placeSkyStairs(chunk, minX, minZ);
        }

        // A portal back into the Infinite Caves, at a fixed spot near spawn
        if (44 >= minX && 44 < minX + 16 && -6 >= minZ && -6 < minZ + 16) {
            int y = getSurfaceY(44, -6);
            for (int dy = 0; dy < 3; dy++) {
                setInChunk(chunk, minX, minZ, 44, y + 1 + dy, -6, ModBlocks.INFINITE_CAVES_PORTAL.get().defaultBlockState());
            }
            setInChunk(chunk, minX, minZ, 44, y, -6, Blocks.STONE_BRICKS.defaultBlockState());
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

    private static void placeSpruce(ChunkAccess chunk, int minX, int minZ, BlockPos base, RandomSource rng) {
        int height = 6 + rng.nextInt(5);
        for (int dy = 0; dy < height; dy++) {
            setInChunk(chunk, minX, minZ, base.getX(), base.getY() + dy, base.getZ(),
                    Blocks.SPRUCE_LOG.defaultBlockState());
        }
        for (int dy = 2; dy < height + 1; dy++) {
            int radius = dy > height - 3 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                        continue;
                    }
                    setInChunk(chunk, minX, minZ, base.getX() + dx, base.getY() + dy, base.getZ() + dz,
                            Blocks.SPRUCE_LEAVES.defaultBlockState());
                }
            }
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
                states[i] = surface > 150 ? Blocks.SNOW_BLOCK.defaultBlockState()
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
