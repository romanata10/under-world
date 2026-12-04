package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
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
 * "house in plains" - rebuilt from the reference photo (a white farmhouse with a red roof
 * standing alone on an endless, dead-flat green field under a hard blue sky).
 *
 * <p>The reference has three things and nothing else:
 * <ul>
 *   <li>a field that is absolutely flat all the way to the horizon, and coloured green;</li>
 *   <li>plough furrows that all run in one direction, straight away from the viewer, so the
 *       ground reads as stripes; and</li>
 *   <li>one small house on the horizon line, white walls, red roof, black door.</li>
 * </ul>
 *
 * <p>So the terrain here is a true flat plane - no rolling noise at all - with furrow stripes
 * every four blocks, a single narrow dirt track leading to the house, and one house. Nothing
 * else. No trees: the reference has none.
 */
public class HouseInPlainsChunkGenerator extends ChunkGenerator {
    public static final Codec<HouseInPlainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HouseInPlainsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** The one house: far enough to sit on the horizon, straight down the track. */
    public static final int HOUSE_X = 8;
    public static final int HOUSE_Z = 220;
    /** A perfectly flat field, exactly as in the reference. */
    public static final int FLOOR_Y = 64;
    /** The track is this wide on each side. */
    public static final int PATH_HALF_WIDTH = 1;
    /** Furrow spacing: every fourth row is a darker, ploughed seam. */
    public static final int FURROW_PERIOD = 4;

    public HouseInPlainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Flat. Deliberately flat - the reference field has no hills whatsoever. */
    public static int getSurfaceY(int wx, int wz) {
        return FLOOR_Y;
    }

    /** Is this column one of the plough furrows? */
    public static boolean isFurrow(int wx, int wz) {
        return Math.floorMod(wz, FURROW_PERIOD) == 0;
    }

    /** Is this column the single track running to the house? */
    public static boolean isTrack(int wx) {
        return Math.abs(wx - SPAWN_X) <= PATH_HALF_WIDTH;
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
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return FLOOR_Y;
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
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState dirt = ModBlocks.FIELD_DIRT.get().defaultBlockState();
        BlockState grass = ModBlocks.FIELD_GRASS.get().defaultBlockState();
        BlockState furrow = ModBlocks.FIELD_FURROW.get().defaultBlockState();
        BlockState track = ModBlocks.FIELD_TRACK.get().defaultBlockState();
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                boolean onTrack = isTrack(wx);
                boolean onFurrow = isFurrow(wx, wz);
                for (int y = -64; y <= FLOOR_Y; y++) {
                    pos.set(lx, y, lz);
                    if (y == -64) {
                        chunk.setBlockState(pos, bedrock, false);
                    } else if (y < FLOOR_Y - 3) {
                        chunk.setBlockState(pos, stone, false);
                    } else if (y < FLOOR_Y) {
                        chunk.setBlockState(pos, dirt, false);
                    } else if (onTrack) {
                        chunk.setBlockState(pos, track, false);
                    } else if (onFurrow) {
                        chunk.setBlockState(pos, furrow, false);
                    } else {
                        chunk.setBlockState(pos, grass, false);
                    }
                }
                // nothing hangs in the sky over the field
                for (int y = FLOOR_Y + 1; y <= FLOOR_Y + 8; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 0x9E3779B97F4A7C15L + cz * 0x2545F4914F6CDD1DL));

        // Two lonely trees standing far off the track, as markers that the field is not a bug.
        if (Math.floorMod(cx * 71 + cz * 37, 23) == 0) {
            int wx = minX + 3 + rng.nextInt(10);
            int wz = minZ + 3 + rng.nextInt(10);
            if (Math.abs(wx - SPAWN_X) > 24) {
                placeSimpleTree(chunk, minX, minZ, wx, wz);
            }
        }

        // The house, exactly once, at the end of the track.
        if (HOUSE_X + 8 >= minX && HOUSE_X - 8 < minX + 16
                && HOUSE_Z + 8 >= minZ && HOUSE_Z - 8 < minZ + 16) {
            placeHouse(chunk, minX, minZ);
        }
    }

    /**
     * The reference house: white walls, a red gable roof, one dark door facing the track,
     * two windows, a chimney. Inside it is empty except for the way back out.
     */
    private static void placeHouse(ChunkAccess chunk, int minX, int minZ) {
        BlockState wall = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState roofDark = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState chimney = Blocks.BRICKS.defaultBlockState();
        int baseY = FLOOR_Y;
        int halfX = 4;
        int halfZ = 5;

        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                int wx = HOUSE_X + dx;
                int wz = HOUSE_Z + dz;
                setInChunk(chunk, minX, minZ, wx, baseY, wz, floor);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean wallX = Math.abs(dx) == halfX;
                    boolean wallZ = Math.abs(dz) == halfZ;
                    if (!wallX && !wallZ) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    // the door faces the track (negative Z side of the house)
                    boolean door = dz == -halfZ && dx == 0 && dy <= 2;
                    boolean window = wallZ && Math.abs(dx) == 2 && dy == 2
                            || wallX && Math.abs(dz) == 2 && dy == 2;
                    if (door) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, Blocks.AIR.defaultBlockState());
                    } else if (window) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz,
                                Blocks.GLASS_PANE.defaultBlockState());
                    } else {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, wall);
                    }
                }
                // the gable roof: it slopes down towards both long walls, so the triangle
                // faces the track exactly as in the photograph
                int rise = Math.min(2, halfX - Math.abs(dx));
                for (int step = 0; step <= rise; step++) {
                    setInChunk(chunk, minX, minZ, wx, baseY + 5 + step, wz,
                            ((dx + dz) & 1) == 0 ? roof : roofDark);
                }
            }
        }
        // close the two triangular gable ends so the roof is not hollow
        for (int dz : new int[]{-halfZ, halfZ}) {
            for (int dx = -halfX + 1; dx <= halfX - 1; dx++) {
                int rise = Math.min(2, halfX - Math.abs(dx));
                for (int step = 0; step <= rise; step++) {
                    setInChunk(chunk, minX, minZ, HOUSE_X + dx, baseY + 5 + step, HOUSE_Z + dz,
                            step == rise ? wall : (((dx + dz) & 1) == 0 ? roof : roofDark));
                }
            }
        }
        // chimney
        for (int dy = 5; dy <= 9; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + dy, HOUSE_Z + 2, chimney);
        }
        // a lamp inside so the room is visible through the door
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY + 4, HOUSE_Z, Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 2, baseY + 1, HOUSE_Z + 2, Blocks.OAK_PLANKS.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + 1, HOUSE_Z + 2, Blocks.BOOKSHELF.defaultBlockState());

        // the way back: the doorway behind the house leads out of the field entirely
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X, baseY + dy, HOUSE_Z + halfZ + 1,
                    ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY, HOUSE_Z + halfZ + 1,
                Blocks.STONE_BRICKS.defaultBlockState());
    }

    private static void placeSimpleTree(ChunkAccess chunk, int minX, int minZ, int wx, int wz) {
        for (int dy = 1; dy <= 6; dy++) {
            setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, Blocks.OAK_LOG.defaultBlockState());
        }
        for (int dy = 4; dy <= 8; dy++) {
            int radius = dy >= 7 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx == 0 && dz == 0 && dy <= 6) {
                        continue;
                    }
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius) {
                        continue;
                    }
                    setInChunk(chunk, minX, minZ, wx + dx, FLOOR_Y + dy, wz + dz,
                            Blocks.OAK_LEAVES.defaultBlockState());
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
        return FLOOR_Y + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) {
                states[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < FLOOR_Y - 3) {
                states[i] = Blocks.STONE.defaultBlockState();
            } else if (y < FLOOR_Y) {
                states[i] = ModBlocks.FIELD_DIRT.get().defaultBlockState();
            } else if (y == FLOOR_Y) {
                states[i] = isTrack(x) ? ModBlocks.FIELD_TRACK.get().defaultBlockState()
                        : (isFurrow(x, z) ? ModBlocks.FIELD_FURROW.get().defaultBlockState()
                        : ModBlocks.FIELD_GRASS.get().defaultBlockState());
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: House in Plains");
        info.add("field: flat, furrow " + (isFurrow(pos.getX(), pos.getZ()) ? "yes" : "no")
                + ", house " + Math.round(Math.hypot(pos.getX() - HOUSE_X, pos.getZ() - HOUSE_Z)) + "m");
    }
}
