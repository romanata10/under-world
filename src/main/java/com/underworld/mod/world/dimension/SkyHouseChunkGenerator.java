package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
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
 * The Sky House - the endless empty apartment of the reference pictures.
 *
 * <p>Three references, and they are <em>two different wings of the same flat</em>:
 *
 * <ul>
 *   <li><b>image-4</b> is the brick wing: dark crimson glazed brick on both sides, a mustard
 *       brown carpet, a white pressed-tin ceiling with a rosette in every tile, and a doorway
 *       standing open at the far end.</li>
 *   <li><b>image-56 / image-57 / image-58</b> are the painted wing: cream walls, deep blue
 *       blotchy carpet, white ceiling tiles with fluorescent panels, white doors that open onto
 *       nothing, framed pictures of cloud where a window should be, and - in image-57 - a
 *       staircase climbing to a hole torn in the ceiling with raw sky behind it.</li>
 * </ul>
 *
 * <p>So the generator makes <b>both</b> wings and alternates between them along Z: every
 * {@link #WING_PERIOD} blocks the walls change from brick to cream and back, but the corridor,
 * the doors, the sky pictures and the climbable stairs stay the same. The brick wing also has a
 * blocked doorway at the end of every stretch, exactly like image-4.
 *
 * <p>There is still no exit block: climb the staircase and step through the hole in the roof,
 * or drop off the edge, and the sky outside returns you to Sky City.
 */
public class SkyHouseChunkGenerator extends ChunkGenerator {
    public static final Codec<SkyHouseChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, SkyHouseChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** Half-width of a corridor: seven blocks across. */
    public static final int CORRIDOR_HALF_WIDTH = 3;
    public static final int FLOOR_Y = 64;
    /** Ceiling three blocks up: the reference corridor is low and flat. */
    public static final int CEILING_Y = FLOOR_Y + 3;
    /** A cross corridor every this many blocks, reaching this far each way. */
    public static final int CROSS_PERIOD = 56;
    public static final int CROSS_REACH = 26;
    /**
     * The ceiling is open to the sky from wz here to there of every open-ceiling period.
     *
     * <p>The period is two wings (2 x {@link #WING_PERIOD}), so a hole never straddles the seam
     * between the brick wing and the painted wing - half a hole in each corridor looked wrong.
     */
    public static final int SKY_CEILING_PERIOD = 128;
    public static final int SKY_CEILING_LENGTH = 24;
    /** The open-ceiling stretch starts where the roof staircase starts. */
    public static final int SKY_CEILING_OFFSET = 92;
    /** Frames of sky picture and doors on the corridor walls. */
    public static final int WALL_ITEM_PERIOD = 12;
    /** Length of one wing before the decoration changes from brick to cream and back. */
    public static final int WING_PERIOD = 64;
    /**
     * Where the roof staircase of image-57 is: straight up the middle of the corridor, inside the
     * open-ceiling stretch so it climbs into real sky.
     *
     * <p>Ten treads of half a block each: slabs and full blocks alternating, so every step is a
     * 0.5 rise and the climb is walkable - a run of full blocks one above the other has to be
     * jumped, and a staircase you have to jump up is not a staircase.
     */
    public static final int STAIRS_PERIOD = SKY_CEILING_PERIOD;
    public static final int STAIRS_OFFSET = SKY_CEILING_OFFSET + 2;
    public static final int STAIRS_STEPS = 10;

    public SkyHouseChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Is this column part of the main corridor? */
    public static boolean inMainCorridor(int wx) {
        return Math.abs(wx - SPAWN_X) <= CORRIDOR_HALF_WIDTH;
    }

    /** Is this column part of a cross corridor? */
    public static boolean inCrossCorridor(int wz) {
        return Math.floorMod(wz - SPAWN_Z, CROSS_PERIOD) <= 2 * CORRIDOR_HALF_WIDTH;
    }

    /** Distance from the main corridor axis allowed inside a cross corridor. */
    private static boolean withinCrossReach(int wx) {
        return Math.abs(wx - SPAWN_X) <= CROSS_REACH;
    }

    public static boolean isFloor(int wx, int wz) {
        return inMainCorridor(wx) || (inCrossCorridor(wz) && withinCrossReach(wx));
    }

    /**
     * Which wing a column belongs to: {@code true} for the brick wing of image-4, {@code false}
     * for the cream-and-blue wing of image-56.
     */
    public static boolean isBrickWing(int wz) {
        return Math.floorMod(wz - SPAWN_Z, 2 * WING_PERIOD) < WING_PERIOD;
    }

    /** Is the ceiling missing here - the open-sky stretch of image-58? */
    public static boolean isOpenSky(int wx, int wz) {
        if (!isFloor(wx, wz)) {
            return false;
        }
        // the spawn room keeps its ceiling; the first hole opens later up the corridor
        int m = Math.floorMod(wz - SPAWN_Z - SKY_CEILING_OFFSET, SKY_CEILING_PERIOD);
        return m >= 0 && m < SKY_CEILING_LENGTH;
    }

    /**
     * Has the roof staircase been cut here? It is a narrow run of blocks straight up the main
     * corridor every {@link #STAIRS_PERIOD} blocks, ending in a hole in the ceiling.
     */
    public static boolean isRoofStairs(int wx, int wz) {
        if (!inMainCorridor(wx)) {
            return false;
        }
        int m = Math.floorMod(wz - SPAWN_Z - STAIRS_OFFSET, STAIRS_PERIOD);
        return m >= 0 && m <= STAIRS_STEPS;
    }

    /** Y of the stair block at this column, or -1 when there is no staircase here. */
    public static int roofStairY(int wx, int wz) {
        if (!isRoofStairs(wx, wz)) {
            return -1;
        }
        int m = Math.floorMod(wz - SPAWN_Z - STAIRS_OFFSET, STAIRS_PERIOD);
        // one full block of height for every two treads: half a block per step, starting one
        // block above the corridor floor so the first tread is a comfortable 0.5 step up
        return FLOOR_Y + 1 + m / 2;
    }

    /** Is tread {@code m} a full block rather than a slab? Alternating them keeps steps at 0.5. */
    public static boolean stairTreadIsFull(int wz) {
        int m = Math.floorMod(wz - SPAWN_Z - STAIRS_OFFSET, STAIRS_PERIOD);
        return (m & 1) == 1;
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random,
                             ChunkAccess chunk) {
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

        BlockState brick = ModBlocks.SKY_HOUSE_BRICK.get().defaultBlockState();
        BlockState cream = ModBlocks.SKY_HOUSE_WALL.get().defaultBlockState();
        BlockState blueCarpet = ModBlocks.SKY_HOUSE_CARPET.get().defaultBlockState();
        BlockState goldCarpet = ModBlocks.SKY_HOUSE_CARPET_GOLD.get().defaultBlockState();
        BlockState ceiling = ModBlocks.SKY_HOUSE_CEILING.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                boolean floor = isFloor(wx, wz);
                boolean openSky = isOpenSky(wx, wz);
                boolean brickHere = isBrickWing(wz);
                BlockState wall = brickHere ? brick : cream;
                BlockState carpet = brickHere ? goldCarpet : blueCarpet;
                // a wall wherever the carpet stops: that is what makes the corridors
                boolean edge = floor && (!isFloor(wx - 1, wz) || !isFloor(wx + 1, wz)
                        || !isFloor(wx, wz - 1) || !isFloor(wx, wz + 1));

                for (int y = FLOOR_Y - 1; y <= CEILING_Y; y++) {
                    pos.set(lx, y, lz);
                    if (!floor) {
                        chunk.setBlockState(pos, air, false);
                    } else if (y == FLOOR_Y - 1) {
                        chunk.setBlockState(pos, wall, false);
                    } else if (y == FLOOR_Y) {
                        chunk.setBlockState(pos, carpet, false);
                    } else if (y == CEILING_Y) {
                        chunk.setBlockState(pos, openSky ? air : ceiling, false);
                    } else if (edge) {
                        chunk.setBlockState(pos, wall, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
                // the ceiling above the open stretch is torn away entirely, so the sky is real
                for (int y = CEILING_Y + 1; y < 256; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, air, false);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockState window = ModBlocks.SKY_HOUSE_WINDOW.get().defaultBlockState();
        BlockState frame = ModBlocks.SKY_HOUSE_FRAME.get().defaultBlockState();
        BlockState brick = ModBlocks.SKY_HOUSE_BRICK.get().defaultBlockState();

        // --- fluorescent panels in the ceiling, every 7 blocks along every corridor
        for (int wz = minZ - Math.floorMod(minZ - SPAWN_Z, 7); wz < minZ + 16; wz += 7) {
            for (int d = -1; d <= 1; d++) {
                int wx = SPAWN_X + d;
                if (!isFloor(wx, wz)) {
                    continue;
                }
                for (int dz = 0; dz <= 1; dz++) {
                    if (isOpenSky(wx, wz + dz) || !isFloor(wx, wz + dz)) {
                        continue;
                    }
                    setInChunk(chunk, minX, minZ, wx, CEILING_Y - 1, wz + dz,
                            ModBlocks.SKY_HOUSE_LIGHT.get().defaultBlockState());
                }
            }
        }

        // --- the two long walls of the main corridor
        for (int wz = minZ - Math.floorMod(minZ - SPAWN_Z, WALL_ITEM_PERIOD); wz < minZ + 16; wz += WALL_ITEM_PERIOD) {
            int westX = SPAWN_X - CORRIDOR_HALF_WIDTH - 1;
            int eastX = SPAWN_X + CORRIDOR_HALF_WIDTH + 1;
            boolean westIsWall = !isFloor(westX, wz);
            boolean eastIsWall = !isFloor(eastX, wz);
            if (!westIsWall && !eastIsWall) {
                continue;
            }
            if (westIsWall) {
                // a framed picture of sky on the wall: two blocks tall, five wide, white frame
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = 1; dy <= 2; dy++) {
                        boolean edgeZ = Math.abs(dz) == 2;
                        setInChunk(chunk, minX, minZ, westX, FLOOR_Y + dy, wz + dz,
                                edgeZ ? frame : window);
                    }
                }
            }
            if (eastIsWall) {
                // a white door, set into the wall, that opens onto nothing
                int doorZ = wz + 2;
                BlockState lower = Blocks.BIRCH_DOOR.defaultBlockState()
                        .setValue(DoorBlock.FACING, Direction.WEST)
                        .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
                BlockState upper = lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
                setInChunk(chunk, minX, minZ, eastX, FLOOR_Y + 1, doorZ, lower);
                setInChunk(chunk, minX, minZ, eastX, FLOOR_Y + 2, doorZ, upper);
            }
        }

        // --- image-4: a bricked-up doorway at the end of every brick stretch
        for (int wz = minZ - 8; wz < minZ + 24; wz++) {
            if (!isBrickWing(wz) || isBrickWing(wz + 1) || !isFloor(SPAWN_X, wz) || !isFloor(SPAWN_X, wz + 1)) {
                continue;
            }
            // never wall off a crossroads: the cross corridor has to stay walkable
            if (inCrossCorridor(wz) || inCrossCorridor(wz + 1)) {
                continue;
            }
            // close the corridor with a brick wall and cut a doorway-shaped recess into it
            for (int dx = -CORRIDOR_HALF_WIDTH - 1; dx <= CORRIDOR_HALF_WIDTH + 1; dx++) {
                for (int dy = 1; dy <= 2; dy++) {
                    boolean doorway = Math.abs(dx) <= 1;
                    setInChunk(chunk, minX, minZ, SPAWN_X + dx, FLOOR_Y + dy, wz,
                            doorway ? Blocks.AIR.defaultBlockState() : brick);
                }
                setInChunk(chunk, minX, minZ, SPAWN_X + dx, FLOOR_Y + 3, wz, brick);
            }
        }

        // --- the far end of every cross corridor: a wall of sky picture, floor to ceiling
        int crossStart = minZ - Math.floorMod(minZ - SPAWN_Z, CROSS_PERIOD);
        if (crossStart >= minZ - 3 && crossStart < minZ + 16) {
            for (int side : new int[]{-1, 1}) {
                int endX = SPAWN_X + side * (CROSS_REACH + 1);
                for (int dz = 0; dz <= 2 * CORRIDOR_HALF_WIDTH; dz++) {
                    for (int dy = 1; dy <= 2; dy++) {
                        setInChunk(chunk, minX, minZ, endX, FLOOR_Y + dy, crossStart + dz, window);
                    }
                }
            }
        }

        // --- image-57: the staircase up to the hole in the roof
        for (int wz = minZ; wz < minZ + 16; wz++) {
            if (!isRoofStairs(SPAWN_X, wz)) {
                continue;
            }
            int stairY = roofStairY(SPAWN_X, wz);
            boolean full = stairTreadIsFull(wz);
            for (int dx = -1; dx <= 1; dx++) {
                setInChunk(chunk, minX, minZ, SPAWN_X + dx, stairY, wz,
                        full ? Blocks.OAK_PLANKS.defaultBlockState()
                                : Blocks.OAK_SLAB.defaultBlockState());
                // keep the tread clear, and prop the slabs up so nothing floats
                setInChunk(chunk, minX, minZ, SPAWN_X + dx, stairY + 1, wz,
                        Blocks.AIR.defaultBlockState());
                if (!full) {
                    for (int y = FLOOR_Y + 1; y < stairY; y++) {
                        setInChunk(chunk, minX, minZ, SPAWN_X + dx, y, wz,
                                Blocks.OAK_PLANKS.defaultBlockState());
                    }
                }
            }
            // pull the ceiling away above the climb, so it really does go into the sky
            for (int y = CEILING_Y; y <= stairY + 2; y++) {
                for (int dx = -1; dx <= 1; dx++) {
                    setInChunk(chunk, minX, minZ, SPAWN_X + dx, y, wz,
                            Blocks.AIR.defaultBlockState());
                }
            }
        }

        // --- the top of the staircase: a framed window standing in the hole in the roof.
        // Break the pane and step through it and the sky outside hands you back to Sky City -
        // the exit described for this dimension, made visible instead of being a fall.
        for (int wz = minZ; wz < minZ + 16; wz++) {
            int m = Math.floorMod(wz - SPAWN_Z - STAIRS_OFFSET, STAIRS_PERIOD);
            if (m != STAIRS_STEPS + 1) {
                continue;
            }
            int topY = FLOOR_Y + 1 + STAIRS_STEPS / 2;
            for (int dy = 0; dy <= 2; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    boolean rim = dy == 2 || Math.abs(dx) == 1;
                    setInChunk(chunk, minX, minZ, SPAWN_X + dx, topY + dy, wz,
                            rim ? frame : Blocks.GLASS.defaultBlockState());
                }
            }
        }
    }

    private static void setInChunk(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
        int lx = wx - minX;
        int lz = wz - minZ;
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16 && wy >= 0 && wy < 256) {
            chunk.setBlockState(new BlockPos(lx, wy, lz), state, false);
        }
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        if (roofStairY(x, z) >= 0) {
            return roofStairY(x, z) + 1;
        }
        return isFloor(x, z) ? CEILING_Y + 1 : FLOOR_Y;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        boolean floor = isFloor(x, z);
        int stairY = roofStairY(x, z);
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (!floor) {
                states[i] = Blocks.AIR.defaultBlockState();
            } else if (y == FLOOR_Y - 1) {
                states[i] = isBrickWing(z)
                        ? ModBlocks.SKY_HOUSE_BRICK.get().defaultBlockState()
                        : ModBlocks.SKY_HOUSE_WALL.get().defaultBlockState();
            } else if (y == FLOOR_Y) {
                states[i] = isBrickWing(z)
                        ? ModBlocks.SKY_HOUSE_CARPET_GOLD.get().defaultBlockState()
                        : ModBlocks.SKY_HOUSE_CARPET.get().defaultBlockState();
            } else if (stairY >= 0 && y == stairY) {
                states[i] = stairTreadIsFull(z) ? Blocks.OAK_PLANKS.defaultBlockState()
                        : Blocks.OAK_SLAB.defaultBlockState();
            } else if (stairY >= 0 && y > stairY) {
                states[i] = Blocks.AIR.defaultBlockState();
            } else if (y == CEILING_Y && !isOpenSky(x, z)) {
                states[i] = ModBlocks.SKY_HOUSE_CEILING.get().defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Sky House");
        info.add("wing: " + (isBrickWing(pos.getZ()) ? "brick (image-4)" : "painted (image-56)"));
        info.add("corridor: " + (inMainCorridor(pos.getX()) ? "main"
                : (isFloor(pos.getX(), pos.getZ()) ? "cross" : "wall")));
        info.add("ceiling: " + (isOpenSky(pos.getX(), pos.getZ()) ? "open sky"
                : (isFloor(pos.getX(), pos.getZ()) ? "tiled" : "-")));
        info.add("roof stairs: " + (isRoofStairs(pos.getX(), pos.getZ()) ? "here" : "-"));
        double sky = 1.0D - Mth.clamp(1.0D - Math.abs(pos.getY() - (FLOOR_Y + 1.5D)) / 2.0D, 0.0D, 1.0D);
        info.add("sky: " + (int) (sky * 100) + "%");
    }
}
