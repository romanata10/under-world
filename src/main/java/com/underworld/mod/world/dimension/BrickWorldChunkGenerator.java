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
 * "the other brick world":
 * Classic late-2000s Roblox Happy Home aesthetic — bright studded green baseplate,
 * beige brick house with gabled red roof, chimney & arched windows, yellow slide,
 * bordered grey paths, dark green triangular pine trees, colorful cube builds, and white arches.
 */
public class BrickWorldChunkGenerator extends ChunkGenerator {
    public static final Codec<BrickWorldChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, BrickWorldChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int SECTOR_SIZE = 64;
    public static final int SPAWN_X = 28;
    public static final int SPAWN_Z = 42;

    public BrickWorldChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static long mixHash(long a, long b) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xBF58476D1CE4E5B9L ^ 0x1337BEEFL;
        h ^= (h >>> 30);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 27);
        return h;
    }

    @Nullable
    private static BlockState pineTreeAt(int wx, int y, int wz, int tx, int tz, int scale) {
        int dx = Math.abs(wx - tx);
        int dz = Math.abs(wz - tz);
        if (dx > 3 || dz > 3) {
            return null;
        }
        int trunkH = 2 + scale;
        if (dx == 0 && dz == 0 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + trunkH) {
            return Blocks.DARK_OAK_LOG.defaultBlockState();
        }
        int foliageStart = FLOOR_Y + trunkH;
        int foliageH = 6 + scale * 2;
        if (y >= foliageStart && y <= foliageStart + foliageH) {
            int rel = y - foliageStart;
            int radius = Math.max(0, (foliageH - rel) / 2);
            if (dx <= radius && dz <= radius) {
                return ((rel & 1) == 0) ? Blocks.GREEN_TERRACOTTA.defaultBlockState() : Blocks.GREEN_CONCRETE.defaultBlockState();
            }
        }
        return null;
    }

    @Nullable
    private static BlockState classicHouseAt(int lx, int y, int lz, int ox, int oz, boolean withExitPortal) {
        int dx = lx - ox;
        int dz = lz - oz;
        // Footprint: dx in [0..12], dz in [0..10]
        if (dx < 0 || dx > 12 || dz < 0 || dz > 10) {
            return null;
        }
        // Chimney on left slope
        if (dx >= 2 && dx <= 3 && dz >= 4 && dz <= 5 && y >= FLOOR_Y + 5 && y <= FLOOR_Y + 12) {
            return ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState();
        }
        // Pitched red roof (ridge along X axis centered at dz = 5)
        if (y >= FLOOR_Y + 6 && y <= FLOOR_Y + 11) {
            int roofOffset = y - (FLOOR_Y + 6);
            int minDz = Math.max(0, roofOffset);
            int maxDz = Math.min(10, 10 - roofOffset);
            if (dz >= minDz && dz <= maxDz) {
                // Fill gable ends with beige brick wall below the slope
                if ((dx == 0 || dx == 12) && dz > minDz && dz < maxDz) {
                    return ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState();
                }
                if (dz == minDz || dz == maxDz || y == FLOOR_Y + 11) {
                    return ModBlocks.BRICK_HOUSE_ROOF.get().defaultBlockState();
                }
            }
            return null;
        }

        if (y < FLOOR_Y || y > FLOOR_Y + 5) {
            return null;
        }
        // Indoor checkered beige floor
        if (y == FLOOR_Y) {
            return ((dx + dz) & 1) == 0 ? ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState() : Blocks.SANDSTONE.defaultBlockState();
        }
        // Exit portal centered safely inside the classic house
        if (withExitPortal && dx == 4 && dz == 5 && (y == FLOOR_Y + 1 || y == FLOOR_Y + 2)) {
            return ModBlocks.BRICK_WORLD_EXIT_PORTAL.get().defaultBlockState();
        }
        // Warm interior glow
        if (dx == 6 && dz == 5 && y == FLOOR_Y + 5) {
            return Blocks.GLOWSTONE.defaultBlockState();
        }

        boolean outerWall = (dx == 0 || dx == 12 || dz == 0 || dz == 10);
        if (!outerWall) {
            return null;
        }

        // Front doorway facing East (+X toward the grey path) & South (+Z)
        if (dx == 12 && dz >= 4 && dz <= 6 && y <= FLOOR_Y + 3) {
            if (y == FLOOR_Y + 3 && (dz == 4 || dz == 6)) {
                return ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState();
            }
            return null;
        }
        if (dz == 10 && dx >= 5 && dx <= 7 && y <= FLOOR_Y + 3) {
            if (y == FLOOR_Y + 3 && (dx == 5 || dx == 7)) {
                return ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState();
            }
            return null;
        }

        // Arched golden windows on left/right walls
        if ((dz == 0 || dz == 10) && (dx == 2 || dx == 3 || dx == 9 || dx == 10) && (y == FLOOR_Y + 2 || y == FLOOR_Y + 3)) {
            return Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
        }
        if (dx == 0 && (dz == 3 || dz == 4 || dz == 6 || dz == 7) && (y == FLOOR_Y + 2 || y == FLOOR_Y + 3)) {
            return Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
        }

        return ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState();
    }

    @Nullable
    private static BlockState yellowSlideAt(int lx, int y, int lz, int ox, int oz) {
        int dx = lx - ox;
        int dz = lz - oz;
        // Yellow slide facing South (+Z) with ladder on North (-Z)
        if (dx < 0 || dx > 2 || dz < 0 || dz > 7) {
            return null;
        }
        if (dz == 0 && (dx == 0 || dx == 2) && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 5) {
            return ModBlocks.BRICK_STUD_BLUE.get().defaultBlockState();
        }
        if (dz == 1 && y == FLOOR_Y + 5) {
            return ModBlocks.BRICK_STUD_YELLOW.get().defaultBlockState();
        }
        if (dz >= 2 && dz <= 6) {
            int slideY = FLOOR_Y + 6 - dz;
            if (y == slideY || (y == slideY + 1 && (dx == 0 || dx == 2))) {
                return ModBlocks.BRICK_STUD_YELLOW.get().defaultBlockState();
            }
        }
        return null;
    }

    @Nullable
    private static BlockState whiteArchAt(int lx, int y, int lz, int ox, int oz) {
        int dx = lx - ox;
        int dz = lz - oz;
        if (Math.abs(dx) > 1 || Math.abs(dz) > 4 || y < FLOOR_Y + 1 || y > FLOOR_Y + 8) {
            return null;
        }
        boolean pillar = Math.abs(dz) == 4 && y <= FLOOR_Y + 7;
        boolean topBeam = y >= FLOOR_Y + 7;
        boolean cornerFill = y == FLOOR_Y + 6 && Math.abs(dz) == 3;
        if (pillar || topBeam || cornerFill) {
            return ModBlocks.BRICK_STUD_WHITE.get().defaultBlockState();
        }
        return null;
    }

    @Nullable
    private static BlockState cubeBuildAt(int lx, int y, int lz, int cx, int cz, int halfSize, int height, BlockState block) {
        int dx = Math.abs(lx - cx);
        int dz = Math.abs(lz - cz);
        if (dx <= halfSize && dz <= halfSize && y >= FLOOR_Y + 1 && y <= FLOOR_Y + height) {
            return block;
        }
        return null;
    }

    @Nullable
    private static BlockState getSpawnQuarterBlock(int lx, int y, int lz) {
        // Grey bordered pathways connecting house -> pine trees -> white arch & colored builds
        if (y == FLOOR_Y) {
            // Main east-west road at lz in [24..28]
            if (lz >= 24 && lz <= 28 && lx >= 8 && lx <= 62) {
                return (lz == 24 || lz == 28) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
            }
            // Spawn promenade running south from main road at lx in [26..30]
            if (lx >= 26 && lx <= 30 && lz >= 28 && lz <= 54) {
                return (lx == 26 || lx == 30) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
            }
            // Path spur to house entrance
            if (lx >= 20 && lx <= 26 && lz >= 28 && lz <= 32) {
                return (lz == 28 || lz == 32) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
            }
            return null;
        }

        // Classic beige house with red roof & chimney on left side (x: 8..20, z: 18..28)
        BlockState house = classicHouseAt(lx, y, lz, 8, 18, true);
        if (house != null) return house;

        // Yellow slide next to the house (x: 3..5, z: 20..27)
        BlockState slide = yellowSlideAt(lx, y, lz, 3, 20);
        if (slide != null) return slide;

        // Trio of dark-green angular pine trees in the center-north (matching reference image)
        BlockState tree;
        if ((tree = pineTreeAt(lx, y, lz, 25, 16, 1)) != null) return tree;
        if ((tree = pineTreeAt(lx, y, lz, 29, 18, 2)) != null) return tree;
        if ((tree = pineTreeAt(lx, y, lz, 33, 15, 1)) != null) return tree;

        // White arch over the eastern pathway
        BlockState arch = whiteArchAt(lx, y, lz, 48, 26);
        if (arch != null) return arch;

        // Distant & right-side colored plastic cube structures (beige, grey, black, white, yellow, red)
        BlockState cube;
        if ((cube = cubeBuildAt(lx, y, lz, 42, 16, 3, 7, ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 49, 13, 2, 10, ModBlocks.BRICK_STUD_PATH.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 55, 18, 3, 8, ModBlocks.BRICK_STUD_BLACK.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 54, 34, 3, 7, ModBlocks.BRICK_STUD_YELLOW.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 44, 38, 2, 6, ModBlocks.BRICK_STUD_RED.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 14, 44, 3, 6, ModBlocks.BRICK_STUD_BLUE.get().defaultBlockState())) != null) return cube;
        if ((cube = cubeBuildAt(lx, y, lz, 57, 46, 2, 9, ModBlocks.BRICK_STUD_WHITE.get().defaultBlockState())) != null) return cube;

        return null;
    }

    @Nullable
    private static BlockState getQuarterBlock(int sx, int sz, int wx, int y, int wz) {
        int lx = wx - sx * SECTOR_SIZE;
        int lz = wz - sz * SECTOR_SIZE;
        if (sx == 0 && sz == 0) {
            return getSpawnQuarterBlock(lx, y, lz);
        }

        long h = mixHash(sx, sz);
        // Connecting grey border road across every Brick World sector
        if (y == FLOOR_Y) {
            if (lz >= 24 && lz <= 28) {
                return (lz == 24 || lz == 28) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
            }
            if (lx >= 26 && lx <= 30) {
                return (lx == 26 || lx == 30) ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState() : ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
            }
            return null;
        }

        int theme = Math.floorMod((int) h, 4);
        BlockState s;
        if (theme == 0) {
            if ((s = classicHouseAt(lx, y, lz, 10, 8, false)) != null) return s;
            if ((s = yellowSlideAt(lx, y, lz, 42, 34)) != null) return s;
            if ((s = pineTreeAt(lx, y, lz, 44, 14, 1)) != null) return s;
            if ((s = pineTreeAt(lx, y, lz, 49, 16, 2)) != null) return s;
        } else if (theme == 1) {
            if ((s = whiteArchAt(lx, y, lz, 18, 26)) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 44, 14, 3, 9, ModBlocks.BRICK_STUD_RED.get().defaultBlockState())) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 48, 42, 4, 8, ModBlocks.BRICK_STUD_YELLOW.get().defaultBlockState())) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 14, 44, 3, 11, ModBlocks.BRICK_STUD_BLACK.get().defaultBlockState())) != null) return s;
        } else if (theme == 2) {
            if ((s = pineTreeAt(lx, y, lz, 12, 12, 2)) != null) return s;
            if ((s = pineTreeAt(lx, y, lz, 17, 14, 1)) != null) return s;
            if ((s = pineTreeAt(lx, y, lz, 21, 11, 1)) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 44, 40, 3, 7, ModBlocks.BRICK_STUD_BLUE.get().defaultBlockState())) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 14, 44, 3, 6, ModBlocks.BRICK_STUD_WHITE.get().defaultBlockState())) != null) return s;
        } else {
            if ((s = classicHouseAt(lx, y, lz, 38, 36, false)) != null) return s;
            if ((s = whiteArchAt(lx, y, lz, 28, 16)) != null) return s;
            if ((s = cubeBuildAt(lx, y, lz, 14, 14, 3, 8, ModBlocks.BRICK_HOUSE_WALL.get().defaultBlockState())) != null) return s;
        }
        return null;
    }

    private static BlockState blockAt(int wx, int y, int wz) {
        if (y == 0 || y == FLOOR_Y - 2) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        if (y == FLOOR_Y - 1) {
            return ModBlocks.BRICK_STUD_PATH.get().defaultBlockState();
        }
        int sx = Math.floorDiv(wx, SECTOR_SIZE);
        int sz = Math.floorDiv(wz, SECTOR_SIZE);
        if (y == FLOOR_Y) {
            BlockState roadOrFloor = getQuarterBlock(sx, sz, wx, y, wz);
            return roadOrFloor != null ? roadOrFloor : ModBlocks.BRICK_STUD_GRASS.get().defaultBlockState();
        }
        if (y > FLOOR_Y && y <= FLOOR_Y + 24) {
            BlockState feat = getQuarterBlock(sx, sz, wx, y, wz);
            if (feat != null) {
                return feat;
            }
        }
        return Blocks.AIR.defaultBlockState();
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

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                pos.set(lx, 0, lz);
                chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                pos.set(lx, FLOOR_Y - 2, lz);
                chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                pos.set(lx, FLOOR_Y - 1, lz);
                chunk.setBlockState(pos, ModBlocks.BRICK_STUD_PATH.get().defaultBlockState(), false);
                for (int y = FLOOR_Y; y <= FLOOR_Y + 24; y++) {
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
        for (int y = FLOOR_Y + 24; y >= FLOOR_Y; y--) {
            if (!blockAt(x, y, z).isAir()) {
                return y + 1;
            }
        }
        return FLOOR_Y + 1;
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
        info.add("the other brick world // 2007 baseplate");
    }
}
