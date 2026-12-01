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
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.BlockState;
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
 * The House: an endless, dim liminal house stitched together out of rooms that only
 * half-remember being a home — a flower meadow under a dirt ceiling, a porch with a
 * painted sky wall, a staircase hall with red carpet, and long plank corridors with
 * spruce doors and torches. Lamps stay dark until the lever puzzle is solved, and the
 * exit room is sealed in unbreakable blocks so there is no way out but the gate.
 */
public class HouseChunkGenerator extends ChunkGenerator {
    public static final Codec<HouseChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HouseChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int SECTOR_SIZE = 64;
    public static final int ROOM_MIN = 8;
    public static final int ROOM_MAX = 56;
    public static final int ROOM_HEIGHT = 9;

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    /** Entrance tunnel coming down from Voidcraft (sector -2, 0). */
    public static final int SHAFT_SECTOR_X = -2;
    public static final int SHAFT_SECTOR_Z = 0;
    public static final int SHAFT_TOP_Y = FLOOR_Y + 1;
    public static final int SHAFT_X = SHAFT_SECTOR_X * SECTOR_SIZE + 28;
    public static final int SHAFT_Z = SHAFT_SECTOR_Z * SECTOR_SIZE + 52;
    public static final int SHAFT_BOTTOM_Y = FLOOR_Y - 30;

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

    private static int roomVariant(int sx, int sz) {
        if (sx == 0 && sz == 0) return 0;      // flower meadow entry room
        if (sx == 1 && sz == 0) return 1;      // porch + painted sky wall
        if (sx == 2 && sz == 0) return 2;      // staircase hall with carpet
        if (sx == 3 && sz == 0) return 3;      // corridor of spruce doors
        if (sx == PUZZLE_SECTOR_X && sz == PUZZLE_SECTOR_Z) return 4; // lever puzzle
        if (sx == EXIT_SECTOR_X && sz == EXIT_SECTOR_Z) return 5;     // sealed exit room
        if (sx == SHAFT_SECTOR_X && sz == SHAFT_SECTOR_Z) return 6;   // entrance shaft
        if (sz == 0) return Math.floorMod(sx, 4);
        return Math.floorMod(sx * 7 + sz * 13, 4);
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
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        int sx0 = Math.floorDiv(minX, SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(maxX, SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(maxZ, SECTOR_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * SECTOR_SIZE;
                int bz = sz * SECTOR_SIZE;
                int variant = roomVariant(sx, sz);

                if (variant == 6) {
                    placeEntranceShaft(chunk, minX, minZ, bx, bz);
                    continue;
                }

                placeRoomShell(chunk, minX, minZ, bx, bz, variant);
                placeCorridors(chunk, minX, minZ, bx, bz);
                switch (variant) {
                    case 0 -> placeFlowerRoom(chunk, minX, minZ, bx, bz);
                    case 1 -> placePorchRoom(chunk, minX, minZ, bx, bz);
                    case 2 -> placeStairHall(chunk, minX, minZ, bx, bz);
                    case 3 -> placeDoorCorridor(chunk, minX, minZ, bx, bz);
                    case 4 -> placePuzzleRoom(chunk, minX, minZ, bx, bz);
                    case 5 -> placeExitRoom(chunk, minX, minZ, bx, bz);
                    default -> placeFlowerRoom(chunk, minX, minZ, bx, bz);
                }
                // Rooms build their own walls, so the corridor mouths have to be cut open
                // again afterwards — otherwise every room would be sealed. The exit room
                // (variant 5) is deliberately left sealed except for its own doorway.
                if (variant != 5) {
                    carveCorridorPassages(chunk, minX, minZ, bx, bz);
                }
            }
        }
    }

    private static BlockState wall() {
        return Blocks.DIRT.defaultBlockState();
    }

    /** Our own wallpaper block for the upper walls, vanilla plaster below. */
    private static BlockState wallpaper() {
        return ModBlocks.HOUSE_WALLPAPER.get().defaultBlockState();
    }

    private static BlockState ceiling() {
        return Blocks.COARSE_DIRT.defaultBlockState();
    }

    private static BlockState floor() {
        return Blocks.OAK_PLANKS.defaultBlockState();
    }

    /** Dark room shell: plank floor, dirt walls with plank wainscot, dirt ceiling. */
    private static void placeRoomShell(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int variant) {
        BlockState floorState = (variant == 0) ? Blocks.GRASS_BLOCK.defaultBlockState()
                : (variant == 5 ? Blocks.STONE_BRICKS.defaultBlockState() : floor());
        for (int x = ROOM_MIN; x <= ROOM_MAX; x++) {
            for (int z = ROOM_MIN; z <= ROOM_MAX; z++) {
                int wx = bx + x;
                int wz = bz + z;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y - 2, wz, Blocks.DIRT.defaultBlockState());
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y - 1, wz, Blocks.DIRT.defaultBlockState());
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, floorState);

                boolean border = (x == ROOM_MIN || x == ROOM_MAX || z == ROOM_MIN || z == ROOM_MAX);
                for (int dy = 1; dy <= ROOM_HEIGHT + 1; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (dy == ROOM_HEIGHT + 1) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, ceiling());
                    } else if (border) {
                        BlockState state = (dy <= 2) ? Blocks.OAK_PLANKS.defaultBlockState()
                                : (dy % 4 == 3 ? wallpaper() : wall());
                        if (variant == 5) {
                            state = Blocks.STONE_BRICKS.defaultBlockState();
                        }
                        setInChunk(chunk, minX, minZ, wx, wy, wz, state);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    /** Cross corridors cutting through the walls of neighbouring rooms. */
    private static void placeCorridors(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState planks = floor();
        BlockState wall = Blocks.DIRT.defaultBlockState();
        for (int i = 0; i <= SECTOR_SIZE; i++) {
            for (int w = 30; w <= 34; w++) {
                int wx = bx + i;
                int wz = bz + w;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, planks);
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 8, wz, ceiling());
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    boolean sideWall = (w == 30 || w == 34);
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz,
                            sideWall ? wall : Blocks.AIR.defaultBlockState());
                }
                int wx2 = bx + w;
                int wz2 = bz + i;
                setInChunk(chunk, minX, minZ, wx2, FLOOR_Y, wz2, planks);
                setInChunk(chunk, minX, minZ, wx2, FLOOR_Y + 8, wz2, ceiling());
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    boolean sideWall2 = (w == 30 || w == 34);
                    setInChunk(chunk, minX, minZ, wx2, FLOOR_Y + dy, wz2,
                            sideWall2 ? wall : Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Warm the corridors with a sparse torch every 16 blocks
        for (int i = 8; i < SECTOR_SIZE; i += 16) {
            setInChunk(chunk, minX, minZ, bx + i, FLOOR_Y + 3, bz + 31, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + 31, FLOOR_Y + 3, bz + i, Blocks.TORCH.defaultBlockState());
        }
    }

    // image-43: indoor meadow of blue & yellow flowers under a dirt ceiling with hedges
    private static void placeFlowerRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        for (int x = 12; x <= 52; x++) {
            for (int z = 12; z <= 52; z++) {
                int wx = bx + x;
                int wz = bz + z;
                if (x >= 30 && x <= 34 && z >= 30 && z <= 34) {
                    continue;
                }
                int hash = Math.floorMod(x * 31 + z * 17, 23);
                if (hash % 5 == 0) {
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 1, wz,
                            Blocks.BLUE_ORCHID.defaultBlockState());
                } else if (hash % 7 == 0) {
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 1, wz,
                            Blocks.DANDELION.defaultBlockState());
                } else if (hash % 11 == 0) {
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 1, wz,
                            Blocks.GRASS.defaultBlockState());
                }
            }
        }
        // A still pond in the corner of the meadow: Demon Fish wait in it
        for (int x = 38; x <= 46; x++) {
            for (int z = 18; z <= 26; z++) {
                boolean rim = (x == 38 || x == 46 || z == 18 || z == 26);
                if (rim) {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                            ModBlocks.HOUSE_POND_TILE.get().defaultBlockState());
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.AIR.defaultBlockState());
                } else {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, Blocks.WATER.defaultBlockState());
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y - 1, bz + z, Blocks.WATER.defaultBlockState());
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y - 2, bz + z, Blocks.CLAY.defaultBlockState());
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.AIR.defaultBlockState());
                }
            }
        }
        setInChunk(chunk, minX, minZ, bx + 42, FLOOR_Y + 1, bz + 22, Blocks.LILY_PAD.defaultBlockState());

        // Oak-leaf hedges and a strip of sugar cane along the walls
        for (int x = 14; x <= 50; x++) {
            for (int dy = 1; dy <= 3; dy++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 14, Blocks.OAK_LEAVES.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 50, Blocks.OAK_LEAVES.defaultBlockState());
            }
        }
        for (int z = 18; z <= 46; z++) {
            for (int dy = 1; dy <= 2; dy++) {
                setInChunk(chunk, minX, minZ, bx + 14, FLOOR_Y + dy, bz + z, Blocks.SUGAR_CANE.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + 50, FLOOR_Y + dy, bz + z, Blocks.SUGAR_CANE.defaultBlockState());
            }
        }
        // Two oak fence paddocks like the reference screenshot
        for (int x = 20; x <= 26; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 22, Blocks.OAK_FENCE.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 42, Blocks.OAK_FENCE.defaultBlockState());
        }
        for (int z = 22; z <= 42; z++) {
            setInChunk(chunk, minX, minZ, bx + 20, FLOOR_Y + 1, bz + z, Blocks.OAK_FENCE.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + 26, FLOOR_Y + 1, bz + z, Blocks.OAK_FENCE.defaultBlockState());
        }
        // Spawn pad: clear the central flowers so nothing suffocates on arrival
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                setInChunk(chunk, minX, minZ, bx + 10 + dx, FLOOR_Y + 1, bz + 10 + dz, Blocks.AIR.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + 10 + dx, FLOOR_Y + 2, bz + 10 + dz, Blocks.AIR.defaultBlockState());
            }
        }
    }

    // image-45: wooden porch, fence railing, mini house and a wall painted as blue sky with clouds
    private static void placePorchRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();

        for (int x = 12; x <= 52; x++) {
            for (int z = 12; z <= 52; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks);
            }
        }
        // Painted sky wall on the north side: blue with grey cloud crosses
        for (int x = 12; x <= 52; x++) {
            for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                int hash = Math.floorMod(x * 13 + dy * 29, 17);
                BlockState paint = (hash < 4)
                        ? Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState()
                        : Blocks.BLUE_CONCRETE.defaultBlockState();
                if (dy == ROOM_HEIGHT - 1 && hash == 9) {
                    paint = Blocks.YELLOW_CONCRETE.defaultBlockState();
                }
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 12, paint);
            }
        }
        // Fence railing facing the painted sky, exactly like the reference porch
        for (int x = 14; x <= 50; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 18, Blocks.OAK_FENCE.defaultBlockState());
        }
        for (int x = 15; x <= 49; x += 4) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 17, Blocks.OAK_FENCE.defaultBlockState());
        }
        // Miniature wooden house in the middle of the porch
        int hx = bx + 34;
        int hz = bz + 30;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 1; dy <= 6; dy++) {
                    boolean wallX = (Math.abs(dx) == 6);
                    boolean wallZ = (Math.abs(dz) == 6);
                    if (dy == 6) {
                        setInChunk(chunk, minX, minZ, hx + dx, FLOOR_Y + dy, hz + dz,
                                Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    } else if (wallX || wallZ) {
                        boolean window = ((Math.abs(dx) == 6 && Math.abs(dz) <= 2) || (Math.abs(dz) == 6 && Math.abs(dx) <= 2))
                                && dy == 3;
                        boolean doorway = (dz == 6 && Math.abs(dx) <= 1 && dy <= 2);
                        setInChunk(chunk, minX, minZ, hx + dx, FLOOR_Y + dy, hz + dz,
                                doorway ? Blocks.AIR.defaultBlockState()
                                        : window ? Blocks.GLASS_PANE.defaultBlockState()
                                        : Blocks.OAK_PLANKS.defaultBlockState());
                    } else if (dy <= 2 && dz == 6 && Math.abs(dx) <= 1) {
                        setInChunk(chunk, minX, minZ, hx + dx, FLOOR_Y + dy, hz + dz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        setInChunk(chunk, minX, minZ, hx, FLOOR_Y + 7, hz - 8, Blocks.TORCH.defaultBlockState());
        // Two oak trees flanking the little house
        for (int tz : new int[]{24, 40}) {
            for (int dy = 1; dy <= 4; dy++) {
                setInChunk(chunk, minX, minZ, bx + 20, FLOOR_Y + dy, bz + tz, log);
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    setInChunk(chunk, minX, minZ, bx + 20 + dx, FLOOR_Y + 5, bz + tz + dz, leaves);
                }
            }
        }
    }

    // image-47: staircase hall, brick-block walls, red carpet and fence balustrades
    private static void placeStairHall(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState bricks = Blocks.BRICKS.defaultBlockState();

        for (int x = 12; x <= 52; x++) {
            for (int z = 12; z <= 52; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks);
            }
        }
        // Brick column frames along the room sides
        for (int x = 14; x <= 50; x += 6) {
            for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 13, bricks);
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 51, bricks);
            }
        }
        // Carpet tile border, then the red carpet runner down the middle
        for (int x = 14; x <= 50; x++) {
            for (int z = 26; z <= 38; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                        ModBlocks.HOUSE_CARPET_TILE.get().defaultBlockState());
            }
        }
        for (int x = 16; x <= 48; x++) {
            for (int z = 30; z <= 34; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, Blocks.RED_WOOL.defaultBlockState());
            }
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 29, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 35, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        // Grand staircase climbing toward the back wall with plank treads and brick risers
        for (int step = 0; step < 8; step++) {
            int sx = bx + 24 + step;
            for (int h = 1; h <= step + 1; h++) {
                for (int z = 38; z <= 46; z++) {
                    setInChunk(chunk, minX, minZ, sx, FLOOR_Y + h, bz + z,
                            (h == step + 1) ? planks : bricks);
                }
            }
        }
        // Landing balcony with fence balustrade
        for (int x = 32; x <= 46; x++) {
            for (int z = 38; z <= 46; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 8, bz + z, planks);
                if (z == 38) {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 9, bz + z, Blocks.OAK_FENCE.defaultBlockState());
                }
            }
        }
        setInChunk(chunk, minX, minZ, bx + 18, FLOOR_Y + 4, bz + 30, Blocks.TORCH.defaultBlockState());
        setInChunk(chunk, minX, minZ, bx + 46, FLOOR_Y + 4, bz + 34, Blocks.TORCH.defaultBlockState());
    }

    // image-49: stone corridor of spruce doors, torches and yellow name-plates
    private static void placeDoorCorridor(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();

        for (int x = 12; x <= 52; x++) {
            for (int z = 24; z <= 40; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks);
                for (int dy = 1; dy <= 5; dy++) {
                    boolean wallZ = (z == 24 || z == 40);
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z,
                            wallZ ? stone : Blocks.AIR.defaultBlockState());
                }
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 6, bz + z, stone);
            }
        }
        // Spruce doors along both walls with a torch and a yellow accent above each
        for (int x = 16; x <= 48; x += 8) {
            placeDoor(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 24, Direction.NORTH);
            placeDoor(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 40, Direction.SOUTH);
            setInChunk(chunk, minX, minZ, bx + x + 2, FLOOR_Y + 3, bz + 25, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x + 2, FLOOR_Y + 3, bz + 39, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 25,
                    ModBlocks.HOUSE_WALLPAPER.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + 39,
                    ModBlocks.HOUSE_WALLPAPER.get().defaultBlockState());
            // name plates nailed beside each door
            setInChunk(chunk, minX, minZ, bx + x - 1, FLOOR_Y + 3, bz + 24, Blocks.BIRCH_SIGN.defaultBlockState()
                    .setValue(StandingSignBlock.ROTATION, 8));
            setInChunk(chunk, minX, minZ, bx + x - 1, FLOOR_Y + 3, bz + 40, Blocks.BIRCH_SIGN.defaultBlockState()
                    .setValue(StandingSignBlock.ROTATION, 0));
        }
    }

    private static void placeDoor(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, Direction facing) {
        // our own frame trim around the doorway
        for (int dy = 0; dy <= 2; dy++) {
            setInChunk(chunk, minX, minZ, wx - 1, wy + dy, wz, ModBlocks.HOUSE_DOORFRAME.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, wx + 1, wy + dy, wz, ModBlocks.HOUSE_DOORFRAME.get().defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, wx, wy + 2, wz, ModBlocks.HOUSE_DOORFRAME.get().defaultBlockState());
        BlockState lower = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState upper = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
        setInChunk(chunk, minX, minZ, wx, wy, wz, lower);
        setInChunk(chunk, minX, minZ, wx, wy + 1, wz, upper);
    }

    // Jungle-temple style lever niche; the levers and lamps themselves are placed at runtime
    private static void placePuzzleRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState mossy = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();

        for (int x = 12; x <= 52; x++) {
            for (int z = 12; z <= 52; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, planks);
                for (int dy = 1; dy <= ROOM_HEIGHT; dy++) {
                    boolean border = (x == 12 || x == 52 || z == 12 || z == 52);
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z,
                            border ? (dy % 3 == 0 ? mossy : stone) : Blocks.AIR.defaultBlockState());
                }
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + ROOM_HEIGHT + 1, bz + z, ceiling());
            }
        }
        // Glyph tiles inlaid in the floor around the dais
        for (int x = 20; x <= 44; x++) {
            for (int z = 20; z <= 44; z++) {
                if ((x + z) % 9 == 0 || Math.abs(x - 32) == Math.abs(z - 32)) {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z,
                            ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState());
                }
            }
        }
        // Raised stone dais with three lever sockets
        for (int x = 28; x <= 36; x++) {
            for (int z = 40; z <= 46; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, stone);
            }
        }
        for (int x = 29; x <= 35; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 45, mossy);
        }
        // Stone lamps hang from the ceiling of the puzzle room (unlit until solved)
        for (int x = 20; x <= 44; x += 8) {
            for (int z = 20; z <= 44; z += 8) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + ROOM_HEIGHT, bz + z,
                        ModBlocks.HOUSE_LAMP.get().defaultBlockState());
            }
        }
    }

    // Sealed exit chamber: indestructible walls, a lamp-lit walkway and the iron gate
    private static void placeExitRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState bedrock = ModBlocks.HOUSE_SEALED_WALL.get().defaultBlockState();
        for (int x = ROOM_MIN; x <= ROOM_MAX; x++) {
            for (int z = ROOM_MIN; z <= ROOM_MAX; z++) {
                int wx = bx + x;
                int wz = bz + z;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, Blocks.POLISHED_ANDESITE.defaultBlockState());
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y - 1, wz, bedrock);
                boolean border = (x == ROOM_MIN || x == ROOM_MAX || z == ROOM_MIN || z == ROOM_MAX);
                for (int dy = 1; dy <= ROOM_HEIGHT + 1; dy++) {
                    if (border) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, bedrock);
                    } else if (dy == ROOM_HEIGHT + 1) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, bedrock);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // A glowing frame band around the chamber made of our sealed blocks
        for (int x = ROOM_MIN; x <= ROOM_MAX; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + ROOM_MIN,
                    ModBlocks.HOUSE_SEALED_WALL.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + ROOM_MAX,
                    ModBlocks.HOUSE_SEALED_WALL.get().defaultBlockState());
        }
        // Doorway stub in the west wall so the corridor still connects into the chamber
        for (int dy = 1; dy <= 3; dy++) {
            for (int z = 30; z <= 34; z++) {
                setInChunk(chunk, minX, minZ, bx + ROOM_MIN, FLOOR_Y + dy, bz + z, Blocks.AIR.defaultBlockState());
            }
        }
        // Lamp-lit walkway toward the gate
        for (int x = 40; x <= GATE_X - bx; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + 32, Blocks.SMOOTH_STONE.defaultBlockState());
        }
        for (int x = 44; x <= 50; x += 4) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 30, ModBlocks.HOUSE_LAMP.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 34, ModBlocks.HOUSE_LAMP.get().defaultBlockState());
        }
    }

    /** Long descending tunnel from the Voidcraft void down to the door-portal of the house. */
    private static void placeEntranceShaft(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int topX = SHAFT_X - bx;
        int topZ = SHAFT_Z - bz;

        // Start platform at the top of the shaft
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                setInChunk(chunk, minX, minZ, bx + topX + dx, SHAFT_TOP_Y - 1, bz + topZ + dz, cobble);
                for (int dy = 0; dy <= 3; dy++) {
                    setInChunk(chunk, minX, minZ, bx + topX + dx, SHAFT_TOP_Y + dy, bz + topZ + dz, air);
                }
            }
        }
        // Straight stair-tunnel descending 30 blocks toward -Z
        for (int step = 0; step < 30; step++) {
            int wy = SHAFT_TOP_Y - 1 - step;
            int wz = topZ - step;
            for (int dx = -2; dx <= 2; dx++) {
                int wx = bx + topX + dx;
                int absZ = bz + wz;
                setInChunk(chunk, minX, minZ, wx, wy, absZ, (step % 2 == 0) ? stone : cobble);
                for (int dy = 1; dy <= 3; dy++) {
                    boolean side = (Math.abs(dx) == 2);
                    setInChunk(chunk, minX, minZ, wx, wy + dy, absZ, side ? stone : air);
                }
                setInChunk(chunk, minX, minZ, wx, wy + 4, absZ, stone);
            }
            if (step % 6 == 0) {
                setInChunk(chunk, minX, minZ, bx + topX + 1, wy + 3, bz + wz, Blocks.TORCH.defaultBlockState());
            }
        }
        // Chamber at the bottom with the door-portal
        int endZ = topZ - 30;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 2; dz++) {
                int wx = bx + topX + dx;
                int wz = bz + endZ + dz;
                setInChunk(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y, wz, stone);
                for (int dy = 1; dy <= 5; dy++) {
                    boolean border = (Math.abs(dx) == 4 || dz == -4 || dz == 2);
                    setInChunk(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y + dy, wz,
                            border ? stone : air);
                }
                setInChunk(chunk, minX, minZ, wx, SHAFT_BOTTOM_Y + 6, wz, stone);
            }
        }
        // Glyph pillars flanking the way down
        for (int step = 0; step < 30; step += 5) {
            int wy = SHAFT_TOP_Y - 1 - step;
            int wz = topZ - step;
            setInChunk(chunk, minX, minZ, bx + topX - 2, wy + 1, bz + wz,
                    ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + topX + 2, wy + 1, bz + wz,
                    ModBlocks.HOUSE_PUZZLE_BLOCK.get().defaultBlockState());
        }
        // A Minecraft door turned into a rift: stone-brick frame around the portal blocks
        int doorZ = endZ - 4;
        setInChunk(chunk, minX, minZ, bx + topX - 1, SHAFT_BOTTOM_Y + 1, bz + doorZ, stone);
        setInChunk(chunk, minX, minZ, bx + topX - 1, SHAFT_BOTTOM_Y + 2, bz + doorZ, stone);
        setInChunk(chunk, minX, minZ, bx + topX + 1, SHAFT_BOTTOM_Y + 1, bz + doorZ, stone);
        setInChunk(chunk, minX, minZ, bx + topX + 1, SHAFT_BOTTOM_Y + 2, bz + doorZ, stone);
        setInChunk(chunk, minX, minZ, bx + topX, SHAFT_BOTTOM_Y + 3, bz + doorZ, stone);
        setInChunk(chunk, minX, minZ, bx + topX, SHAFT_BOTTOM_Y + 1, bz + doorZ,
                ModBlocks.HOUSE_PORTAL.get().defaultBlockState());
        setInChunk(chunk, minX, minZ, bx + topX, SHAFT_BOTTOM_Y + 2, bz + doorZ,
                ModBlocks.HOUSE_PORTAL.get().defaultBlockState());
        for (int dy = 1; dy <= 4; dy++) {
            setInChunk(chunk, minX, minZ, bx + topX - 2, SHAFT_BOTTOM_Y + dy, bz + endZ - 1, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + topX + 2, SHAFT_BOTTOM_Y + dy, bz + endZ - 1, Blocks.TORCH.defaultBlockState());
        }
    }

    /** Re-opens the two cross corridors through whatever a room built over them. */
    private static void carveCorridorPassages(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int i = 0; i <= SECTOR_SIZE; i++) {
            for (int w = 30; w <= 34; w++) {
                for (int dy = 1; dy <= 3; dy++) {
                    setInChunk(chunk, minX, minZ, bx + i, FLOOR_Y + dy, bz + w, air);
                    setInChunk(chunk, minX, minZ, bx + w, FLOOR_Y + dy, bz + i, air);
                }
            }
        }
    }

    private static void setInChunk(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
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
            states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: The House");
    }
}
