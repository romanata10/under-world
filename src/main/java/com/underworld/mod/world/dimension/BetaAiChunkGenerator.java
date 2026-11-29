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
 * BETA_AI_TEST_01_VOID_UNDERINTERNET_404:
 * Late-90s / early-2000s 3D CGI AI test void featuring a black grid floor,
 * floating geometric shapes (purple spheres, cyan arches, yellow cubes, orange rings,
 * checkerboard ramps, green polygonal hills) and rare "the restart" exit buttons.
 */
public class BetaAiChunkGenerator extends ChunkGenerator {
    public static final Codec<BetaAiChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, BetaAiChunkGenerator::new)
    );

    public static final int FLOOR_Y = 48;
    public static final int SECTOR_SIZE = 32;

    public BetaAiChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static long mixHash(long a, long b) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xBF58476D1CE4E5B9L ^ 0x40404040L;
        h ^= (h >>> 30);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 27);
        return h;
    }

    public static boolean isRestartSector(int sx, int sz) {
        if (sx == 1 && sz == 0) {
            return true;
        }
        return Math.floorMod(sx, 3) == 1 && Math.floorMod(sz, 3) == 0;
    }

    @Nullable
    private static BlockState getShapeBlockInSector(int sx, int sz, int wx, int y, int wz) {
        int baseX = sx * SECTOR_SIZE;
        int baseZ = sz * SECTOR_SIZE;
        int lx = wx - baseX;
        int lz = wz - baseZ;
        if (lx < 0 || lx >= SECTOR_SIZE || lz < 0 || lz >= SECTOR_SIZE) {
            return null;
        }

        // Keep immediate spawn pad around (8, 49, 8) clear, while placing landmark CGI shapes nearby
        if (sx == 0 && sz == 0) {
            // Checkerboard path leading east toward sector (1, 0) where the restart button stands
            if (y == FLOOR_Y && lz >= 7 && lz <= 9 && lx >= 10) {
                return ((wx + wz) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
            }
            // Big floating purple sphere at (23, 62, 23)
            int dx = wx - 23;
            int dy = y - 62;
            int dz = wz - 23;
            if (dx * dx + dy * dy + dz * dz <= 36) {
                return Blocks.PURPLE_CONCRETE.defaultBlockState();
            }
            // Cyan arch at (16..20, 49..58, 3..5)
            if (lx >= 16 && lx <= 20 && lz >= 2 && lz <= 4 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 10) {
                if (lx == 16 || lx == 20 || y >= FLOOR_Y + 9) {
                    return Blocks.CYAN_CONCRETE.defaultBlockState();
                }
            }
            // Floating yellow cube at (5..9, 58..62, 22..26)
            if (lx >= 5 && lx <= 9 && lz >= 22 && lz <= 26 && y >= 58 && y <= 62) {
                return Blocks.YELLOW_CONCRETE.defaultBlockState();
            }
            return null;
        }

        // Restart button pedestal in restart sectors (e.g. (46, 50, 14) in sector (1,0))
        if (isRestartSector(sx, sz)) {
            int cx = baseX + 14;
            int cz = baseZ + 14;
            int dx = Math.abs(wx - cx);
            int dz = Math.abs(wz - cz);
            if (y == FLOOR_Y && Math.abs(wx - baseX - 8) <= 8 && Math.abs(wz - cz) <= 1) {
                return ((wx + wz) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
            }
            if (dx <= 2 && dz <= 2 && y == FLOOR_Y + 1) {
                return ((wx + wz) & 1) == 0 ? Blocks.CYAN_CONCRETE.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState();
            }
            if (dx == 0 && dz == 0 && y == FLOOR_Y + 2) {
                return ModBlocks.THE_RESTART_BUTTON.get().defaultBlockState();
            }
            // Skyward retro beacon marker above pedestal so players can spot "the restart" across shapes
            if (dx == 0 && dz == 0 && y >= FLOOR_Y + 8 && y <= FLOOR_Y + 52) {
                return (y % 4 == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
            }
            return null;
        }

        long h = mixHash(sx, sz);
        int kind = (int) Math.floorMod(h, 6);
        int cx = baseX + 10 + (int) Math.floorMod(h >> 4, 12);
        int cz = baseZ + 10 + (int) Math.floorMod(h >> 10, 12);

        return switch (kind) {
            case 0 -> {
                // Purple or magenta floating CGI sphere
                int cy = 58 + (int) Math.floorMod(h >> 16, 16);
                int r = 4 + (int) Math.floorMod(h >> 20, 4);
                int dx = wx - cx;
                int dy = y - cy;
                int dz = wz - cz;
                if (dx * dx + dy * dy + dz * dz <= r * r) {
                    yield ((h & 64L) == 0) ? Blocks.PURPLE_CONCRETE.defaultBlockState() : Blocks.MAGENTA_CONCRETE.defaultBlockState();
                }
                yield null;
            }
            case 1 -> {
                // Bright yellow or red geometric cube (grounded or levitating)
                int baseY = FLOOR_Y + ((h & 128L) == 0 ? 1 : 9 + (int) Math.floorMod(h >> 18, 12));
                int size = 3 + (int) Math.floorMod(h >> 22, 4);
                if (Math.abs(wx - cx) <= size && Math.abs(wz - cz) <= size && y >= baseY && y <= baseY + size * 2) {
                    yield ((h & 256L) == 0) ? Blocks.YELLOW_CONCRETE.defaultBlockState() : Blocks.RED_CONCRETE.defaultBlockState();
                }
                yield null;
            }
            case 2 -> {
                // Checkerboard floating bridge / inclined wall
                if (Math.abs(wx - cx) <= 8 && Math.abs(wz - cz) <= 2 && y == FLOOR_Y + 5 + Math.abs(wx - cx) / 2) {
                    yield ((wx + wz) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
                }
                yield null;
            }
            case 3 -> {
                // Cyan geometric arch / frame
                int hArch = 8 + (int) Math.floorMod(h >> 17, 7);
                if (Math.abs(wz - cz) <= 1 && Math.abs(wx - cx) <= 4 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + hArch) {
                    if (Math.abs(wx - cx) == 4 || y >= FLOOR_Y + hArch - 1) {
                        yield Blocks.CYAN_CONCRETE.defaultBlockState();
                    }
                }
                yield null;
            }
            case 4 -> {
                // Low-poly green pyramid hill (like the angular green terrain in 90s CGI test worlds)
                int maxH = 7 + (int) Math.floorMod(h >> 19, 8);
                int dist = Math.max(Math.abs(wx - cx), Math.abs(wz - cz));
                int hillTop = FLOOR_Y + maxH - dist;
                if (y >= FLOOR_Y + 1 && y <= hillTop) {
                    yield (y == hillTop) ? Blocks.LIME_CONCRETE.defaultBlockState() : Blocks.GREEN_CONCRETE.defaultBlockState();
                }
                yield null;
            }
            default -> {
                // Orange ring/torus floating high in the sky
                int cy = 68 + (int) Math.floorMod(h >> 21, 14);
                if (Math.abs(y - cy) <= 1) {
                    int dx = wx - cx;
                    int dz = wz - cz;
                    int d2 = dx * dx + dz * dz;
                    if (d2 >= 24 && d2 <= 56) {
                        yield Blocks.ORANGE_CONCRETE.defaultBlockState();
                    }
                }
                yield null;
            }
        };
    }

    private static BlockState blockAt(int wx, int y, int wz) {
        if (y == 0 || y == FLOOR_Y - 1) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        if (y == FLOOR_Y) {
            int sx = Math.floorDiv(wx, SECTOR_SIZE);
            int sz = Math.floorDiv(wz, SECTOR_SIZE);
            BlockState shape = getShapeBlockInSector(sx, sz, wx, y, wz);
            if (shape != null) {
                return shape;
            }
            boolean gridLine = Math.floorMod(wx, 5) == 0 || Math.floorMod(wz, 5) == 0;
            return gridLine ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
        }
        if (y > FLOOR_Y && y <= 112) {
            int sx = Math.floorDiv(wx, SECTOR_SIZE);
            int sz = Math.floorDiv(wz, SECTOR_SIZE);
            BlockState shape = getShapeBlockInSector(sx, sz, wx, y, wz);
            if (shape != null) {
                return shape;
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
                pos.set(lx, FLOOR_Y - 1, lz);
                chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                for (int y = FLOOR_Y; y <= 104; y++) {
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
        for (int y = 104; y >= FLOOR_Y; y--) {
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
        info.add("BETA_AI_TEST_01_VOID_UNDERINTERNET_404");
    }
}
