package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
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

public class CoralReefChunkGenerator extends ChunkGenerator {
    public static final int SEA_LEVEL = 72;

    public static final Codec<CoralReefChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, CoralReefChunkGenerator::new)
    );

    public CoralReefChunkGenerator(BiomeSource biomeSource) {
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
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    public static int getFloorY(int wx, int wz) {
        double wave1 = Math.sin(wx * 0.042D) * Math.cos(wz * 0.038D) * 11.0D;
        double wave2 = Math.sin((wx + wz) * 0.09D) * 4.5D;
        double ridge = Math.cos(wx * 0.022D - wz * 0.026D) * 6.0D;
        int y = (int) Math.round(42.0D + wave1 + wave2 + ridge);
        return Mth.clamp(y, 24, 58);
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        BlockState limestone = ModBlocks.CORAL_LIMESTONE.get().defaultBlockState();
        BlockState abyssCoral = ModBlocks.ABYSS_CORAL_BLOCK.get().defaultBlockState();
        BlockState crimsonCoral = ModBlocks.CRIMSON_CORAL_BLOCK.get().defaultBlockState();
        BlockState glowCoral = ModBlocks.GLOW_CORAL_BLOCK.get().defaultBlockState();
        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int floorY = getFloorY(wx, wz);

                pos.set(lx, -64, lz);
                chunk.setBlockState(pos, bedrock, false);

                for (int y = -63; y < floorY - 3; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, y < 16 ? Blocks.DEEPSLATE.defaultBlockState() : limestone, false);
                }

                long hash = hash2(wx, wz);
                BlockState cap = switch ((int) Math.floorMod(hash, 8)) {
                    case 0, 1 -> limestone;
                    case 2 -> sand;
                    case 3 -> crimsonCoral;
                    case 4 -> abyssCoral;
                    case 5 -> glowCoral;
                    case 6 -> Blocks.BRAIN_CORAL_BLOCK.defaultBlockState();
                    default -> Blocks.TUBE_CORAL_BLOCK.defaultBlockState();
                };

                for (int y = floorY - 3; y <= floorY; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, y == floorY ? cap : limestone, false);
                }

                for (int y = floorY + 1; y <= SEA_LEVEL; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, water, false);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState glowCoral = ModBlocks.GLOW_CORAL_BLOCK.get().defaultBlockState();
        BlockState crimsonCoral = ModBlocks.CRIMSON_CORAL_BLOCK.get().defaultBlockState();
        BlockState abyssCoral = ModBlocks.ABYSS_CORAL_BLOCK.get().defaultBlockState();
        BlockState tubePlant = ModBlocks.CORAL_TUBE_PLANT.get().defaultBlockState();
        BlockState anemone = ModBlocks.REEF_ANEMONE.get().defaultBlockState();
        BlockState kelpPlant = ModBlocks.ABYSSAL_KELP_PLANT.get().defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int floorY = getFloorY(wx, wz);
                long h = hash2(wx * 13 + 7, wz * 17 + 11);

                // Tall branching reef spires
                int mod = (int) Math.floorMod(h, 43);
                if (mod == 0 && lx >= 2 && lx <= 13 && lz >= 2 && lz <= 13) {
                    int spireH = 4 + (int) Math.floorMod(h >> 4, 8);
                    BlockState body = switch ((int) Math.floorMod(h >> 8, 3)) {
                        case 0 -> crimsonCoral;
                        case 1 -> abyssCoral;
                        default -> glowCoral;
                    };
                    for (int dy = 1; dy <= spireH; dy++) {
                        int wy = floorY + dy;
                        if (wy >= SEA_LEVEL - 2) break;
                        pos.set(lx, wy, lz);
                        chunk.setBlockState(pos, dy == spireH ? glowCoral : body, false);
                        if (dy >= 2 && dy % 2 == 0) {
                            int armDx = ((h >> (dy + 3)) & 1) == 0 ? 1 : -1;
                            int armDz = ((h >> (dy + 5)) & 1) == 0 ? 1 : -1;
                            pos.set(lx + armDx, wy, lz);
                            chunk.setBlockState(pos, body, false);
                            pos.set(lx, wy, lz + armDz);
                            chunk.setBlockState(pos, glowCoral, false);
                        }
                    }
                    continue;
                }

                // Underwater reef plants on the seafloor (waterlogged!)
                int plantRoll = (int) Math.floorMod(h >> 3, 19);
                if (floorY + 1 < SEA_LEVEL - 1) {
                    if (plantRoll <= 2) {
                        pos.set(lx, floorY + 1, lz);
                        chunk.setBlockState(pos, tubePlant, false);
                    } else if (plantRoll == 3 || plantRoll == 4) {
                        pos.set(lx, floorY + 1, lz);
                        chunk.setBlockState(pos, anemone, false);
                    } else if (plantRoll == 5) {
                        pos.set(lx, floorY + 1, lz);
                        chunk.setBlockState(pos, kelpPlant, false);
                    }
                }
            }
        }
    }

    private static long hash2(int x, int z) {
        long h = x * 341873128712L + z * 132897987541L;
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        return h;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return type == Heightmap.Types.OCEAN_FLOOR_WG ? getFloorY(x, z) + 1 : SEA_LEVEL + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        BlockState[] states = new BlockState[height];
        int minY = level.getMinBuildHeight();
        int floorY = getFloorY(x, z);
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) states[i] = Blocks.BEDROCK.defaultBlockState();
            else if (y <= floorY) states[i] = ModBlocks.CORAL_LIMESTONE.get().defaultBlockState();
            else if (y <= SEA_LEVEL) states[i] = Blocks.WATER.defaultBlockState();
            else states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Coral Reef (2x Day/Night)");
    }
}
