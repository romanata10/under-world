package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
 * The Freedom: Bleached misty horizon populated by grey and white monolith pillars
 * of randomized heights (10-200 blocks) and widths (1-50 blocks).
 */
public class FreedomChunkGenerator extends ChunkGenerator {
    public static final Codec<FreedomChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, FreedomChunkGenerator::new)
    );

    public static final int FLOOR_Y = 32;
    public static final int SECTOR_SIZE = 64;

    public FreedomChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private record TowerSpec(boolean present, int minX, int maxX, int minZ, int maxZ, int topY, int palette) {
        static final TowerSpec NONE = new TowerSpec(false, 0, 0, 0, 0, 0, 0);
    }

    private static TowerSpec getTowerInSector(int sx, int sz) {
        if (sx == 0 && sz == 0) {
            // Place a striking landmark tower in sector (0, 0) away from spawn (8, 33, 8)
            return new TowerSpec(true, 26, 46, 28, 48, FLOOR_Y + 140, 1);
        }
        long h = mixHash(sx, sz);
        if (Math.floorMod(h, 100) >= 82) {
            return TowerSpec.NONE;
        }
        int wX = 1 + (int) Math.floorMod(h >> 4, 50);  // width 1..50
        int wZ = 1 + (int) Math.floorMod(h >> 11, 50); // depth 1..50
        int height = 10 + (int) Math.floorMod(h >> 18, 191); // height 10..200
        int centerX = sx * SECTOR_SIZE + 8 + (int) Math.floorMod(h >> 26, 48);
        int centerZ = sz * SECTOR_SIZE + 8 + (int) Math.floorMod(h >> 33, 48);

        int x0 = centerX - (wX / 2);
        int x1 = x0 + wX - 1;
        int z0 = centerZ - (wZ / 2);
        int z1 = z0 + wZ - 1;

        // Keep immediate spawn pad around (8, 8) clear
        if (x0 <= 18 && x1 >= -2 && z0 <= 18 && z1 >= -2) {
            return TowerSpec.NONE;
        }
        int palette = (int) Math.floorMod(h >> 40, 5);
        return new TowerSpec(true, x0, x1, z0, z1, FLOOR_Y + height, palette);
    }

    private static int[] getTowerColumnInfo(int wx, int wz) {
        int sx = Math.floorDiv(wx, SECTOR_SIZE);
        int sz = Math.floorDiv(wz, SECTOR_SIZE);
        int topY = FLOOR_Y;
        int palette = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                TowerSpec spec = getTowerInSector(sx + dx, sz + dz);
                if (!spec.present()) continue;
                if (wx >= spec.minX() && wx <= spec.maxX() && wz >= spec.minZ() && wz <= spec.maxZ()) {
                    if (spec.topY() > topY) {
                        topY = spec.topY();
                        palette = spec.palette();
                    }
                }
            }
        }
        return new int[]{topY, palette};
    }

    private static BlockState paletteBlock(int palette) {
        return switch (palette) {
            case 0 -> Blocks.WHITE_CONCRETE.defaultBlockState();
            case 1 -> Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            case 2 -> Blocks.GRAY_CONCRETE.defaultBlockState();
            case 3 -> Blocks.SMOOTH_STONE.defaultBlockState();
            default -> Blocks.QUARTZ_BLOCK.defaultBlockState();
        };
    }

    private static long mixHash(int x, int z) {
        long h = x * 341873128712L + z * 132897987541L + 0xF4EE88L;
        h ^= (h >>> 30);
        h *= 0xbf58476d1ce4e5b9L;
        h ^= (h >>> 27);
        h *= 0x94d049bb133111ebL;
        h ^= (h >>> 31);
        return h;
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
        BlockState sub = Blocks.STONE.defaultBlockState();
        BlockState horizon = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int[] tower = getTowerColumnInfo(wx, wz);
                int topY = tower[0];
                BlockState towerBlock = paletteBlock(tower[1]);

                pos.set(lx, -64, lz);
                chunk.setBlockState(pos, bedrock, false);
                for (int y = -63; y < FLOOR_Y; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, sub, false);
                }
                pos.set(lx, FLOOR_Y, lz);
                chunk.setBlockState(pos, horizon, false);

                for (int y = FLOOR_Y + 1; y <= topY; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, towerBlock, false);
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
        return getTowerColumnInfo(x, z)[0] + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int topY = getTowerColumnInfo(x, z)[0];
        BlockState towerBlock = paletteBlock(getTowerColumnInfo(x, z)[1]);
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) states[i] = Blocks.BEDROCK.defaultBlockState();
            else if (y < FLOOR_Y) states[i] = Blocks.STONE.defaultBlockState();
            else if (y == FLOOR_Y) states[i] = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            else if (y <= topY) states[i] = towerBlock;
            else states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: The Freedom");
    }
}
