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
 * Under Void: Endless foggy columned hall with grey floor, 2x2 checkerboard ceiling,
 * and a luminous cross structure at the world center (0, 65, 0). Standing near the
 * cross for 30 seconds returns the player to the Overworld.
 */
public class UnderVoidChunkGenerator extends ChunkGenerator {
    public static final Codec<UnderVoidChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, UnderVoidChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int CEILING_Y = 79;

    public UnderVoidChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static boolean isPillarColumn(int wx, int wz) {
        // Keep central arena around (0, 0) open so the center cross stands clearly
        if (Math.abs(wx) <= 7 && Math.abs(wz) <= 7) {
            return false;
        }
        int mx = Math.floorMod(wx, 16);
        int mz = Math.floorMod(wz, 16);
        return (mx == 7 || mx == 8) && (mz == 7 || mz == 8);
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
        return FLOOR_Y;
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
        BlockState floor = ModBlocks.VOID_FLOOR.get().defaultBlockState();
        BlockState pillar = ModBlocks.VOID_PILLAR.get().defaultBlockState();
        BlockState cWhite = ModBlocks.VOID_CEILING_WHITE.get().defaultBlockState();
        BlockState cDark = ModBlocks.VOID_CEILING_DARK.get().defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                boolean isPillar = isPillarColumn(wx, wz);
                boolean lightSquare = ((Math.floorDiv(wx, 2) + Math.floorDiv(wz, 2)) & 1) == 0;

                pos.set(lx, -64, lz);
                chunk.setBlockState(pos, bedrock, false);

                for (int y = -63; y <= FLOOR_Y; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, floor, false);
                }

                if (isPillar) {
                    for (int y = FLOOR_Y + 1; y < CEILING_Y; y++) {
                        pos.set(lx, y, lz);
                        chunk.setBlockState(pos, pillar, false);
                    }
                }

                pos.set(lx, CEILING_Y, lz);
                chunk.setBlockState(pos, lightSquare ? cWhite : cDark, false);

                for (int y = CEILING_Y + 1; y <= CEILING_Y + 3; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, cDark, false);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        if (minX <= 3 && minX + 15 >= -3 && minZ <= 3 && minZ + 15 >= -3) {
            BlockState cross = ModBlocks.VOID_CROSS_BLOCK.get().defaultBlockState();
            // Ground cross inlaid at (0, 64, 0)
            for (int i = -2; i <= 2; i++) {
                setInChunk(chunk, minX, minZ, i, FLOOR_Y, 0, cross);
                setInChunk(chunk, minX, minZ, 0, FLOOR_Y, i, cross);
            }
            // Standing cross centerpiece at (0, 65..70, 0)
            for (int y = FLOOR_Y + 1; y <= FLOOR_Y + 6; y++) {
                setInChunk(chunk, minX, minZ, 0, y, 0, cross);
            }
            setInChunk(chunk, minX, minZ, -1, FLOOR_Y + 4, 0, cross);
            setInChunk(chunk, minX, minZ, 1, FLOOR_Y + 4, 0, cross);
            setInChunk(chunk, minX, minZ, -2, FLOOR_Y + 4, 0, cross);
            setInChunk(chunk, minX, minZ, 2, FLOOR_Y + 4, 0, cross);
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
        return FLOOR_Y + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        boolean pillar = isPillarColumn(x, z);
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) states[i] = Blocks.BEDROCK.defaultBlockState();
            else if (y <= FLOOR_Y) states[i] = ModBlocks.VOID_FLOOR.get().defaultBlockState();
            else if (pillar && y < CEILING_Y) states[i] = ModBlocks.VOID_PILLAR.get().defaultBlockState();
            else if (y >= CEILING_Y && y <= CEILING_Y + 3) states[i] = ModBlocks.VOID_CEILING_DARK.get().defaultBlockState();
            else states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Under Void");
    }
}
