package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
 * "the void":
 * Dark starry emptiness below Minecraft's code with an infinite black-and-white
 * checkerboard floor, glossy colored floating spheres, random Minecraft blocks,
 * random geometric shapes, completely empty Minecraft structures, and an iron door
 * with a stone button leading to the Overworld exit portal.
 */
public class TheVoidChunkGenerator extends ChunkGenerator {
    public static final Codec<TheVoidChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, TheVoidChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int SECTOR_SIZE = 32;
    public static final int CHECKER_CELL = 4;

    private static final BlockState[] SPHERE_COLORS = new BlockState[]{
            Blocks.RED_CONCRETE.defaultBlockState(),
            Blocks.MAGENTA_CONCRETE.defaultBlockState(),
            Blocks.PURPLE_CONCRETE.defaultBlockState(),
            Blocks.YELLOW_CONCRETE.defaultBlockState(),
            Blocks.LIME_CONCRETE.defaultBlockState(),
            Blocks.CYAN_CONCRETE.defaultBlockState(),
            Blocks.BLUE_CONCRETE.defaultBlockState()
    };

    private static final BlockState[] RANDOM_MC_BLOCKS = new BlockState[]{
            Blocks.GRASS_BLOCK.defaultBlockState(),
            Blocks.OAK_LOG.defaultBlockState(),
            Blocks.COBBLESTONE.defaultBlockState(),
            Blocks.DIAMOND_BLOCK.defaultBlockState(),
            Blocks.GOLD_BLOCK.defaultBlockState(),
            Blocks.EMERALD_BLOCK.defaultBlockState(),
            Blocks.BOOKSHELF.defaultBlockState(),
            Blocks.OBSIDIAN.defaultBlockState(),
            Blocks.NETHERRACK.defaultBlockState(),
            Blocks.END_STONE.defaultBlockState(),
            Blocks.CARVED_PUMPKIN.defaultBlockState(),
            Blocks.CRAFTING_TABLE.defaultBlockState(),
            Blocks.FURNACE.defaultBlockState(),
            Blocks.PRISMARINE_BRICKS.defaultBlockState(),
            Blocks.LAPIS_BLOCK.defaultBlockState(),
            Blocks.QUARTZ_BLOCK.defaultBlockState(),
            Blocks.GLOWSTONE.defaultBlockState(),
            Blocks.RED_TERRACOTTA.defaultBlockState(),
            Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
            Blocks.BRICKS.defaultBlockState(),
            Blocks.MELON.defaultBlockState(),
            Blocks.HAY_BLOCK.defaultBlockState(),
            Blocks.CHISELED_SANDSTONE.defaultBlockState(),
            Blocks.AMETHYST_BLOCK.defaultBlockState()
    };

    public TheVoidChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static long mixHash(long a, long b, long c) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xBF58476D1CE4E5B9L ^ c * 0x94D049BB133111EBL;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        return h;
    }

    public static boolean isExitBoothSector(int sx, int sz) {
        if (sx == 1 && sz == 0) {
            return true;
        }
        return Math.floorMod(sx, 4) == 1 && Math.floorMod(sz, 4) == 0;
    }

    @Nullable
    private static BlockState glossySphereAt(int wx, int y, int wz, int cx, int cy, int cz, int radius, int colorIdx) {
        int dx = wx - cx;
        int dy = y - cy;
        int dz = wz - cz;
        int dist2 = dx * dx + dy * dy + dz * dz;
        int r2 = radius * radius;
        if (dist2 > r2) {
            return null;
        }
        boolean outerShell = dist2 >= (radius - 1) * (radius - 1);
        if (outerShell) {
            // Specular white highlight on top-left face (glossy CGI sphere look)
            if (dy >= radius * 0.45D && dx <= -radius * 0.12D && dz <= radius * 0.25D) {
                return Blocks.WHITE_CONCRETE.defaultBlockState();
            }
            // Subtle checkerboard floor reflection across lower hemisphere
            if (dy <= -radius * 0.20D) {
                int rx = Math.floorDiv(wx, 2);
                int rz = Math.floorDiv(wz, 2);
                if (((rx + rz) & 1) == 0 && (Math.abs(dx) + Math.abs(dz)) > 1) {
                    return ((dy & 1) == 0) ? Blocks.WHITE_STAINED_GLASS.defaultBlockState() : Blocks.BLACK_STAINED_GLASS.defaultBlockState();
                }
            }
        }
        return SPHERE_COLORS[Math.floorMod(colorIdx, SPHERE_COLORS.length)];
    }

    @Nullable
    private static BlockState getSpawnLandmark(int wx, int y, int wz) {
        // Keep immediate spawn pad at (8, 65, 8) and chest spot (11, 65, 8) clear
        if (Math.abs(wx - 9) <= 4 && Math.abs(wz - 8) <= 4 && y > FLOOR_Y) {
            return null;
        }
        // Iconic glossy colored spheres visible around spawn matching the void space render
        BlockState s;
        if ((s = glossySphereAt(wx, y, wz, 14, 71, 22, 4, 0)) != null) return s; // Red sphere
        if ((s = glossySphereAt(wx, y, wz, 24, 73, 25, 5, 1)) != null) return s; // Magenta sphere
        if ((s = glossySphereAt(wx, y, wz, 22, 70, 15, 3, 2)) != null) return s; // Purple sphere
        if ((s = glossySphereAt(wx, y, wz, -2, 72, 19, 4, 3)) != null) return s; // Yellow sphere
        if ((s = glossySphereAt(wx, y, wz, 3, 69, -4, 3, 4)) != null) return s;  // Lime sphere
        if ((s = glossySphereAt(wx, y, wz, 18, 72, -3, 4, 5)) != null) return s; // Cyan sphere
        if ((s = glossySphereAt(wx, y, wz, -5, 70, 4, 3, 6)) != null) return s;  // Blue sphere

        // Scattered random Minecraft blocks in spawn view
        if (y == FLOOR_Y + 1 && wx == 15 && wz == 11) return Blocks.DIAMOND_BLOCK.defaultBlockState();
        if (y == FLOOR_Y + 1 && wx == 17 && wz == 6) return Blocks.OAK_LOG.defaultBlockState();
        if (y == FLOOR_Y + 2 && wx == 17 && wz == 6) return Blocks.GRASS_BLOCK.defaultBlockState();
        if (y == FLOOR_Y + 1 && wx == 5 && wz == 15) return Blocks.BOOKSHELF.defaultBlockState();
        if (y == FLOOR_Y + 4 && wx == 12 && wz == 16) return Blocks.CARVED_PUMPKIN.defaultBlockState();
        if (y == FLOOR_Y + 5 && wx == 4 && wz == 14) return Blocks.GOLD_BLOCK.defaultBlockState();

        // Small geometric wireframe / arch accent at (20..22, 65..69, 2..3)
        if (wx >= 19 && wx <= 23 && wz >= 1 && wz <= 2 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 5) {
            if (wx == 19 || wx == 23 || y == FLOOR_Y + 5) {
                return Blocks.CYAN_CONCRETE.defaultBlockState();
            }
        }
        return null;
    }

    @Nullable
    private static BlockState getExitBoothBlock(int wx, int y, int wz, int bx, int bz) {
        // Exit booth centered around (bx, FLOOR_Y, bz), entrance facing WEST (-X)
        int dx = wx - bx;
        int dz = wz - bz;
        if (dx < -3 || dx > 3 || Math.abs(dz) > 2) {
            return null;
        }
        if (y < FLOOR_Y + 1 || y > FLOOR_Y + 22) {
            return null;
        }

        // Tall subtle beacon pillar on top so players can spot the exit booth across the checkerboard
        if (dx == 1 && dz == 0 && y >= FLOOR_Y + 5 && y <= FLOOR_Y + 18) {
            return (y % 4 == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.WHITE_STAINED_GLASS.defaultBlockState();
        }
        if (y > FLOOR_Y + 4) {
            return null;
        }

        // Iron doorway booth: walls at dx in [0..2], dz in [-1..1]
        if (dx == -1 && dz == -1 && y == FLOOR_Y + 2) {
            return Blocks.STONE_BUTTON.defaultBlockState()
                    .setValue(ButtonBlock.FACE, AttachFace.WALL)
                    .setValue(ButtonBlock.FACING, Direction.WEST);
        }
        if (dx == 0 && dz == 0 && (y == FLOOR_Y + 1 || y == FLOOR_Y + 2)) {
            return Blocks.IRON_DOOR.defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.EAST)
                    .setValue(DoorBlock.HALF, y == FLOOR_Y + 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
        }
        if (dx == 1 && dz == 0 && (y == FLOOR_Y + 1 || y == FLOOR_Y + 2)) {
            return ModBlocks.THE_VOID_EXIT_PORTAL.get().defaultBlockState();
        }
        if (dx >= 0 && dx <= 2 && Math.abs(dz) <= 1) {
            if (y == FLOOR_Y + 4) {
                return (dx == 1 && dz == 0) ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState();
            }
            if (dx == 0 && dz == -1 && y == FLOOR_Y + 2) {
                // Solid iron block backing for the stone button
                return Blocks.IRON_BLOCK.defaultBlockState();
            }
            boolean isShell = (dx == 0 || dx == 2 || Math.abs(dz) == 1 || y == FLOOR_Y + 3);
            if (isShell) {
                return ((dx + dz + y) & 1) == 0 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.SMOOTH_STONE.defaultBlockState();
            }
        }
        return null;
    }

    @Nullable
    private static BlockState getEmptyStructureOrFeature(int sx, int sz, int wx, int y, int wz) {
        if (sx == 0 && sz == 0) {
            return getSpawnLandmark(wx, y, wz);
        }
        if (isExitBoothSector(sx, sz)) {
            int bx = sx * SECTOR_SIZE + 12;
            int bz = sz * SECTOR_SIZE + 8;
            if (sx == 1 && sz == 0) {
                bx = 34;
                bz = 8;
            }
            return getExitBoothBlock(wx, y, wz, bx, bz);
        }

        long h = mixHash(sx, sz, 777L);
        int kind = Math.floorMod((int) h, 8);
        int cx = sx * SECTOR_SIZE + 16;
        int cz = sz * SECTOR_SIZE + 16;

        return switch (kind) {
            case 0, 1 -> {
                // Glossy colored spheres (single or duo)
                int cy = FLOOR_Y + 5 + Math.floorMod((int) (h >> 5), 11);
                int r = 3 + Math.floorMod((int) (h >> 9), 4);
                int color = Math.floorMod((int) (h >> 13), SPHERE_COLORS.length);
                BlockState s1 = glossySphereAt(wx, y, wz, cx, cy, cz, r, color);
                if (s1 != null) yield s1;
                if (kind == 1) {
                    yield glossySphereAt(wx, y, wz, cx - 7, FLOOR_Y + 4, cz + 6, 3, color + 3);
                }
                yield null;
            }
            case 2 -> {
                // Scattered random Minecraft blocks across the sector
                for (int i = 0; i < 14; i++) {
                    long bh = mixHash(sx * 31L + i, sz * 17L - i, 1234L);
                    int bx = sx * SECTOR_SIZE + 3 + Math.floorMod((int) (bh >> 2), SECTOR_SIZE - 6);
                    int bz = sz * SECTOR_SIZE + 3 + Math.floorMod((int) (bh >> 8), SECTOR_SIZE - 6);
                    int by = FLOOR_Y + 1 + ((i % 3 == 0) ? Math.floorMod((int) (bh >> 14), 7) : 0);
                    if (wx == bx && wz == bz && y == by) {
                        yield RANDOM_MC_BLOCKS[Math.floorMod((int) (bh >> 20), RANDOM_MC_BLOCKS.length)];
                    }
                }
                yield null;
            }
            case 3 -> {
                // Floating geometric shapes (hollow cubes, rings, pyramids)
                int shapeType = Math.floorMod((int) (h >> 7), 3);
                if (shapeType == 0) {
                    // Floating colored ring
                    int cy = FLOOR_Y + 11;
                    if (Math.abs(y - cy) <= 1) {
                        int dx = wx - cx;
                        int dz = wz - cz;
                        int d2 = dx * dx + dz * dz;
                        if (d2 >= 20 && d2 <= 42) {
                            yield SPHERE_COLORS[Math.floorMod((int) (h >> 15), SPHERE_COLORS.length)];
                        }
                    }
                } else if (shapeType == 1) {
                    // Hollow floating wireframe cube
                    int baseY = FLOOR_Y + 6;
                    int size = 4;
                    int dx = Math.abs(wx - cx);
                    int dz = Math.abs(wz - cz);
                    int dy = y - baseY;
                    if (dx <= size && dz <= size && dy >= 0 && dy <= size * 2) {
                        int edges = (dx == size ? 1 : 0) + (dz == size ? 1 : 0) + ((dy == 0 || dy == size * 2) ? 1 : 0);
                        if (edges >= 2) {
                            yield SPHERE_COLORS[Math.floorMod((int) (h >> 19), SPHERE_COLORS.length)];
                        }
                    }
                } else {
                    // Geometric pyramid
                    int dist = Math.max(Math.abs(wx - cx), Math.abs(wz - cz));
                    int top = FLOOR_Y + 7 - dist;
                    if (y >= FLOOR_Y + 1 && y <= top) {
                        yield SPHERE_COLORS[Math.floorMod((int) (h >> 21), SPHERE_COLORS.length)];
                    }
                }
                yield null;
            }
            case 4 -> {
                // Empty Minecraft Plains Village House shell (completely devoid of villagers/loot/furniture)
                int dx = wx - cx;
                int dz = wz - cz;
                if (Math.abs(dx) <= 3 && Math.abs(dz) <= 3 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 6) {
                    boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                    if (y == FLOOR_Y + 5) {
                        yield Blocks.OAK_PLANKS.defaultBlockState();
                    }
                    if (y == FLOOR_Y + 6 && Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
                        yield Blocks.OAK_SLAB.defaultBlockState();
                    }
                    if (wall && y <= FLOOR_Y + 4) {
                        if (dx == 0 && dz == 3 && y <= FLOOR_Y + 2) {
                            yield null; // Empty doorway
                        }
                        if (y == FLOOR_Y + 2 && ((Math.abs(dx) == 3 && dz == 0) || (Math.abs(dz) == 3 && dx == 0))) {
                            yield Blocks.GLASS_PANE.defaultBlockState();
                        }
                        if (y == FLOOR_Y + 1 || (Math.abs(dx) == 3 && Math.abs(dz) == 3)) {
                            yield y == FLOOR_Y + 1 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.OAK_LOG.defaultBlockState();
                        }
                        yield Blocks.OAK_PLANKS.defaultBlockState();
                    }
                }
                yield null;
            }
            case 5 -> {
                // Empty Ruined Portal frame (no chests, no fire, no mobs)
                int dx = wx - cx;
                int dz = wz - cz;
                if (dz == 0 && Math.abs(dx) <= 2 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 6) {
                    if (y == FLOOR_Y + 1 && Math.abs(dx) <= 2) {
                        yield Blocks.STONE_BRICKS.defaultBlockState();
                    }
                    boolean frame = Math.abs(dx) == 2 || y == FLOOR_Y + 6;
                    if (frame && !(dx == 2 && y == FLOOR_Y + 6)) {
                        yield ((wx + y) % 4 == 0) ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState();
                    }
                }
                yield null;
            }
            case 6 -> {
                // Empty End Tower / Purpur shell
                int dx = Math.abs(wx - cx);
                int dz = Math.abs(wz - cz);
                if (dx <= 2 && dz <= 2 && y >= FLOOR_Y + 1 && y <= FLOOR_Y + 10) {
                    if (dx == 2 || dz == 2) {
                        if (y == FLOOR_Y + 1 || y == FLOOR_Y + 2) {
                            if (wx == cx && wz == cz - 2) yield null;
                        }
                        yield (y % 2 == 0) ? Blocks.PURPUR_BLOCK.defaultBlockState() : Blocks.END_STONE_BRICKS.defaultBlockState();
                    }
                }
                yield null;
            }
            default -> {
                // Empty Nether Fortress bridge segment
                int dx = wx - cx;
                int dz = wz - cz;
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 6) {
                    if (y == FLOOR_Y + 5) {
                        yield Blocks.NETHER_BRICKS.defaultBlockState();
                    }
                    if (y == FLOOR_Y + 6 && Math.abs(dx) == 2 && (Math.abs(wz) % 2 == 0)) {
                        yield Blocks.NETHER_BRICK_FENCE.defaultBlockState();
                    }
                    if (y >= FLOOR_Y + 1 && y <= FLOOR_Y + 4 && Math.abs(dx) == 2 && Math.abs(dz) == 5) {
                        yield Blocks.NETHER_BRICKS.defaultBlockState();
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
        int sx = Math.floorDiv(wx, SECTOR_SIZE);
        int sz = Math.floorDiv(wz, SECTOR_SIZE);
        if (y == FLOOR_Y) {
            int cx = Math.floorDiv(wx, CHECKER_CELL);
            int cz = Math.floorDiv(wz, CHECKER_CELL);
            return ((cx + cz) & 1) == 0 ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.BLACK_CONCRETE.defaultBlockState();
        }
        if (y > FLOOR_Y && y <= FLOOR_Y + 32) {
            BlockState feat = getEmptyStructureOrFeature(sx, sz, wx, y, wz);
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
        // Completely devoid of entities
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
                for (int y = FLOOR_Y; y <= FLOOR_Y + 32; y++) {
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
        for (int y = FLOOR_Y + 32; y >= FLOOR_Y; y--) {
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
        info.add("the void // sub-code empty layer");
    }
}
