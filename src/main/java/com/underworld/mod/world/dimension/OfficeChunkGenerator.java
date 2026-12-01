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
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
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
 * The Office? — an endless 1999 glass-and-marble office block, rebuilt for v2.10.3.
 *
 * <p>Each 48x48 sector is one floor of the building: a marble lobby, a glass-walled
 * open-plan floor with identical desks and dead monitors, a boardroom with a long
 * table, a server room humming with cables, a copy room, a break room and the sealed
 * office where {@code worker} sits listening. Every sector is walled off on all four
 * sides with a 5-wide doorway in the middle and a full-height glass curtain wall
 * outside, so the building is one continuous, walkable floor plate.
 */
public class OfficeChunkGenerator extends ChunkGenerator {
    public static final Codec<OfficeChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, OfficeChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int ROOM_HEIGHT = 8;         // usable interior height
    public static final int CEILING_Y = FLOOR_Y + ROOM_HEIGHT + 1;
    public static final int SECTOR_SIZE = 48;
    public static final int WALL_MAX = SECTOR_SIZE - 1;
    public static final int DOOR_MIN = 22;
    public static final int DOOR_MAX = 26;
    public static final int DOOR_HEIGHT = 3;

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    public static final int OFFICE_SECTOR_X = 1;
    public static final int OFFICE_SECTOR_Z = 0;

    public OfficeChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    // 0 lobby, 1 worker's office, 2 open plan, 3 boardroom, 4 server room,
    // 5 break room, 6 copy room, 7 empty floor
    private static int sectorVariant(int sx, int sz) {
        if (sx == 0 && sz == 0) return 0;
        if (sx == OFFICE_SECTOR_X && sz == OFFICE_SECTOR_Z) return 1;
        long h = sx * 5171L + sz * 8117L + sx * sz * 2417L;
        return 2 + (int) Math.floorMod(h, 6);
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
        return FLOOR_Y;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();

        fillSlab(chunk, minX, minZ);

        int sx0 = Math.floorDiv(minX, SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(minX + 15, SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(minZ + 15, SECTOR_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * SECTOR_SIZE;
                int bz = sz * SECTOR_SIZE;
                int variant = sectorVariant(sx, sz);
                buildFloorPlate(chunk, minX, minZ, bx, bz, variant);
                decorate(chunk, minX, minZ, bx, bz, variant, sx, sz);
            }
        }
    }

    /** Solid structural slab so nothing can fall out of the building. */
    private void fillSlab(ChunkAccess chunk, int minX, int minZ) {
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int y = 0; y <= FLOOR_Y - 1; y++) {
                    BlockState s = (y >= FLOOR_Y - 2) ? Blocks.SMOOTH_STONE.defaultBlockState()
                            : Blocks.STONE.defaultBlockState();
                    chunk.setBlockState(new BlockPos(lx, y, lz), s, false);
                }
                for (int y = CEILING_Y + 1; y < 128; y++) {
                    chunk.setBlockState(new BlockPos(lx, y, lz), Blocks.AIR.defaultBlockState(), false);
                }
            }
        }
    }

    private static BlockState floorTile(int variant, int x, int z) {
        int segX = Math.floorDiv(x, 6);
        int segZ = Math.floorDiv(z, 6);
        return switch (variant) {
            case 0 -> (Math.floorMod(segX * 3 + segZ * 5, 3) == 0)
                    ? Blocks.POLISHED_DIORITE.defaultBlockState()
                    : ModBlocks.OFFICE_FLOOR_TILE.get().defaultBlockState();
            case 1 -> (Math.floorMod(segX + segZ, 2) == 0)
                    ? Blocks.POLISHED_BLACKSTONE.defaultBlockState()
                    : Blocks.POLISHED_ANDESITE.defaultBlockState();
            case 4 -> (Math.floorMod(segX + segZ, 2) == 0)
                    ? Blocks.POLISHED_ANDESITE.defaultBlockState()
                    : Blocks.DEEPSLATE_TILES.defaultBlockState();
            default -> (Math.floorMod(segX * 2 + segZ, 3) == 0)
                    ? Blocks.WHITE_TERRACOTTA.defaultBlockState()
                    : Blocks.SMOOTH_STONE.defaultBlockState();
        };
    }

    /** Floor, ceiling, structural grid, curtains walls and four doorways. */
    private void buildFloorPlate(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int variant) {
        BlockState ceilingTile = ModBlocks.OFFICE_CEILING_TILE.get().defaultBlockState();
        BlockState column = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState glass = ModBlocks.OFFICE_GLASS_WALL.get().defaultBlockState();
        BlockState mullion = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();

        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                int wx = bx + x;
                int wz = bz + z;
                boolean border = (x == 0 || x == WALL_MAX || z == 0 || z == WALL_MAX);
                boolean innerColumn = ((x % 16) == 8 && (z % 16) == 8);

                set(chunk, minX, minZ, wx, FLOOR_Y, wz, floorTile(variant, x, z));
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    BlockState state = Blocks.AIR.defaultBlockState();
                    if (border) {
                        boolean doorway = (dy <= DOOR_HEIGHT) && inDoorSpan(x, z);
                        boolean outerCurtain = (x == 0 || x == WALL_MAX) && (z == 0 || z == WALL_MAX);
                        boolean mull = ((x % 6) == 0 || (z % 6) == 0);
                        if (doorway) {
                            state = Blocks.AIR.defaultBlockState();
                        } else if (dy >= 3 && dy <= ROOM_HEIGHT - 1 && !outerCurtain) {
                            // full-height glazing with concrete mullions
                            state = mull ? mullion : glass;
                        } else {
                            state = (dy == ROOM_HEIGHT) ? Blocks.QUARTZ_SLAB.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState();
                        }
                    } else if (innerColumn && dy <= ROOM_HEIGHT) {
                        state = column;
                    }
                    set(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, state);
                }
                set(chunk, minX, minZ, wx, CEILING_Y, wz, ceilingTile);
            }
        }

        // door trim + ceiling lights on a grid
        for (Direction side : new Direction[]{Direction.NORTH, Direction.SOUTH,
                                              Direction.WEST, Direction.EAST}) {
            frameDoorway(chunk, minX, minZ, bx, bz, side);
        }
        for (int x = 12; x < SECTOR_SIZE - 8; x += 12) {
            for (int z = 12; z < SECTOR_SIZE - 8; z += 12) {
                set(chunk, minX, minZ, bx + x, CEILING_Y - 1, bz + z, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
                set(chunk, minX, minZ, bx + x, CEILING_Y - 1, bz + z - 1, Blocks.SEA_LANTERN.defaultBlockState());
            }
        }
    }

    private static boolean inDoorSpan(int x, int z) {
        if (z == 0 || z == WALL_MAX) {
            return x >= DOOR_MIN && x <= DOOR_MAX;
        }
        return z >= DOOR_MIN && z <= DOOR_MAX;
    }

    private void frameDoorway(ChunkAccess chunk, int minX, int minZ, int bx, int bz, Direction side) {
        BlockState trim = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
        boolean alongX = (side.getAxis() == Direction.Axis.X);
        int inwardX = -side.getStepX();
        int inwardZ = -side.getStepZ();
        int wallX = switch (side) {
            case WEST -> 0;
            case EAST -> WALL_MAX;
            default -> -1;
        };
        int wallZ = switch (side) {
            case NORTH -> 0;
            case SOUTH -> WALL_MAX;
            default -> -1;
        };
        for (int k = DOOR_MIN - 1; k <= DOOR_MAX + 1; k++) {
            for (int dy = 1; dy <= DOOR_HEIGHT + 1; dy++) {
                boolean opening = (k >= DOOR_MIN && k <= DOOR_MAX && dy <= DOOR_HEIGHT);
                boolean jamb = (k == DOOR_MIN - 1 || k == DOOR_MAX + 1) && dy <= DOOR_HEIGHT + 1;
                boolean lintel = (dy == DOOR_HEIGHT + 1);
                if (opening || (!jamb && !lintel)) {
                    continue;
                }
                for (int d = 0; d <= 1; d++) {
                    int wx = alongX ? bx + k : bx + wallX + inwardX * d;
                    int wz = alongX ? bz + wallZ + inwardZ * d : bz + k;
                    set(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, trim);
                }
            }
        }
    }

    // ------------------------------------------------------------------ rooms

    private void decorate(ChunkAccess chunk, int minX, int minZ, int bx, int bz,
                          int variant, int sx, int sz) {
        switch (variant) {
            case 0 -> lobby(chunk, minX, minZ, bx, bz);
            case 1 -> workerOffice(chunk, minX, minZ, bx, bz);
            case 3 -> boardroom(chunk, minX, minZ, bx, bz);
            case 4 -> serverRoom(chunk, minX, minZ, bx, bz);
            case 5 -> breakRoom(chunk, minX, minZ, bx, bz);
            case 6 -> copyRoom(chunk, minX, minZ, bx, bz);
            case 7 -> emptyFloor(chunk, minX, minZ, bx, bz);
            default -> openPlan(chunk, minX, minZ, bx, bz, sx, sz);
        }
    }

    /** Blue marble lobby: reception desk, seating cubes, the exit screen. */
    private void lobby(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
        // four giant columns
        for (int cx : new int[]{8, 36}) {
            for (int cz : new int[]{8, 36}) {
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                            set(chunk, minX, minZ, bx + cx + dx, FLOOR_Y + dy, bz + cz + dz,
                                    (dy % 5 == 0) ? white : quartz);
                        }
                    }
                }
            }
        }
        // reception desk facing the entrance door
        for (int x = 18; x <= 30; x++) {
            for (int z = 14; z <= 16; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.POLISHED_DIORITE.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 3, bz + 15, ModBlocks.OFFICE_MONITOR.get().defaultBlockState());
        set(chunk, minX, minZ, bx + 21, FLOOR_Y + 3, bz + 15, Blocks.FLOWER_POT.defaultBlockState());
        // seating cubes around a glass table
        for (int x = 20; x <= 28; x++) {
            for (int z = 26; z <= 32; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.BLACK_CONCRETE.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 23, FLOOR_Y + 2, bz + 28, Blocks.GLASS.defaultBlockState());
        set(chunk, minX, minZ, bx + 25, FLOOR_Y + 2, bz + 28, Blocks.GLASS.defaultBlockState());
        for (int x : new int[]{17, 31}) {
            for (int z : new int[]{24, 34}) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.BLACK_CONCRETE.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.BLACK_CONCRETE.defaultBlockState());
            }
        }
        // potted palms
        for (int[] p : new int[][]{{6, 40}, {40, 6}, {40, 40}}) {
            set(chunk, minX, minZ, bx + p[0], FLOOR_Y + 1, bz + p[1], Blocks.FLOWER_POT.defaultBlockState());
            for (int dy = 2; dy <= 4; dy++) {
                set(chunk, minX, minZ, bx + p[0], FLOOR_Y + dy, bz + p[1], Blocks.OAK_LEAVES.defaultBlockState());
            }
        }
        // the blue screen you came in through, mounted on the north wall
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                set(chunk, minX, minZ, bx + 24 + dx, FLOOR_Y + dy, bz + 1,
                        ModBlocks.OFFICE_PORTAL.get().defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 4; dy++) {
                if (Math.abs(dx) <= 1 && dy >= 1 && dy <= 3) {
                    continue;
                }
                set(chunk, minX, minZ, bx + 24 + dx, FLOOR_Y + dy, bz,
                        Blocks.BLACK_CONCRETE.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 4, bz + 1, Blocks.REDSTONE_LAMP.defaultBlockState());
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 1, bz + 40, Blocks.LECTERN.defaultBlockState());
    }

    /** worker's office: desk, wall of dead monitors, cable tangle, and a working way out. */
    private void workerOffice(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState desk = ModBlocks.OFFICE_DESK.get().defaultBlockState();
        BlockState monitor = ModBlocks.OFFICE_MONITOR.get().defaultBlockState();
        BlockState partition = ModBlocks.OFFICE_PARTITION.get().defaultBlockState();
        // inner glass-walled cubicle inset by 6 blocks on every side
        for (int x = 6; x <= 41; x++) {
            for (int z = 6; z <= 41; z++) {
                boolean border = (x == 6 || x == 41 || z == 6 || z == 41);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean doorway = (dy <= 3) && (x == 6 && z >= 20 && z <= 26);
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z,
                            doorway ? Blocks.AIR.defaultBlockState()
                                    : (border ? ((dy <= 2) ? partition
                                                : ModBlocks.OFFICE_GLASS_WALL.get().defaultBlockState())
                                              : Blocks.AIR.defaultBlockState()));
                }
                if (border) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 5, bz + z, Blocks.WHITE_CONCRETE.defaultBlockState());
                }
            }
        }
        // desk
        for (int x = 20; x <= 30; x++) {
            for (int z = 18; z <= 22; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, desk);
            }
        }
        set(chunk, minX, minZ, bx + 25, FLOOR_Y + 2, bz + 20, monitor);
        set(chunk, minX, minZ, bx + 22, FLOOR_Y + 2, bz + 20, Blocks.LECTERN.defaultBlockState());
        // wall of dead monitors on the far side
        for (int x = 18; x <= 30; x++) {
            for (int dy = 2; dy <= 4; dy++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 38, monitor);
            }
        }
        // cable tangle
        for (int i = 0; i < 30; i++) {
            int cx = 8 + Math.floorMod(i * 7, 32);
            int cz = 8 + Math.floorMod(i * 11, 32);
            set(chunk, minX, minZ, bx + cx, FLOOR_Y, bz + cz, Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 25, CEILING_Y - 1, bz + 20, Blocks.SEA_LANTERN.defaultBlockState());
        set(chunk, minX, minZ, bx + 33, FLOOR_Y + 1, bz + 6, Blocks.BARREL.defaultBlockState());
    }

    private void openPlan(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState desk = ModBlocks.OFFICE_DESK.get().defaultBlockState();
        BlockState monitor = ModBlocks.OFFICE_MONITOR.get().defaultBlockState();
        BlockState chair = Blocks.GRAY_CONCRETE.defaultBlockState();
        BlockState partition = ModBlocks.OFFICE_PARTITION.get().defaultBlockState();
        int v = Math.floorMod(sx * 3 + sz * 7, 3);
        for (int x = 6; x < SECTOR_SIZE - 8; x += 12) {
            for (int z = 6; z < SECTOR_SIZE - 8; z += 12) {
                for (int dx = 0; dx <= 3; dx++) {
                    for (int dz = 0; dz <= 2; dz++) {
                        set(chunk, minX, minZ, bx + x + dx, FLOOR_Y + 1, bz + z + dz, desk);
                    }
                }
                set(chunk, minX, minZ, bx + x + 1, FLOOR_Y + 2, bz + z + 1, monitor);
                set(chunk, minX, minZ, bx + x + 2, FLOOR_Y + 1, bz + z + 4, chair);
                set(chunk, minX, minZ, bx + x + 3, FLOOR_Y + 1, bz + z + 4, chair);
                set(chunk, minX, minZ, bx + x + 3, FLOOR_Y + 2, bz + z, Blocks.FLOWER_POT.defaultBlockState());
            }
        }
        for (int i = 6; i < SECTOR_SIZE - 6; i++) {
            for (int dy = 1; dy <= 4; dy++) {
                if (v == 0 && i >= 12 && i <= 30) {
                    set(chunk, minX, minZ, bx + i, FLOOR_Y + dy, bz + 18, partition);
                } else if (v == 1 && i >= 14 && i <= 34) {
                    set(chunk, minX, minZ, bx + 26, FLOOR_Y + dy, bz + i, partition);
                } else if (v == 2 && i >= 18 && i <= 32) {
                    set(chunk, minX, minZ, bx + i, FLOOR_Y + dy, bz + 32,
                            ModBlocks.OFFICE_GLASS_WALL.get().defaultBlockState());
                }
            }
        }
    }

    private void boardroom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 10; x <= 38; x++) {
            for (int z = 18; z <= 30; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
        for (int x = 12; x <= 36; x += 4) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 16, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH));
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 32, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH));
        }
        for (int x = 10; x <= 38; x++) {
            for (int z = 18; z <= 30; z++) {
                if ((x + z) % 5 == 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.LECTERN.defaultBlockState());
                }
            }
        }
        // whiteboard wall + projector screen
        for (int x = 14; x <= 34; x++) {
            for (int dy = 4; dy <= 6; dy++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 4, Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 7, bz + 8, Blocks.SEA_LANTERN.defaultBlockState());
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 1, bz + 4, Blocks.LECTERN.defaultBlockState());
    }

    private void serverRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 8; x <= 40; x += 4) {
            for (int z = 8; z <= 40; z += 4) {
                if ((x + z) % 8 == 0) {
                    for (int dy = 1; dy <= 5; dy++) {
                        set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z,
                                (dy % 2 == 0) ? Blocks.BLACK_CONCRETE.defaultBlockState()
                                              : Blocks.GRAY_CONCRETE.defaultBlockState());
                    }
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z + 1,
                            Blocks.REDSTONE_LAMP.defaultBlockState());
                }
            }
        }
        // overhead cable trays
        for (int x = 8; x <= 40; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + ROOM_HEIGHT - 1, bz + 24,
                    Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
        }
        for (int i = 0; i < 26; i++) {
            int cx = 4 + Math.floorMod(i * 13, 40);
            int cz = 4 + Math.floorMod(i * 17, 40);
            set(chunk, minX, minZ, bx + cx, FLOOR_Y, bz + cz, Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 1, bz + 4, ModBlocks.OFFICE_DESK.get().defaultBlockState());
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 2, bz + 4, ModBlocks.OFFICE_MONITOR.get().defaultBlockState());
    }

    private void breakRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        // kitchenette along the south wall
        for (int x = 8; x <= 40; x++) {
            for (int z = 38; z <= 41; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.WHITE_CONCRETE.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 14, FLOOR_Y + 1, bz + 39, Blocks.CAULDRON.defaultBlockState());
        set(chunk, minX, minZ, bx + 20, FLOOR_Y + 1, bz + 39, Blocks.WATER.defaultBlockState());
        set(chunk, minX, minZ, bx + 26, FLOOR_Y + 1, bz + 39, Blocks.FURNACE.defaultBlockState());
        set(chunk, minX, minZ, bx + 34, FLOOR_Y + 3, bz + 35, Blocks.LANTERN.defaultBlockState()
                .setValue(LanternBlock.HANGING, true));
        // two vending machines
        for (int dz = 0; dz <= 1; dz++) {
            for (int dy = 1; dy <= 2; dy++) {
                set(chunk, minX, minZ, bx + 8, FLOOR_Y + dy, bz + 30 + dz, Blocks.RED_CONCRETE.defaultBlockState());
                set(chunk, minX, minZ, bx + 9, FLOOR_Y + dy, bz + 30 + dz, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
            }
        }
        // tables and chairs
        for (int[] t : new int[][]{{16, 16}, {32, 16}, {16, 28}, {32, 28}}) {
            for (int dx = 0; dx <= 2; dx++) {
                for (int dz = 0; dz <= 2; dz++) {
                    set(chunk, minX, minZ, bx + t[0] + dx, FLOOR_Y + 2, bz + t[1] + dz,
                            Blocks.SMOOTH_STONE.defaultBlockState());
                }
            }
            for (int dx = -1; dx <= 3; dx += 4) {
                set(chunk, minX, minZ, bx + t[0] + dx, FLOOR_Y + 1, bz + t[1] + 1,
                        Blocks.GRAY_CONCRETE.defaultBlockState());
            }
        }
    }

    private void copyRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 10; x <= 38; x += 6) {
            for (int z = 12; z <= 36; z += 8) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.IRON_BLOCK.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.IRON_BLOCK.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + z, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
                set(chunk, minX, minZ, bx + x + 1, FLOOR_Y + 3, bz + z, Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        // stacks of paper
        for (int i = 0; i < 18; i++) {
            int cx = 6 + Math.floorMod(i * 9, 36);
            int cz = 6 + Math.floorMod(i * 15, 36);
            set(chunk, minX, minZ, bx + cx, FLOOR_Y + 1, bz + cz, Blocks.WHITE_WOOL.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 24, CEILING_Y - 1, bz + 24, Blocks.SEA_LANTERN.defaultBlockState());
    }

    private void emptyFloor(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        // nothing but the grid of columns and one abandoned crate
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 1, bz + 24, Blocks.BARREL.defaultBlockState());
        for (int x = 4; x < SECTOR_SIZE - 4; x += 8) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 4, Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState());
        }
    }

    private static void set(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
        int lx = wx - minX;
        int lz = wz - minZ;
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16 && wy >= 0 && wy < 128) {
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
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            states[i] = (y <= FLOOR_Y) ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: The Office?");
    }
}
