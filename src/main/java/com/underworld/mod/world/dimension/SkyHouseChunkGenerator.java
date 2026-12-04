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
 * The Sky House - the liminal apartment of the reference pictures.
 *
 * <p>The references (image-56, image-57, image-58) show one thing very clearly: it is an
 * <em>apartment</em>, not a cave. Cream painted walls, deep blue blotchy carpet, a low suspended
 * ceiling of white tiles with lit panels, white doors that lead nowhere, framed pictures of sky
 * bolted to the walls where a window should be, and - in image-58 - whole sections where the
 * ceiling is simply missing and you are looking up at real clouds.
 *
 * <p>So the layout here is a corridor system rather than a straight tube:
 * <ul>
 *   <li>a main corridor running north, seven blocks wide, carpeted, 3 blocks high;</li>
 *   <li>a cross corridor every {@link #CROSS_PERIOD} blocks, running far east and west and
 *       ending in a wall with a sky picture in it;</li>
 *   <li>white doors along the walls, half of them set into nothing;</li>
 *   <li>every so often the ceiling is open to the sky for a stretch - the "hole" of image-58.</li>
 * </ul>
 *
 * <p>There is still no exit block: smash a sky panel, or step off the carpet into open air, and
 * the sky outside returns you to Sky City.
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
    /** The ceiling is open to the sky from wz here to there of every open-ceiling period. */
    public static final int SKY_CEILING_PERIOD = 96;
    public static final int SKY_CEILING_LENGTH = 18;
    /** Frames of sky picture and doors on the corridor walls. */
    public static final int WALL_ITEM_PERIOD = 12;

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

    /** Is the ceiling missing here - the open-sky stretch of image-58? */
    public static boolean isOpenSky(int wx, int wz) {
        if (!isFloor(wx, wz)) {
            return false;
        }
        // the spawn room keeps its ceiling; the first hole opens 24 blocks up the corridor
        int m = Math.floorMod(wz - SPAWN_Z - 24, SKY_CEILING_PERIOD);
        return m >= 0 && m < SKY_CEILING_LENGTH;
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
        BlockState wall = ModBlocks.SKY_HOUSE_WALL.get().defaultBlockState();
        BlockState carpet = ModBlocks.SKY_HOUSE_CARPET.get().defaultBlockState();
        BlockState ceiling = ModBlocks.SKY_HOUSE_CEILING.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                boolean floor = isFloor(wx, wz);
                boolean openSky = isOpenSky(wx, wz);

                for (int y = FLOOR_Y - 1; y <= CEILING_Y; y++) {
                    pos.set(lx, y, lz);
                    if (y == FLOOR_Y - 1) {
                        chunk.setBlockState(pos, floor ? wall : air, false);
                    } else if (y == FLOOR_Y) {
                        chunk.setBlockState(pos, floor ? carpet : air, false);
                    } else if (y == CEILING_Y) {
                        chunk.setBlockState(pos, (floor && !openSky) ? ceiling : air, false);
                    } else if (floor) {
                        // a wall wherever the carpet stops: that is what makes the corridors
                        boolean edge = !isFloor(wx - 1, wz) || !isFloor(wx + 1, wz)
                                || !isFloor(wx, wz - 1) || !isFloor(wx, wz + 1);
                        chunk.setBlockState(pos, edge ? wall : air, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
                for (int y = 0; y < FLOOR_Y - 1; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, air, false);
                }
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
            if (!isFloor(SPAWN_X - CORRIDOR_HALF_WIDTH, wz) && !inCrossCorridor(wz)) {
                continue;
            }
            int westX = SPAWN_X - CORRIDOR_HALF_WIDTH - 1;
            int eastX = SPAWN_X + CORRIDOR_HALF_WIDTH + 1;
            boolean westIsWall = !isFloor(SPAWN_X - CORRIDOR_HALF_WIDTH - 1, wz);
            boolean eastIsWall = !isFloor(SPAWN_X + CORRIDOR_HALF_WIDTH + 1, wz);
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

        // --- a rare broken pane: the sky behind it is not a picture at all
        RandomSource rng = RandomSource.create(level.getSeed()
                ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L + chunk.getPos().z * 0x2545F4914F6CDD1DL));
        if (rng.nextInt(9) == 0) {
            int wz = minZ + rng.nextInt(16);
            if (isFloor(SPAWN_X, wz)) {
                setInChunk(chunk, minX, minZ, SPAWN_X - CORRIDOR_HALF_WIDTH - 1, FLOOR_Y + 2, wz,
                        Blocks.AIR.defaultBlockState());
            }
        }

        // --- the odd chair, so the apartment is lived in rather than empty
        if (rng.nextInt(6) == 0) {
            int wz = minZ + rng.nextInt(16);
            int wx = rng.nextBoolean() ? SPAWN_X - CORRIDOR_HALF_WIDTH : SPAWN_X + CORRIDOR_HALF_WIDTH;
            if (isFloor(wx, wz)) {
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, Blocks.BIRCH_PLANKS.defaultBlockState());
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 1, wz,
                        Blocks.BIRCH_STAIRS.defaultBlockState().setValue(
                                net.minecraft.world.level.block.StairBlock.FACING, Direction.NORTH));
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
        return isFloor(x, z) ? CEILING_Y + 1 : FLOOR_Y;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        boolean floor = isFloor(x, z);
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (!floor) {
                states[i] = Blocks.AIR.defaultBlockState();
            } else if (y == FLOOR_Y - 1) {
                states[i] = ModBlocks.SKY_HOUSE_WALL.get().defaultBlockState();
            } else if (y == FLOOR_Y) {
                states[i] = ModBlocks.SKY_HOUSE_CARPET.get().defaultBlockState();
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
        info.add("corridor: " + (inMainCorridor(pos.getX()) ? "main"
                : (isFloor(pos.getX(), pos.getZ()) ? "cross" : "wall")));
        info.add("ceiling: " + (isOpenSky(pos.getX(), pos.getZ()) ? "open sky"
                : (isFloor(pos.getX(), pos.getZ()) ? "tiled" : "-")));
        double sky = 1.0D - Mth.clamp(1.0D - Math.abs(pos.getY() - (FLOOR_Y + 1.5D)) / 2.0D, 0.0D, 1.0D);
        info.add("sky: " + (int) (sky * 100) + "%");
    }
}
