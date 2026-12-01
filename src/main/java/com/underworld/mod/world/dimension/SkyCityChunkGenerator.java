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

/**
 * Sky City: Alpha-era floating islands in open sky void featuring stone/stone-brick
 * and glass skyscrapers and wandering Humans. Falling below Y=24 sends players to Old City.
 */
public class SkyCityChunkGenerator extends ChunkGenerator {
    public static final Codec<SkyCityChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, SkyCityChunkGenerator::new)
    );

    public static final int SECTOR_SIZE = 48;
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    /** The cobblestone office sits on the spawn island, a short walk from the spawn pad. */
    public static final int OFFICE_OFFSET_X = 10;
    public static final int OFFICE_OFFSET_Z = -9;

    public SkyCityChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public record IslandSpec(boolean present, int centerX, int centerZ, int topY, int radius, int bottomDepth, boolean hasSkyscraper, long seed) {
        static final IslandSpec NONE = new IslandSpec(false, 0, 0, -1, 0, 0, false, 0L);
    }

    public static IslandSpec getIslandInSector(int sx, int sz) {
        if (sx == 0 && sz == 0) {
            return new IslandSpec(true, SPAWN_X, SPAWN_Z, 64, 23, 14, true, 90125L);
        }
        long h = mixHash(sx, sz);
        if (Math.floorMod(h, 10) >= 7) {
            return IslandSpec.NONE;
        }
        int cx = sx * SECTOR_SIZE + 24 + (int) (Math.floorMod(h >> 4, 15) - 7);
        int cz = sz * SECTOR_SIZE + 24 + (int) (Math.floorMod(h >> 9, 15) - 7);
        int topY = 54 + (int) Math.floorMod(h >> 14, 34);
        int radius = 9 + (int) Math.floorMod(h >> 20, 14);
        int bottomDepth = 6 + (int) Math.floorMod(h >> 25, 10);
        boolean skyscraper = radius >= 12 && Math.floorMod(h >> 30, 5) < 4;
        return new IslandSpec(true, cx, cz, topY, radius, bottomDepth, skyscraper, h);
    }

    public static int getIslandTopY(int wx, int wz) {
        int sx = Math.floorDiv(wx, SECTOR_SIZE);
        int sz = Math.floorDiv(wz, SECTOR_SIZE);
        int bestY = -1;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                IslandSpec spec = getIslandInSector(sx + dx, sz + dz);
                if (!spec.present()) continue;
                double dist = Math.hypot(wx - spec.centerX(), wz - spec.centerZ());
                double wobble = Math.sin(wx * 0.22D + spec.seed()) * 1.1D + Math.cos(wz * 0.22D - spec.seed()) * 1.1D;
                if (dist <= spec.radius() + wobble) {
                    if (spec.topY() > bestY) {
                        bestY = spec.topY();
                    }
                }
            }
        }
        return bestY;
    }

    private static int[] getColumnRange(int wx, int wz) {
        int sx = Math.floorDiv(wx, SECTOR_SIZE);
        int sz = Math.floorDiv(wz, SECTOR_SIZE);
        int bestTop = -1;
        int bestBot = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                IslandSpec spec = getIslandInSector(sx + dx, sz + dz);
                if (!spec.present()) continue;
                double dist = Math.hypot(wx - spec.centerX(), wz - spec.centerZ());
                double wobble = Math.sin(wx * 0.22D + spec.seed()) * 1.1D + Math.cos(wz * 0.22D - spec.seed()) * 1.1D;
                double effRadius = spec.radius() + wobble;
                if (dist <= effRadius) {
                    double t = Mth.clamp(1.0D - (dist / Math.max(1.0D, effRadius)), 0.0D, 1.0D);
                    int thickness = Math.max(2, (int) Math.round(2.0D + Math.pow(t, 0.72D) * spec.bottomDepth()));
                    if (spec.topY() > bestTop) {
                        bestTop = spec.topY();
                        bestBot = spec.topY() - thickness;
                    }
                }
            }
        }
        return new int[]{bestBot, bestTop};
    }

    private static long mixHash(int x, int z) {
        long h = x * 341873128712L + z * 132897987541L + 0x51A7F9L;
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
        return 32;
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

        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int[] range = getColumnRange(wx, wz);
                int bot = range[0];
                int top = range[1];
                if (top < 0) continue;

                for (int y = bot; y <= top; y++) {
                    pos.set(lx, y, lz);
                    if (y == top) {
                        chunk.setBlockState(pos, grass, false);
                    } else if (y >= top - 2) {
                        chunk.setBlockState(pos, dirt, false);
                    } else {
                        chunk.setBlockState(pos, stone, false);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        int sx0 = Math.floorDiv(minX, SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(maxX, SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(maxZ, SECTOR_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                IslandSpec spec = getIslandInSector(sx, sz);
                if (!spec.present()) continue;

                if (sx == 0 && sz == 0) {
                    // Central island skyscrapers + alpha tree away from spawn pad (8, 65, 8)
                    placeSkyscraper(chunk, minX, minZ, spec.centerX() - 12, spec.topY(), spec.centerZ() - 10, 9, 9, 32, 0, true);
                    placeSkyscraper(chunk, minX, minZ, spec.centerX() + 11, spec.topY(), spec.centerZ() + 7, 10, 10, 42, 1, false);
                    placeSkyscraper(chunk, minX, minZ, spec.centerX() - 11, spec.topY(), spec.centerZ() + 10, 8, 8, 22, 2, false);
                    placeAlphaTree(chunk, minX, minZ, spec.centerX() - 3, spec.topY() + 1, spec.centerZ() + 12);
                    // v2.10.0: the cobblestone office hiding the blue screen of death
                    placeCobblestoneOffice(chunk, minX, minZ,
                            spec.centerX() + OFFICE_OFFSET_X, spec.topY(), spec.centerZ() + OFFICE_OFFSET_Z);
                } else if (spec.hasSkyscraper()) {
                    long s = spec.seed();
                    int w = 7 + (int) Math.floorMod(s, 6);
                    int d = 7 + (int) Math.floorMod(s >> 3, 6);
                    int h = 16 + (int) Math.floorMod(s >> 7, 28);
                    int style = (int) Math.floorMod(s >> 11, 3);
                    placeSkyscraper(chunk, minX, minZ, spec.centerX(), spec.topY(), spec.centerZ(), w, d, h, style, false);
                    if (spec.radius() >= 17) {
                        int ox = spec.centerX() + ((s & 1) == 0 ? 9 : -9);
                        int oz = spec.centerZ() + ((s & 2) == 0 ? -8 : 8);
                        placeSkyscraper(chunk, minX, minZ, ox, spec.topY(), oz, 6, 6, 14 + (int) Math.floorMod(s >> 15, 16), (style + 1) % 3, false);
                    }
                } else {
                    placeAlphaTree(chunk, minX, minZ, spec.centerX(), spec.topY() + 1, spec.centerZ());
                }
            }
        }
    }

    private static void placeSkyscraper(ChunkAccess chunk, int minX, int minZ, int cx, int groundY, int cz,
                                        int width, int depth, int height, int style, boolean guaranteeFloorClear) {
        int halfX = width / 2;
        int halfZ = depth / 2;
        // Quick chunk bounds check
        if (cx + halfX < minX || cx - halfX >= minX + 16 || cz + halfZ < minZ || cz - halfZ >= minZ + 16) {
            return;
        }

        BlockState primary = switch (style) {
            case 0 -> Blocks.STONE_BRICKS.defaultBlockState();
            case 1 -> Blocks.STONE.defaultBlockState();
            default -> Blocks.SMOOTH_STONE.defaultBlockState();
        };
        BlockState trim = (style == 1) ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();

        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                // Ensure foundation beneath skyscraper on island edges
                for (int fy = groundY - 3; fy <= groundY; fy++) {
                    setInChunk(chunk, minX, minZ, wx, fy, wz, trim);
                }

                boolean isEdgeX = (dx == -halfX || dx == halfX);
                boolean isEdgeZ = (dz == -halfZ || dz == halfZ);
                boolean isCorner = isEdgeX && isEdgeZ;
                boolean isWall = isEdgeX || isEdgeZ;

                for (int dy = 1; dy <= height; dy++) {
                    int wy = groundY + dy;
                    boolean isFloorSlab = (dy % 4 == 0) || (dy == height);
                    boolean isDoorway = (dy <= 2) && ((dz == -halfZ || dz == halfZ) && Math.abs(dx) <= 1);
                    if (guaranteeFloorClear && dy <= 2 && Math.abs(wx - SPAWN_X) <= 2 && Math.abs(wz - SPAWN_Z) <= 2) {
                        continue;
                    }

                    if (dy == height) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, trim);
                        if (isWall) {
                            setInChunk(chunk, minX, minZ, wx, wy + 1, wz, primary);
                        }
                    } else if (isWall) {
                        if (isDoorway) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                        } else if (isCorner || dy % 4 == 0) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, trim);
                        } else if ((dy % 4 == 2 || dy % 4 == 3) && (Math.abs(dx) % 2 == 1 || Math.abs(dz) % 2 == 1)) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, glass);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, primary);
                        }
                    } else if (isFloorSlab) {
                        // Interior floor slab with 2x2 stairwell cutout
                        if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, trim);
                        }
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    /**
     * A squat cobblestone office hut with a glass door and the blue-screen-of-death
     * monitor that pulls players into The Office?. Also exposes the exact world
     * coordinates of the screen so the runtime ticker can guarantee it exists.
     */
    public static BlockPos officeScreenPos() {
        int cx = 8 + OFFICE_OFFSET_X;
        int cz = 8 + OFFICE_OFFSET_Z;
        return new BlockPos(cx, officeGroundY() + 2, cz - 5);
    }

    /** Ground level of the cobblestone office on the spawn island. */
    public static int officeGroundY() {
        int top = getIslandTopY(8 + OFFICE_OFFSET_X, 8 + OFFICE_OFFSET_Z);
        return top >= 0 ? top : 64;
    }

    private static void placeCobblestoneOffice(ChunkAccess chunk, int minX, int minZ, int cx, int groundY, int cz) {
        if (cx + 7 < minX || cx - 7 >= minX + 16 || cz + 7 < minZ || cz - 7 >= minZ + 16) {
            return;
        }
        final int half = 5;
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState slab = Blocks.STONE_SLAB.defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();

        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                setInChunk(chunk, minX, minZ, cx + dx, groundY, cz + dz, planks);
                for (int dy = 1; dy <= 5; dy++) {
                    boolean edge = (Math.abs(dx) == half || Math.abs(dz) == half);
                    boolean doorway = (dz == half && Math.abs(dx) <= 1 && dy <= 2);
                    boolean window = (Math.abs(dx) == half && Math.abs(dz) <= 2 && dy == 3);
                    BlockState state = Blocks.AIR.defaultBlockState();
                    if (edge && !doorway) {
                        state = window ? glass : cobble;
                    }
                    setInChunk(chunk, minX, minZ, cx + dx, groundY + dy, cz + dz, state);
                }
                setInChunk(chunk, minX, minZ, cx + dx, groundY + 6, cz + dz, slab);
            }
        }
        // Interior: desk row, chairs and the CRTs. The north wall carries the blue screen.
        for (int dx = -3; dx <= 3; dx++) {
            setInChunk(chunk, minX, minZ, cx + dx, groundY + 1, cz - 2, Blocks.OAK_SLAB.defaultBlockState());
        }
        for (int dx = -3; dx <= 3; dx += 3) {
            setInChunk(chunk, minX, minZ, cx + dx, groundY + 2, cz - 2, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
            setInChunk(chunk, minX, minZ, cx + dx, groundY + 1, cz, Blocks.GRAY_CONCRETE.defaultBlockState());
        }
        // Blue-screen-of-death monitor centered on the north wall: 3x3 portal screen
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                setInChunk(chunk, minX, minZ, cx + dx, groundY + 1 + dy, cz - 5,
                        ModBlocks.OFFICE_PORTAL.get().defaultBlockState());
            }
        }
        // Monitor casing and status lights
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -1; dy <= 3; dy++) {
                if (Math.abs(dx) <= 1 && dy >= 0 && dy <= 2) {
                    continue;
                }
                setInChunk(chunk, minX, minZ, cx + dx, groundY + 1 + dy, cz - 5,
                        Blocks.BLACK_CONCRETE.defaultBlockState());
            }
        }
        setInChunk(chunk, minX, minZ, cx + 2, groundY + 1, cz - 5, Blocks.REDSTONE_BLOCK.defaultBlockState());
        setInChunk(chunk, minX, minZ, cx + 2, groundY + 1, cz - 4, Blocks.EMERALD_BLOCK.defaultBlockState());
        setInChunk(chunk, minX, minZ, cx, groundY + 5, cz, Blocks.REDSTONE_LAMP.defaultBlockState());
    }

    private static void placeAlphaTree(ChunkAccess chunk, int minX, int minZ, int cx, int baseY, int cz) {
        if (cx + 2 < minX || cx - 2 >= minX + 16 || cz + 2 < minZ || cz - 2 >= minZ + 16) {
            return;
        }
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();
        for (int dy = 0; dy < 5; dy++) {
            setInChunk(chunk, minX, minZ, cx, baseY + dy, cz, log);
        }
        for (int dy = 3; dy <= 5; dy++) {
            int r = (dy == 5) ? 1 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx == 0 && dz == 0 && dy < 5) continue;
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2 && dy == 4) continue;
                    setInChunk(chunk, minX, minZ, cx + dx, baseY + dy, cz + dz, leaves);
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
        int top = getIslandTopY(x, z);
        return top >= 0 ? top + 1 : 0;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int[] range = getColumnRange(x, z);
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (range[1] >= 0 && y >= range[0] && y <= range[1]) {
                if (y == range[1]) states[i] = Blocks.GRASS_BLOCK.defaultBlockState();
                else if (y >= range[1] - 2) states[i] = Blocks.DIRT.defaultBlockState();
                else states[i] = Blocks.STONE.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Sky City");
    }
}
