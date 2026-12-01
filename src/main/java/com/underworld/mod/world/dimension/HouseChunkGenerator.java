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
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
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
 * The House — an endless liminal home rebuilt for v2.10.3.
 *
 * <p>Every 64x64 sector is one room of a normal suburban house that has forgotten how
 * to be a house: a grass meadow growing indoors, a living room with a fireplace that
 * is always warm, a staircase hall with red carpet, a kitchen, a study, a bedroom
 * corridor, a tiled bathroom, a jungle-temple puzzle chamber and finally the sealed
 * exit room with the iron gate. The floor is solid all the way down, the walls are
 * point-blank one sector thick and every wall carries a 5-block doorway, so the
 * house is one single connected labyrinth — walk in any direction and you will keep
 * finding rooms.
 */
public class HouseChunkGenerator extends ChunkGenerator {
    public static final Codec<HouseChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HouseChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int ROOM_HEIGHT = 10;
    public static final int CEIL_Y = FLOOR_Y + ROOM_HEIGHT;
    public static final int SECTOR_SIZE = 64;
    public static final int WALL_MAX = SECTOR_SIZE - 1;
    public static final int DOOR_MIN = 30;
    public static final int DOOR_MAX = 34;
    public static final int DOOR_HEIGHT = 3;

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    /** Entrance tunnel coming down from Voidcraft (sector -2, 0). */
    public static final int SHAFT_SECTOR_X = -2;
    public static final int SHAFT_SECTOR_Z = 0;
    public static final int SHAFT_TOP_Y = FLOOR_Y + 1;
    public static final int SHAFT_X = SHAFT_SECTOR_X * SECTOR_SIZE + 28;
    public static final int SHAFT_Z = SHAFT_SECTOR_Z * SECTOR_SIZE + 52;
    public static final int SHAFT_BOTTOM_Y = FLOOR_Y - 26;

    /** Lever puzzle room sector. */
    public static final int PUZZLE_SECTOR_X = 4;
    public static final int PUZZLE_SECTOR_Z = 0;
    /** Exit (iron gate) room sector. */
    public static final int EXIT_SECTOR_X = 5;
    public static final int EXIT_SECTOR_Z = 0;
    public static final int GATE_X = EXIT_SECTOR_X * SECTOR_SIZE + 52;
    public static final int GATE_Z = EXIT_SECTOR_Z * SECTOR_SIZE + 32;

    public HouseChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    // ------------------------------------------------------------------ layout

    /** 0 meadow, 1 living room, 2 staircase hall, 3 bedroom corridor, 4 puzzle,
     *  5 exit, 6 entrance shaft, 7 kitchen, 8 study, 9 bathroom, 10 nursery. */
    private static int roomVariant(int sx, int sz) {
        if (sx == 0 && sz == 0) return 0;
        if (sx == 1 && sz == 0) return 1;
        if (sx == 2 && sz == 0) return 2;
        if (sx == 3 && sz == 0) return 3;
        if (sx == PUZZLE_SECTOR_X && sz == PUZZLE_SECTOR_Z) return 4;
        if (sx == EXIT_SECTOR_X && sz == EXIT_SECTOR_Z) return 5;
        if (sx == SHAFT_SECTOR_X && sz == SHAFT_SECTOR_Z) return 6;
        long h = sx * 7349L + sz * 9127L + (sx * sz) * 3571L;
        return 7 + (int) Math.floorMod(h, 3) + ((sz == 0 || sx == 0) ? 0 : 0);
    }

    // ------------------------------------------------------------------ worldgen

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

        // 1. solid ground all the way down — falling out of the house is impossible now
        fillGround(chunk, minX, minZ);

        int sx0 = Math.floorDiv(minX, SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(minX + 15, SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(minZ + 15, SECTOR_SIZE) + 1;

        // 2. rooms
        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * SECTOR_SIZE;
                int bz = sz * SECTOR_SIZE;
                int variant = roomVariant(sx, sz);
                buildShell(chunk, minX, minZ, bx, bz, variant);
                if (variant != 6) {
                    decorate(chunk, minX, minZ, bx, bz, variant, sx, sz);
                }
            }
        }

        // 3. entrance tunnel from Voidcraft
        placeEntranceShaft(chunk, minX, minZ,
                SHAFT_SECTOR_X * SECTOR_SIZE, SHAFT_SECTOR_Z * SECTOR_SIZE);

        // 4. little signs of life on top of the build
        decorateThresholds(chunk, minX, minZ, sx0, sx1, sz0, sz1);
    }

    private void fillGround(ChunkAccess chunk, int minX, int minZ) {
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState deep = Blocks.DEEPSLATE.defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int y = 0; y < FLOOR_Y - 1; y++) {
                    BlockState s = (y < FLOOR_Y - 6) ? ((y < 20) ? deep : stone) : dirt;
                    chunk.setBlockState(new BlockPos(lx, y, lz), s, false);
                }
            }
        }
    }

    // ------------------------------------------------------------------ shell

    private static BlockState wallpaper() {
        return ModBlocks.HOUSE_WALLPAPER.get().defaultBlockState();
    }

    private static BlockState planks() {
        return Blocks.OAK_PLANKS.defaultBlockState();
    }

    private static BlockState lamp(boolean lit) {
        return ModBlocks.HOUSE_LAMP.get().defaultBlockState()
                .setValue(com.underworld.mod.block.HouseLampBlock.LIT, lit);
    }

    /** Floor, four walls with doorways, a ceiling with lamps, and a wainscot. */
    private void buildShell(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int variant) {
        boolean stoneRoom = (variant == 4 || variant == 5);
        BlockState floor = switch (variant) {
            case 0 -> Blocks.GRASS_BLOCK.defaultBlockState();
            case 4 -> ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState();
            case 5 -> Blocks.POLISHED_ANDESITE.defaultBlockState();
            case 9 -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
            case 7 -> Blocks.SMOOTH_STONE.defaultBlockState();
            case 2 -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
            default -> planks();
        };
        boolean lampsLit = (variant != 4 && variant != 5);

        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                int wx = bx + x;
                int wz = bz + z;
                boolean border = (x == 0 || x == WALL_MAX || z == 0 || z == WALL_MAX);

                set(chunk, minX, minZ, wx, FLOOR_Y, wz, floor);
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (border) {
                        boolean doorway = (dy <= DOOR_HEIGHT) && inDoorSpan(x, z);
                        if (doorway) {
                            set(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                        } else {
                            set(chunk, minX, minZ, wx, wy, wz, wallState(dy, stoneRoom));
                        }
                    } else {
                        set(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
                // ceiling
                set(chunk, minX, minZ, wx, CEIL_Y, wz,
                        stoneRoom ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }

        frameAllDoors(chunk, minX, minZ, bx, bz, stoneRoom);
        placeDoorLamps(chunk, minX, minZ, bx, bz, lampsLit, stoneRoom);

        // ceiling lamps in a grid so every room is readable
        int step = (variant == 4) ? 12 : 16;
        for (int x = 10; x < SECTOR_SIZE - 8; x += step) {
            for (int z = 10; z < SECTOR_SIZE - 8; z += step) {
                set(chunk, minX, minZ, bx + x, CEIL_Y - 1, bz + z, lamp(lampsLit && variant != 5));
                if (!stoneRoom) {
                    set(chunk, minX, minZ, bx + x, CEIL_Y - 1, bz + z, lamp(lampsLit));
                }
            }
        }
    }

    private static boolean inDoorSpan(int x, int z) {
        // horizontal walls span z == 0 / WALL_MAX, vertical ones x == 0 / WALL_MAX
        if (z == 0 || z == WALL_MAX) {
            return x >= DOOR_MIN && x <= DOOR_MAX;
        }
        return z >= DOOR_MIN && z <= DOOR_MAX;
    }

    private static BlockState wallState(int dy, boolean stoneRoom) {
        if (stoneRoom) {
            return (dy % 4 == 0) ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                    : (dy % 3 == 0 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState()
                                   : Blocks.STONE_BRICKS.defaultBlockState());
        }
        if (dy <= 2) {
            return Blocks.OAK_PLANKS.defaultBlockState();
        }
        if (dy == 3) {
            return Blocks.DARK_OAK_PLANKS.defaultBlockState();
        }
        return (dy % 5 == 4) ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : wallpaper();
    }

    /**
     * Trims one of the four doorways of a room: jambs either side of the 5-wide
     * opening, a lintel above it, and two blocks of trim inside the room. Nothing
     * is ever written into the opening itself.
     */
    private void frameDoorway(ChunkAccess chunk, int minX, int minZ, int bx, int bz,
                              Direction side, boolean stoneRoom) {
        BlockState trim = stoneRoom ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState()
                : ModBlocks.HOUSE_DOORFRAME.get().defaultBlockState();
        boolean alongX = (side.getAxis() == Direction.Axis.X);
        int inwardX = -side.getStepX();     // side=WEST -> trim sits to the east (inside)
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
                if (opening) {
                    continue;
                }
                if (!jamb && !lintel) {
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

    private void frameAllDoors(ChunkAccess chunk, int minX, int minZ, int bx, int bz, boolean stoneRoom) {
        for (Direction side : new Direction[]{Direction.NORTH, Direction.SOUTH,
                                              Direction.WEST, Direction.EAST}) {
            frameDoorway(chunk, minX, minZ, bx, bz, side, stoneRoom);
        }
    }

    private void placeDoorLamps(ChunkAccess chunk, int minX, int minZ, int bx, int bz,
                                boolean lit, boolean stoneRoom) {
        BlockState s = lamp(lit && !stoneRoom);
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + DOOR_HEIGHT + 2, bz + 1, s);
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + DOOR_HEIGHT + 2, bz + WALL_MAX - 1, s);
        set(chunk, minX, minZ, bx + 1, FLOOR_Y + DOOR_HEIGHT + 2, bz + 32, s);
        set(chunk, minX, minZ, bx + WALL_MAX - 1, FLOOR_Y + DOOR_HEIGHT + 2, bz + 32, s);
    }

    // ------------------------------------------------------------------ rooms

    private void decorate(ChunkAccess chunk, int minX, int minZ, int bx, int bz,
                          int variant, int sx, int sz) {
        switch (variant) {
            case 0 -> meadow(chunk, minX, minZ, bx, bz);
            case 1 -> livingRoom(chunk, minX, minZ, bx, bz);
            case 2 -> stairHall(chunk, minX, minZ, bx, bz);
            case 3 -> bedroomCorridor(chunk, minX, minZ, bx, bz, sx, sz);
            case 4 -> puzzleRoom(chunk, minX, minZ, bx, bz);
            case 5 -> exitRoom(chunk, minX, minZ, bx, bz);
            case 7 -> kitchen(chunk, minX, minZ, bx, bz, sx, sz);
            case 8 -> study(chunk, minX, minZ, bx, bz, sx, sz);
            case 9 -> bathroom(chunk, minX, minZ, bx, bz);
            default -> livingRoom(chunk, minX, minZ, bx, bz);
        }
    }

    /** The entrance room: an indoor meadow with a still pond and a hedge ring. */
    private void meadow(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 2; x < WALL_MAX - 1; x++) {
            for (int z = 2; z < WALL_MAX - 1; z++) {
                int h = Math.floorMod(x * 31 + z * 17, 29);
                if (x >= 24 && x <= 40 && z >= 20 && z <= 32) {
                    continue;
                }
                if (h % 6 == 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.BLUE_ORCHID.defaultBlockState());
                } else if (h % 9 == 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.DANDELION.defaultBlockState());
                } else if (h % 13 == 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.GRASS.defaultBlockState());
                } else if (h % 23 == 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.POPPY.defaultBlockState());
                }
            }
        }
        // pond
        for (int x = 24; x <= 40; x++) {
            for (int z = 20; z <= 32; z++) {
                boolean rim = (x == 24 || x == 40 || z == 20 || z == 32);
                if (rim) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                            ModBlocks.HOUSE_POND_TILE.get().defaultBlockState());
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.AIR.defaultBlockState());
                } else {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, Blocks.WATER.defaultBlockState());
                    set(chunk, minX, minZ, bx + x, FLOOR_Y - 1, bz + z, Blocks.WATER.defaultBlockState());
                    set(chunk, minX, minZ, bx + x, FLOOR_Y - 2, bz + z, Blocks.CLAY.defaultBlockState());
                }
            }
        }
        set(chunk, minX, minZ, bx + 30, FLOOR_Y + 1, bz + 24, Blocks.LILY_PAD.defaultBlockState());
        set(chunk, minX, minZ, bx + 35, FLOOR_Y + 1, bz + 28, Blocks.LILY_PAD.defaultBlockState());
        // hedges along two walls + a fence separating the meadow from the hall
        for (int x = 6; x <= 56; x++) {
            if (x >= DOOR_MIN - 1 && x <= DOOR_MAX + 1) {
                continue;   // keep the way north open
            }
            for (int dy = 1; dy <= 2; dy++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 5, Blocks.OAK_LEAVES.defaultBlockState());
            }
        }
        for (int z = 10; z <= 56; z++) {
            if (z >= DOOR_MIN - 1 && z <= DOOR_MAX + 1) {
                continue;   // and the way west
            }
            set(chunk, minX, minZ, bx + 5, FLOOR_Y + 1, bz + z, Blocks.OAK_FENCE.defaultBlockState());
        }
        // a couple of indoor trees
        for (int[] t : new int[][]{{16, 44}, {48, 48}}) {
            for (int dy = 1; dy <= 4; dy++) {
                set(chunk, minX, minZ, bx + t[0], FLOOR_Y + dy, bz + t[1], Blocks.OAK_LOG.defaultBlockState());
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    set(chunk, minX, minZ, bx + t[0] + dx, FLOOR_Y + 5, bz + t[1] + dz,
                            Blocks.OAK_LEAVES.defaultBlockState());
                }
            }
        }
        // spawn pad stays clear
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                set(chunk, minX, minZ, SPAWN_X + dx, FLOOR_Y + 1, SPAWN_Z + dz, Blocks.AIR.defaultBlockState());
            }
        }
    }

    /** Fireplace, two sofas, a rug, shelves and a dining table. */
    private void livingRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState rug = ModBlocks.HOUSE_CARPET_TILE.get().defaultBlockState();
        for (int x = 8; x <= 56; x++) {
            for (int z = 8; z <= 56; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks());
            }
        }
        for (int x = 12; x <= 52; x++) {
            for (int z = 18; z <= 46; z++) {
                if ((x + z) % 3 != 0) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, rug);
                }
            }
        }
        // fireplace on the north wall
        for (int x = 26; x <= 38; x++) {
            for (int dy = 1; dy <= 6; dy++) {
                boolean opening = (x >= 30 && x <= 34 && dy <= 3);
                set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 8,
                        opening ? ModBlocks.HOUSE_SEALED_WALL.get().defaultBlockState()
                                : Blocks.BRICKS.defaultBlockState());
            }
        }
        for (int x = 28; x <= 36; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 7, bz + 8, Blocks.BRICKS.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + 1, bz + 8, Blocks.CAMPFIRE.defaultBlockState());
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + 4, bz + 8, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        // mantel clutter
        set(chunk, minX, minZ, bx + 29, FLOOR_Y + 4, bz + 8, Blocks.FLOWER_POT.defaultBlockState());
        set(chunk, minX, minZ, bx + 35, FLOOR_Y + 4, bz + 8, Blocks.LANTERN.defaultBlockState());
        // sofas facing the fire
        sofa(chunk, minX, minZ, bx + 20, bz + 22, 9, Direction.SOUTH);
        sofa(chunk, minX, minZ, bx + 34, bz + 22, 9, Direction.SOUTH);
        // coffee table
        for (int x = 28; x <= 34; x++) {
            for (int z = 26; z <= 30; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 31, FLOOR_Y + 2, bz + 28, Blocks.FLOWER_POT.defaultBlockState());
        // bookshelves along the east wall
        for (int z = 14; z <= 30; z += 2) {
            for (int dy = 1; dy <= 3; dy++) {
                set(chunk, minX, minZ, bx + 56, FLOOR_Y + dy, bz + z, Blocks.BOOKSHELF.defaultBlockState());
            }
        }
        // dining corner
        for (int x = 42; x <= 52; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 40, Blocks.DARK_OAK_FENCE.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 40, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        for (int x = 44; x <= 50; x += 6) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 38, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH));
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 42, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH));
        }
        set(chunk, minX, minZ, bx + 47, FLOOR_Y + 3, bz + 40, Blocks.LANTERN.defaultBlockState()
                .setValue(LanternBlock.HANGING, true));
        sign(chunk, minX, minZ, bx + 20, FLOOR_Y + 1, bz + 12, 8, "home?");
    }

    private void sofa(ChunkAccess chunk, int minX, int minZ, int x0, int z0, int len, Direction facing) {
        BlockState wool = Blocks.RED_WOOL.defaultBlockState();
        for (int i = 0; i < len; i++) {
            int x = x0 + i;
            set(chunk, minX, minZ, x, FLOOR_Y + 1, z0, wool);
            set(chunk, minX, minZ, x, FLOOR_Y + 2, z0, Blocks.RED_WOOL.defaultBlockState());
        }
        for (int i = 0; i < len; i++) {
            set(chunk, minX, minZ, x0 + i, FLOOR_Y + 2, z0 + 1, wool);
            if (i == 0 || i == len - 1) {
                set(chunk, minX, minZ, x0 + i, FLOOR_Y + 3, z0 + 1, wool);
            }
        }
        for (int i = 0; i < len; i++) {
            set(chunk, minX, minZ, x0 + i, FLOOR_Y + 1, z0 + 1, wool);
        }
    }

    /** Grand staircase, red carpet runner and a chandelier. */
    private void stairHall(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState carpet = ModBlocks.HOUSE_CARPET_TILE.get().defaultBlockState();
        for (int x = 26; x <= 38; x++) {
            for (int z = 6; z <= 56; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, carpet);
            }
        }
        for (int x = 16; x <= 48; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 14, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 48, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        // staircase climbing the east side
        for (int step = 0; step < 9; step++) {
            int wx = bx + 40 + step;
            if (wx > bx + WALL_MAX - 2) {
                break;
            }
            for (int h = 1; h <= step + 1; h++) {
                for (int z = 20; z <= 44; z++) {
                    set(chunk, minX, minZ, wx, FLOOR_Y + h, bz + z,
                            (h == step + 1) ? Blocks.DARK_OAK_PLANKS.defaultBlockState()
                                            : Blocks.BRICKS.defaultBlockState());
                }
            }
            // carpet in the middle of each tread
            for (int z = 28; z <= 36; z++) {
                set(chunk, minX, minZ, wx, FLOOR_Y + step + 1, bz + z, Blocks.RED_WOOL.defaultBlockState());
            }
            for (int z = 20; z <= 44; z += 4) {
                set(chunk, minX, minZ, wx, FLOOR_Y + step + 2, bz + z, Blocks.OAK_FENCE.defaultBlockState());
            }
        }
        // balustrade posts on the floor
        for (int z = 20; z <= 44; z += 4) {
            set(chunk, minX, minZ, bx + 39, FLOOR_Y + 1, bz + z, Blocks.OAK_FENCE.defaultBlockState());
        }
        // chandelier
        for (int dy = 1; dy <= 3; dy++) {
            set(chunk, minX, minZ, bx + 32, CEIL_Y - dy, bz + 32, Blocks.CHAIN.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 32, CEIL_Y - 4, bz + 32, Blocks.LANTERN.defaultBlockState());
        for (int d = -2; d <= 2; d += 2) {
            set(chunk, minX, minZ, bx + 32 + d, CEIL_Y - 4, bz + 32, lamp(true));
            set(chunk, minX, minZ, bx + 32, CEIL_Y - 4, bz + 32 + d, lamp(true));
        }
        // portrait frames on the west wall
        for (int z = 24; z <= 40; z += 8) {
            for (int dy = 3; dy <= 5; dy++) {
                set(chunk, minX, minZ, bx + 1, FLOOR_Y + dy, bz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                set(chunk, minX, minZ, bx + 1, FLOOR_Y + dy, bz + z + 1, Blocks.MOSS_BLOCK.defaultBlockState());
            }
        }
    }

    /**
     * A hall of identical spruce doors. The door rows sit inside shallow alcoves
     * against the long walls, so the middle of the room stays walkable and none of
     * the four sector doorways is ever blocked.
     */
    private void bedroomCorridor(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState bricks = Blocks.STONE_BRICKS.defaultBlockState();
        for (int x = 2; x < WALL_MAX - 1; x++) {
            for (int z = 6; z <= 56; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks());
            }
        }
        // alcove walls: short stubs sticking ~5 blocks out of the long walls
        for (int z = 8; z <= 56; z += 12) {
            for (int x = 2; x <= 7; x++) {
                for (int dy = 1; dy <= 7; dy++) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z, bricks);
                }
            }
            for (int x = WALL_MAX - 7; x <= WALL_MAX - 2; x++) {
                for (int dy = 1; dy <= 7; dy++) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z, bricks);
                }
            }
        }
        for (int z = 14; z <= 56; z += 12) {
            for (int x = 8; x <= 56; x += 12) {
                if (x > WALL_MAX - 8) {
                    continue;
                }
                door(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z - 1, Direction.SOUTH);
                set(chunk, minX, minZ, bx + x + 2, FLOOR_Y + 3, bz + z, Blocks.TORCH.defaultBlockState());
                sign(chunk, minX, minZ, bx + x - 1, FLOOR_Y + 2, bz + z - 1, 0, "");
            }
        }
        for (int z = 20; z <= 50; z += 15) {
            for (int x : new int[]{20, 42}) {
                bed(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Direction.EAST);
                set(chunk, minX, minZ, bx + x + 4, FLOOR_Y + 1, bz + z, Blocks.BARREL.defaultBlockState());
            }
        }
        for (int x = 12; x <= 52; x += 20) {
            set(chunk, minX, minZ, bx + x, CEIL_Y - 1, bz + 30, Blocks.CHAIN.defaultBlockState());
            set(chunk, minX, minZ, bx + x, CEIL_Y - 2, bz + 30, Blocks.LANTERN.defaultBlockState());
        }
    }

    /** Jungle-temple chamber: glyph floor, dais, three lever sockets, braziers. */
    private void puzzleRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        for (int x = 2; x < WALL_MAX - 1; x++) {
            for (int z = 2; z < WALL_MAX - 1; z++) {
                if ((x + z) % 9 == 0 || Math.abs(x - 32) == Math.abs(z - 32)) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                            ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState());
                }
            }
        }
        // pillars
        for (int px : new int[]{10, 54}) {
            for (int pz : new int[]{10, 54}) {
                for (int dy = 1; dy <= ROOM_HEIGHT - 1; dy++) {
                    set(chunk, minX, minZ, bx + px, FLOOR_Y + dy, bz + pz,
                            dy % 3 == 0 ? mossy : stone);
                }
                set(chunk, minX, minZ, bx + px, FLOOR_Y + ROOM_HEIGHT - 1, bz + pz,
                        Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
        // the dais the levers sit on (positions match UnderWorldEventDirector)
        for (int x = 24; x <= 40; x++) {
            for (int z = 36; z <= 48; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, stone);
            }
        }
        for (int x = 26; x <= 38; x++) {
            for (int z = 38; z <= 46; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z,
                        ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState());
            }
        }
        for (int x = 28; x <= 36; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 46, mossy);
        }
        // brazier bowls flanking the dais
        for (int x : new int[]{22, 42}) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 40, stone);
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 40, Blocks.CAMPFIRE.defaultBlockState());
        }
        // hanging unlit lamps — they come on when the puzzle is solved
        for (int x = 14; x < 54; x += 10) {
            for (int z = 16; z <= 44; z += 12) {
                set(chunk, minX, minZ, bx + x, CEIL_Y - 1, bz + z, lamp(false));
                set(chunk, minX, minZ, bx + x, CEIL_Y - 2, bz + z, Blocks.CHAIN.defaultBlockState());
            }
        }
        sign(chunk, minX, minZ, bx + 26, FLOOR_Y + 1, bz + 30, 0, "flip the outer two. leave the middle alone.");
    }

    /** Sealed exit chamber with the iron gate at the end of a lit walkway. */
    private void exitRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState sealed = ModBlocks.HOUSE_SEALED_WALL.get().defaultBlockState();
        // clear the shell again: the exit room is bedrock-sealed on every side
        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                boolean border = (x == 0 || x == WALL_MAX || z == 0 || z == WALL_MAX);
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    if (border) {
                        boolean doorway = (dy <= DOOR_HEIGHT) && inDoorSpan(x, z) && x == 0;
                        set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z,
                                doorway ? Blocks.AIR.defaultBlockState() : sealed);
                    }
                }
            }
        }
        // inner gate wall at local x = 52 (GATE_X) with a 3-high slot for the gate
        for (int z = 2; z < WALL_MAX - 1; z++) {
            for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                boolean slot = (z == 32 && dy <= 3);
                set(chunk, minX, minZ, bx + 52, FLOOR_Y + dy, bz + z,
                        slot ? Blocks.AIR.defaultBlockState() : sealed);
            }
        }
        // walkway and lamps
        for (int x = 2; x <= 51; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 32, Blocks.SMOOTH_STONE.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 31, Blocks.SMOOTH_STONE.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 33, Blocks.SMOOTH_STONE.defaultBlockState());
        }
        for (int x = 8; x <= 48; x += 8) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 29, lamp(true));
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 35, lamp(true));
        }
        for (int z = 20; z <= 44; z++) {
            for (int dy = 1; dy <= 2; dy++) {
                set(chunk, minX, minZ, bx + 2, FLOOR_Y + dy, bz + z, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
    }

    private void kitchen(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        // counters along the south wall
        for (int x = 8; x <= 56; x++) {
            for (int z = 48; z <= 52; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.SMOOTH_STONE.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.POLISHED_ANDESITE.defaultBlockState());
            }
        }
        for (int x : new int[]{12, 20, 28, 36, 44, 52}) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 50, Blocks.BARREL.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 50, Blocks.POLISHED_ANDESITE.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 16, FLOOR_Y + 3, bz + 49, Blocks.FURNACE.defaultBlockState());
        set(chunk, minX, minZ, bx + 24, FLOOR_Y + 3, bz + 49, Blocks.SMOKER.defaultBlockState());
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + 3, bz + 49, Blocks.CAULDRON.defaultBlockState());
        // sink
        for (int x = 12; x <= 16; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 48, Blocks.WATER.defaultBlockState());
        }
        // island
        for (int x = 20; x <= 44; x++) {
            for (int z = 28; z <= 34; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.OAK_PLANKS.defaultBlockState());
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        for (int x = 24; x <= 40; x += 8) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 31, Blocks.LANTERN.defaultBlockState());
        }
        // dinner table
        for (int x = 24; x <= 40; x++) {
            for (int z = 12; z <= 20; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
        for (int x : new int[]{24, 40}) {
            for (int z : new int[]{12, 20}) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.DARK_OAK_FENCE.defaultBlockState());
            }
        }
        for (int x = 26; x <= 38; x += 4) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 26, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.NORTH));
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 8, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.SOUTH));
        }
        sign(chunk, minX, minZ, bx + 32, FLOOR_Y + 1, bz + 44, 0, "dinner was at six. it is always six.");
    }

    private void study(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        for (int z = 8; z <= 56; z++) {
            if (z >= DOOR_MIN - 2 && z <= DOOR_MAX + 2) {
                continue;   // leave the middle of the room walkable
            }
            for (int x = 12; x <= 16; x++) {
                for (int dy = 1; dy <= 3; dy++) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z, Blocks.BOOKSHELF.defaultBlockState());
                }
            }
        }
        // reading desk
        for (int x = 30; x <= 44; x++) {
            for (int z = 24; z <= 30; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            }
        }
        set(chunk, minX, minZ, bx + 36, FLOOR_Y + 2, bz + 27, Blocks.LECTERN.defaultBlockState());
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + 2, bz + 27, Blocks.LANTERN.defaultBlockState());
        set(chunk, minX, minZ, bx + 40, FLOOR_Y + 2, bz + 27, Blocks.FLOWER_POT.defaultBlockState());
        set(chunk, minX, minZ, bx + 36, FLOOR_Y + 1, bz + 32, Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.SOUTH));
        // rug + armchair
        for (int x = 30; x <= 46; x++) {
            for (int z = 36; z <= 48; z++) {
                set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                        ((x + z) % 4 == 0) ? Blocks.BROWN_WOOL.defaultBlockState()
                                : ModBlocks.HOUSE_CARPET_TILE.get().defaultBlockState());
            }
        }
        for (int x = 36; x <= 40; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 44, Blocks.BROWN_WOOL.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 45, Blocks.BROWN_WOOL.defaultBlockState());
        }
        // peeling wallpaper patch
        for (int x = 26; x <= 34; x++) {
            for (int dy = 4; dy <= 8; dy++) {
                set(chunk, minX, minZ, bx + 56, FLOOR_Y + dy, bz + x,
                        (dy + x) % 3 == 0 ? Blocks.DIRT.defaultBlockState() : wallpaper());
            }
        }
    }

    private void bathroom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 20; x <= 44; x++) {
            for (int z = 20; z <= 44; z++) {
                boolean rim = (x == 20 || x == 44 || z == 20 || z == 44);
                if (rim) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.QUARTZ_BLOCK.defaultBlockState());
                } else {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, Blocks.WATER.defaultBlockState());
                    set(chunk, minX, minZ, bx + x, FLOOR_Y - 1, bz + z, Blocks.WATER.defaultBlockState());
                    set(chunk, minX, minZ, bx + x, FLOOR_Y - 2, bz + z, Blocks.QUARTZ_BLOCK.defaultBlockState());
                }
            }
        }
        // tiles + mirrors
        for (int x = 4; x < WALL_MAX - 3; x++) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 52, Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState());
            set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 10, Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState());
        }
        for (int z = 24; z <= 40; z += 4) {
            for (int dy = 4; dy <= 7; dy++) {
                set(chunk, minX, minZ, bx + 1, FLOOR_Y + dy, bz + z, Blocks.GLASS.defaultBlockState());
            }
        }
        for (int x = 26; x <= 38; x += 6) {
            set(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 8, Blocks.CAULDRON.defaultBlockState());
        }
        set(chunk, minX, minZ, bx + 32, FLOOR_Y + 1, bz + 48, Blocks.WATER_CAULDRON.defaultBlockState());
    }

    // ------------------------------------------------------------------ props

    private void door(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, Direction facing) {
        set(chunk, minX, minZ, wx, wy, wz, Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(chunk, minX, minZ, wx, wy + 1, wz, Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private void bed(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, Direction facing) {
        Direction head = facing.getOpposite();
        set(chunk, minX, minZ, wx, wy, wz, Blocks.RED_BED.defaultBlockState()
                .setValue(BedBlock.FACING, facing)
                .setValue(BedBlock.PART, BedPart.FOOT));
        set(chunk, minX, minZ, wx + head.getStepX(), wy, wz + head.getStepZ(),
                Blocks.RED_BED.defaultBlockState()
                        .setValue(BedBlock.FACING, facing)
                        .setValue(BedBlock.PART, BedPart.HEAD));
    }

    private void sign(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, int rotation, String text) {
        set(chunk, minX, minZ, wx, wy, wz, Blocks.BIRCH_SIGN.defaultBlockState()
                .setValue(StandingSignBlock.ROTATION, rotation));
    }

    private void decorateThresholds(ChunkAccess chunk, int minX, int minZ,
                                    int sx0, int sx1, int sz0, int sz1) {
        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * SECTOR_SIZE;
                int bz = sz * SECTOR_SIZE;
                for (int x = DOOR_MIN - 1; x <= DOOR_MAX + 1; x++) {
                    set(chunk, minX, minZ, bx + x, FLOOR_Y, bz + DOOR_MIN + 2,
                            ModBlocks.HOUSE_CARPET_TILE.get().defaultBlockState());
                }
                // dust and cobwebs at the thresholds
                for (int i = 0; i < 3; i++) {
                    set(chunk, minX, minZ, bx + 30 + i * 2, CEIL_Y - 1, bz + 29,
                            Blocks.COBWEB.defaultBlockState());
                }
            }
        }
    }

    // ------------------------------------------------------------------ shaft

    /** Descending stair tunnel from the Voidcraft abyss down to the door rift. */
    private void placeEntranceShaft(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int topX = SHAFT_X - bx;
        int topZ = SHAFT_Z - bz;

        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                set(chunk, minX, minZ, bx + topX + dx, SHAFT_TOP_Y - 1, bz + topZ + dz, cobble);
                for (int dy = 0; dy <= 4; dy++) {
                    set(chunk, minX, minZ, bx + topX + dx, SHAFT_TOP_Y + dy, bz + topZ + dz, air);
                }
            }
        }
        int steps = SHAFT_TOP_Y - SHAFT_BOTTOM_Y;
        for (int step = 0; step < steps; step++) {
            int wy = SHAFT_TOP_Y - 1 - step;
            int wz = topZ - step;
            for (int dx = -2; dx <= 2; dx++) {
                int wx = bx + topX + dx;
                int absZ = bz + wz;
                set(chunk, minX, minZ, wx, wy, absZ, (step % 2 == 0) ? stone : cobble);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean side = (Math.abs(dx) == 2);
                    set(chunk, minX, minZ, wx, wy + dy, absZ, side ? stone : air);
                }
                set(chunk, minX, minZ, wx, wy + 5, absZ, stone);
            }
            if (step % 5 == 0) {
                set(chunk, minX, minZ, bx + topX + 1, wy + 3, bz + wz, Blocks.TORCH.defaultBlockState());
                set(chunk, minX, minZ, bx + topX - 1, wy + 3, bz + wz, Blocks.TORCH.defaultBlockState());
            }
        }
        int endZ = topZ - steps;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -5; dz <= 3; dz++) {
                int wx = bx + topX + dx;
                int wz = bz + endZ + dz;
                set(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y, wz, stone);
                for (int dy = 1; dy <= 5; dy++) {
                    boolean border = (Math.abs(dx) == 4 || dz == -5 || dz == 3);
                    set(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y + dy, wz, border ? stone : air);
                }
                set(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y + 6, wz, stone);
            }
        }
        int doorZ = endZ - 5;
        for (int dy = 1; dy <= 4; dy++) {
            set(chunk, minX, minZ, bx + topX - 1, SHAFT_BOTTOM_Y + dy, bz + doorZ, stone);
            set(chunk, minX, minZ, bx + topX + 1, SHAFT_BOTTOM_Y + dy, bz + doorZ, stone);
        }
        set(chunk, minX, minZ, bx + topX, SHAFT_BOTTOM_Y + 5, bz + doorZ, stone);
        for (int dy = 1; dy <= 3; dy++) {
            set(chunk, minX, minZ, bx + topX, SHAFT_BOTTOM_Y + dy, bz + doorZ,
                    ModBlocks.HOUSE_PORTAL.get().defaultBlockState());
        }
        for (int dy = 1; dy <= 3; dy++) {
            set(chunk, minX, minZ, bx + topX - 3, SHAFT_BOTTOM_Y + dy, bz + endZ,
                    Blocks.TORCH.defaultBlockState());
            set(chunk, minX, minZ, bx + topX + 3, SHAFT_BOTTOM_Y + dy, bz + endZ,
                    Blocks.TORCH.defaultBlockState());
        }
        sign(chunk, minX, minZ, bx + topX - 2, SHAFT_BOTTOM_Y + 1, bz + doorZ + 1, 0, "the door is open.");
    }

    // ------------------------------------------------------------------ helpers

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
        info.add("Under World: The House");
    }
}
