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

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * The Hall: an infinite bright serene gallery tunnel with vivid green turf down the middle,
 * stepped white terraces on both sides, open daylight arches, and zero entities.
 */
public class HallChunkGenerator extends ChunkGenerator {
    public static final Codec<HallChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HallChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;

    public HallChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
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
        return 128;
    }

    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    private static BlockState blockAt(int wx, int y, int wz) {
        int az = Math.abs(wz);
        if (az > 8) {
            return Blocks.AIR.defaultBlockState();
        }
        // Solid sub-floor foundation across the gallery width
        if (az <= 6) {
            if (y == 61) return Blocks.BEDROCK.defaultBlockState();
            if (y == 62 || y == 63) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
        }

        // Center vivid green lawn corridor (wz in -2..2)
        if (az <= 2) {
            if (y == FLOOR_Y) return ModBlocks.FUN_GRASS_BLOCK.get().defaultBlockState();
        }

        // Stepped white marble/quartz terraces along both sides
        if (az == 3 && y == FLOOR_Y) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
        if (az == 4 && (y == FLOOR_Y || y == FLOOR_Y + 1)) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
        if (az == 5 && (y >= FLOOR_Y && y <= FLOOR_Y + 2)) return Blocks.SMOOTH_QUARTZ.defaultBlockState();
        if (az == 6 && (y >= FLOOR_Y && y <= FLOOR_Y + 3)) return Blocks.WHITE_CONCRETE.defaultBlockState();

        // Outer open daylight colonnade at |wz| == 6 with invisible safety barriers at |wz| == 7
        boolean pillarX = Math.floorMod(wx, 8) == 0;
        if (az == 6 && y >= FLOOR_Y + 4 && y <= FLOOR_Y + 10) {
            if (pillarX || y >= FLOOR_Y + 10) {
                return Blocks.WHITE_CONCRETE.defaultBlockState();
            }
        }
        if (az == 7 && y >= FLOOR_Y + 4 && y <= FLOOR_Y + 9) {
            return Blocks.BARRIER.defaultBlockState();
        }

        // Angled white roof vault with central daylight skylight slit (|wz| <= 1 stays open to bright light)
        if (az == 5 && (y == FLOOR_Y + 11 || y == FLOOR_Y + 12)) return Blocks.WHITE_CONCRETE.defaultBlockState();
        if (az == 4 && (y == FLOOR_Y + 12 || y == FLOOR_Y + 13)) return Blocks.WHITE_CONCRETE.defaultBlockState();
        if (az == 3 && (y == FLOOR_Y + 13 || y == FLOOR_Y + 14)) return Blocks.WHITE_CONCRETE.defaultBlockState();
        if (az == 2 && y == FLOOR_Y + 14) return Blocks.WHITE_CONCRETE.defaultBlockState();

        // Periodic bright cross-beams overhead
        if (Math.floorMod(wx, 6) == 0 && az <= 2 && y == FLOOR_Y + 15) {
            return Blocks.WHITE_CONCRETE.defaultBlockState();
        }
        // Soft hidden light ribs along upper wall edges so interior looks crisp and luminous
        if (az == 5 && Math.floorMod(wx, 4) == 0 && y == FLOOR_Y + 11) {
            return Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState();
        }

        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                if (Math.abs(wz) > 8) {
                    continue;
                }
                for (int y = 61; y <= FLOOR_Y + 15; y++) {
                    BlockState state = blockAt(wx, y, wz);
                    if (!state.isAir()) {
                        pos.set(lx, y, lz);
                        chunk.setBlockState(pos, state, false);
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
        return Math.abs(z) <= 2 ? FLOOR_Y + 1 : FLOOR_Y + 4;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] column = new BlockState[height];
        for (int i = 0; i < height; i++) {
            column[i] = blockAt(x, minY + i, z);
        }
        return new NoiseColumn(minY, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("The Hall X=" + pos.getX());
    }
}
