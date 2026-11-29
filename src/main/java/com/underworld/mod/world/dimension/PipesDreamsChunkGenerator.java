package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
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

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The Pipes Dreams: endless black void tangled with glowing multi-colored 3D pipes.
 * Falling off the pipes warps the player to Sky City or The Fun World.
 */
public class PipesDreamsChunkGenerator extends ChunkGenerator {
    public static final Codec<PipesDreamsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, PipesDreamsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Y = 72;
    public static final int SPAWN_Z = 8;

    public PipesDreamsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static long mixHash(long a, long b, long c) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ c * 0x165667B19E3779F9L;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return h;
    }

    private static BlockState pipeByIndex(int colorIndex) {
        return switch (Math.floorMod(colorIndex, 5)) {
            case 0 -> ModBlocks.PIPE_RED.get().defaultBlockState();
            case 1 -> ModBlocks.PIPE_GREEN.get().defaultBlockState();
            case 2 -> ModBlocks.PIPE_YELLOW.get().defaultBlockState();
            case 3 -> ModBlocks.PIPE_WHITE.get().defaultBlockState();
            default -> ModBlocks.PIPE_BLUE.get().defaultBlockState();
        };
    }

    @Nullable
    private static BlockState getPipeBlockAt(int wx, int wy, int wz) {
        if (wy < 22 || wy > 168) {
            return null;
        }

        // Guaranteed crossing spawn pipes around (8, 70..71, 8) so the player spawns safely atop pipes
        if (Math.abs(wz - 8) <= 1 && wy >= 69 && wy <= 71 && wx >= -28 && wx <= 44) {
            return ModBlocks.PIPE_WHITE.get().defaultBlockState();
        }
        if (Math.abs(wx - 8) <= 1 && wy >= 69 && wy <= 71 && wz >= -24 && wz <= 48) {
            return ModBlocks.PIPE_BLUE.get().defaultBlockState();
        }
        if (Math.abs(wz - 17) <= 1 && wy >= 75 && wy <= 77) {
            return ModBlocks.PIPE_RED.get().defaultBlockState();
        }
        if (Math.abs(wx - 19) <= 1 && wy >= 63 && wy <= 65) {
            return ModBlocks.PIPE_YELLOW.get().defaultBlockState();
        }

        // 1. Long horizontal X-axis pipe lines grouped in 14x14 Z-Y lanes
        int laneZ = Math.floorDiv(wz, 14);
        int laneY = Math.floorDiv(wy, 14);
        long hx = mixHash(laneZ, laneY, 101L);
        if (Math.floorMod(hx, 10) < 7) {
            int centerZ = laneZ * 14 + 3 + (int) Math.floorMod(hx >> 4, 8);
            int centerY = laneY * 14 + 3 + (int) Math.floorMod(hx >> 9, 8);
            if (centerY >= 26 && centerY <= 162) {
                int dz = Math.abs(wz - centerZ);
                int dy = Math.abs(wy - centerY);
                boolean collar = Math.floorMod(wx, 18) == 0;
                boolean inside = collar ? (dz <= 1 && dy <= 1) : (dz + dy <= 1 || (dz <= 1 && dy <= 1 && (hx & 32L) != 0L));
                if (inside) {
                    int segShift = Math.floorDiv(wx + (int) Math.floorMod(hx, 9), 28);
                    int color = (int) Math.floorMod(hx + segShift * 3L, 5);
                    return pipeByIndex(color);
                }
            }
        }

        // 2. Long horizontal Z-axis pipe lines grouped in 14x14 X-Y lanes
        int laneX = Math.floorDiv(wx, 14);
        int laneYz = Math.floorDiv(wy, 14);
        long hz = mixHash(laneX, laneYz, 202L);
        if (Math.floorMod(hz, 10) < 7) {
            int centerX = laneX * 14 + 3 + (int) Math.floorMod(hz >> 4, 8);
            int centerY = laneYz * 14 + 3 + (int) Math.floorMod(hz >> 9, 8);
            if (centerY >= 26 && centerY <= 162) {
                int dx = Math.abs(wx - centerX);
                int dy = Math.abs(wy - centerY);
                boolean collar = Math.floorMod(wz, 18) == 0;
                boolean inside = collar ? (dx <= 1 && dy <= 1) : (dx + dy <= 1 || (dx <= 1 && dy <= 1 && (hz & 32L) != 0L));
                if (inside) {
                    int segShift = Math.floorDiv(wz + (int) Math.floorMod(hz, 9), 28);
                    int color = (int) Math.floorMod(hz + segShift * 2L, 5);
                    return pipeByIndex(color);
                }
            }
        }

        // 3. Vertical Y-axis pipe columns linking layers in 16x16 X-Z sectors
        int secX = Math.floorDiv(wx, 16);
        int secZ = Math.floorDiv(wz, 16);
        long hv = mixHash(secX, secZ, 303L);
        if (Math.floorMod(hv, 10) < 6) {
            int colX = secX * 16 + 3 + (int) Math.floorMod(hv >> 4, 10);
            int colZ = secZ * 16 + 3 + (int) Math.floorMod(hv >> 9, 10);
            int minYCol = 24 + (int) Math.floorMod(hv >> 14, 36);
            int maxYCol = 96 + (int) Math.floorMod(hv >> 20, 68);
            if (wy >= minYCol && wy <= maxYCol) {
                int dx = Math.abs(wx - colX);
                int dz = Math.abs(wz - colZ);
                boolean collar = Math.floorMod(wy, 14) == 0;
                if (collar ? (dx <= 1 && dz <= 1) : (dx + dz <= 1)) {
                    int color = (int) Math.floorMod((hv >> 24) + Math.floorDiv(wy, 32), 5);
                    return pipeByIndex(color);
                }
            }
        }

        return null;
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
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                for (int y = 22; y <= 168; y++) {
                    BlockState pipe = getPipeBlockAt(wx, y, wz);
                    if (pipe != null) {
                        pos.set(lx, y, lz);
                        chunk.setBlockState(pos, pipe, false);
                    }
                }
                // Ensure immediate spawn headroom at (8, 72..75, 8) is air
                if (Math.abs(wx - SPAWN_X) <= 1 && Math.abs(wz - SPAWN_Z) <= 1) {
                    for (int y = SPAWN_Y; y <= SPAWN_Y + 3; y++) {
                        pos.set(lx, y, lz);
                        chunk.setBlockState(pos, air, false);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        for (int y = 168; y >= 22; y--) {
            if (getPipeBlockAt(x, y, z) != null) {
                return y + 1;
            }
        }
        return SPAWN_Y;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] column = new BlockState[height];
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            BlockState pipe = getPipeBlockAt(x, y, z);
            column[i] = pipe != null ? pipe : air;
        }
        return new NoiseColumn(minY, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("The Pipes Dreams");
    }
}
