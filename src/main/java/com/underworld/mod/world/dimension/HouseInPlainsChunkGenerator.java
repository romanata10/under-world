package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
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
 * "house in plains" - the field of the reference picture.
 *
 * <p>The reference has three things and nothing else:
 * <ul>
 *   <li>a field of bright mown green that runs dead flat to a low crest on the horizon;</li>
 *   <li>plough seams in that field, all of them running <b>away</b> from the viewer, so the
 *       ground reads as converging stripes rather than as a chequered floor;</li>
 *   <li>one small white house with a red roof standing on the crest, at the end of a narrow
 *       pale track that comes straight toward you.</li>
 * </ul>
 *
 * <p>There are no trees, no hills and no water. Getting the direction of the furrows right is
 * the whole point: they follow Z, the same axis the player looks along, so they vanish toward
 * the house exactly as in the photograph.
 */
public class HouseInPlainsChunkGenerator extends ChunkGenerator {
    public static final Codec<HouseInPlainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HouseInPlainsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** The one house: on the crest, straight down the track. */
    public static final int HOUSE_X = 8;
    public static final int HOUSE_Z = 150;
    public static final int HOUSE_HALF_X = 4;
    public static final int HOUSE_HALF_Z = 3;
    /** The flat field level at the spawn end. */
    public static final int FLOOR_Y = 64;
    /** How high the field climbs toward the crest on the horizon. Stays flat for this long. */
    public static final int CREST_START_Z = 60;
    public static final int CREST_HEIGHT = 4;
    /** The track is this wide on each side. */
    public static final int PATH_HALF_WIDTH = 1;
    /** Furrow spacing: every fifth column of the field is a ploughed seam. */
    public static final int FURROW_PERIOD = 5;

    public HouseInPlainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /**
     * The field is flat, then swells very gently into a crest a little before the house, which
     * is exactly the horizon line of the picture: a soft green hill with one roof on top of it.
     */
    public static int getSurfaceY(int wx, int wz) {
        if (wz <= CREST_START_Z) {
            return FLOOR_Y;
        }
        double t = (wz - CREST_START_Z) / 70.0D;
        // a single smooth hump, never more than CREST_HEIGHT, flat again past the house
        double hump = Math.sin(Math.min(Math.PI, t * 0.86D));
        return FLOOR_Y + (int) Math.round(CREST_HEIGHT * Math.max(0.0D, hump));
    }

    /** Is this column one of the plough seams? They run along Z, toward the horizon. */
    public static boolean isFurrow(int wx, int wz) {
        return Math.floorMod(wx - SPAWN_X, FURROW_PERIOD) == 0;
    }

    /** The track runs from spawn straight to the house door, and stops there. */
    public static boolean isTrack(int wx, int wz) {
        return Math.abs(wx - SPAWN_X) <= PATH_HALF_WIDTH && wz < HOUSE_Z - HOUSE_HALF_Z;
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
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surface = getSurfaceY(wx, wz);
                boolean onTrack = isTrack(wx, wz);
                boolean onFurrow = isFurrow(wx, wz) && !onTrack;
                for (int y = -64; y <= surface; y++) {
                    pos.set(lx, y, lz);
                    if (y == -64) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y < surface - 3) {
                        chunk.setBlockState(pos, stone, false);
                    } else if (y < surface) {
                        chunk.setBlockState(pos, dirt, false);
                    } else if (onTrack) {
                        chunk.setBlockState(pos, track, false);
                    } else if (onFurrow) {
                        chunk.setBlockState(pos, furrow, false);
                    } else {
                        chunk.setBlockState(pos, grass, false);
                    }
                }
                // nothing at all hangs over the field
                for (int y = surface + 1; y <= surface + 8; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, air, false);
                }
                // and nothing is left behind inside a hill either
                for (int y = surface + 9; y <= 200; y++) {
                    pos.set(lx, y, lz);
                    if (chunk.getBlockState(pos) != air) {
                        chunk.setBlockState(pos, air, false);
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

        // The house, exactly once. No trees: the reference horizon is completely empty.
        if (HOUSE_X + HOUSE_HALF_X + 1 >= minX && HOUSE_X - HOUSE_HALF_X - 1 < minX + 16
                && HOUSE_Z + HOUSE_HALF_Z + 3 >= minZ && HOUSE_Z - HOUSE_HALF_Z - 1 < minZ + 16) {
            placeHouse(chunk, minX, minZ);
        }

        // A handful of white daisies dotted through the grass, the way the reference field has
        // pale specks all over it. Sparse, never in a clump.
        RandomSource rng = RandomSource.create(level.getSeed()
                ^ (chunk.getPos().x * 0x9E3779B97F4A7C15L + chunk.getPos().z * 0x2545F4914F6CDD1DL));
        for (int i = 0; i < 26; i++) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            if (isTrack(wx, wz) || isFurrow(wx, wz)) {
                continue;
            }
            if (rng.nextInt(3) != 0) {
                continue;
            }
            setInChunk(chunk, minX, minZ, wx, getSurfaceY(wx, wz) + 1, wz,
                    Blocks.WHITE_TULIP.defaultBlockState());
        }
    }

    /**
     * The reference house: a small white farmhouse on the crest, red gable roof, dark door
     * facing the track, two small windows, a brick chimney. Empty inside but for a lamp.
     */
    private static void placeHouse(ChunkAccess chunk, int minX, int minZ) {
        BlockState wall = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState roofDark = Blocks.RED_TERRACOTTA.defaultBlockState();
        BlockState floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState chimney = Blocks.BRICKS.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int baseY = getSurfaceY(HOUSE_X, HOUSE_Z);
        int halfX = HOUSE_HALF_X;
        int halfZ = HOUSE_HALF_Z;
        int wallTop = 4;

        // footing: level the crest under the whole footprint
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                int wx = HOUSE_X + dx;
                int wz = HOUSE_Z + dz;
                int ground = getSurfaceY(wx, wz);
                for (int y = ground + 1; y <= baseY; y++) {
                    setInChunk(chunk, minX, minZ, wx, y, wz, wall);
                }
                setInChunk(chunk, minX, minZ, wx, baseY, wz, floor);
            }
        }

        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                int wx = HOUSE_X + dx;
                int wz = HOUSE_Z + dz;
                boolean wallX = Math.abs(dx) == halfX;
                boolean wallZ = Math.abs(dz) == halfZ;
                for (int dy = 1; dy <= wallTop; dy++) {
                    if (!wallX && !wallZ) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, air);
                        continue;
                    }
                    // the door faces the track (-Z), one block wide, two high
                    boolean door = dz == -halfZ && dx == 0 && dy <= 2;
                    // two small windows either side of the door, and one on each gable end
                    boolean window = (dz == -halfZ && Math.abs(dx) == 2 && dy == 2)
                            || (wallX && dz == 0 && dy == 2);
                    if (door) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, air);
                    } else if (window) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz,
                                Blocks.GLASS_PANE.defaultBlockState());
                    } else {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, wall);
                    }
                }
            }
        }

        // gable roof: the ridge runs along Z, so the triangle faces the track, as in the picture
        for (int dx = -halfX; dx <= halfX; dx++) {
            int rise = halfX - Math.abs(dx);
            int height = Math.min(2, rise);
            for (int dz = -halfZ - 1; dz <= halfZ + 1; dz++) {
                for (int step = 0; step <= height; step++) {
                    setInChunk(chunk, minX, minZ, HOUSE_X + dx, baseY + wallTop + 1 + step,
                            HOUSE_Z + dz, ((dx + dz) & 1) == 0 ? roof : roofDark);
                }
            }
        }
        // close the two triangular gable ends with white wall
        for (int dz : new int[]{-halfZ, halfZ}) {
            for (int dx = -halfX + 1; dx <= halfX - 1; dx++) {
                int rise = Math.min(2, halfX - Math.abs(dx));
                for (int step = 0; step < rise; step++) {
                    setInChunk(chunk, minX, minZ, HOUSE_X + dx, baseY + wallTop + 1 + step,
                            HOUSE_Z + dz, wall);
                }
            }
        }

        // chimney on the back slope
        for (int dy = wallTop + 1; dy <= wallTop + 5; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + dy, HOUSE_Z + 1, chimney);
        }
        setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + wallTop + 6, HOUSE_Z + 1, chimney);

        // --- inside: furniture, and nothing else. Two lamps, a bed in the corner, a table with
        // two chairs, a chest and a shelf. No puzzle, no monster - the house is the reward.
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY + wallTop - 1, HOUSE_Z, Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 2, baseY + wallTop - 1, HOUSE_Z - 1,
                Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + wallTop - 1, HOUSE_Z + 1,
                Blocks.LANTERN.defaultBlockState());

        // a rug in the middle of the floor, so the room reads as lived in from the door
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setInChunk(chunk, minX, minZ, HOUSE_X + dx, baseY + 1, HOUSE_Z + dz,
                        Blocks.RED_CARPET.defaultBlockState());
            }
        }

        // the bed, head against the west wall
        setInChunk(chunk, minX, minZ, HOUSE_X - 3, baseY + 1, HOUSE_Z - 2,
                Blocks.RED_BED.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST)
                        .setValue(net.minecraft.world.level.block.BedBlock.PART,
                                net.minecraft.world.level.block.state.properties.BedPart.HEAD));
        setInChunk(chunk, minX, minZ, HOUSE_X - 2, baseY + 1, HOUSE_Z - 2,
                Blocks.RED_BED.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.BedBlock.FACING, net.minecraft.core.Direction.EAST)
                        .setValue(net.minecraft.world.level.block.BedBlock.PART,
                                net.minecraft.world.level.block.state.properties.BedPart.FOOT));

        // a table (a fence post under a slab) with two chairs
        setInChunk(chunk, minX, minZ, HOUSE_X - 1, baseY + 1, HOUSE_Z + 1,
                Blocks.OAK_FENCE.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 1, baseY + 2, HOUSE_Z + 1,
                Blocks.OAK_SLAB.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 1, baseY + 3, HOUSE_Z + 1,
                Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 3, baseY + 1, HOUSE_Z + 1,
                Blocks.OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING,
                                net.minecraft.core.Direction.EAST));
        setInChunk(chunk, minX, minZ, HOUSE_X + 1, baseY + 1, HOUSE_Z + 1,
                Blocks.OAK_STAIRS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.StairBlock.FACING,
                                net.minecraft.core.Direction.WEST));

        // a chest, two shelves and a crafting bench against the east wall
        setInChunk(chunk, minX, minZ, HOUSE_X + 3, baseY + 1, HOUSE_Z - 2,
                Blocks.CHEST.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.ChestBlock.FACING,
                                net.minecraft.core.Direction.WEST));
        setInChunk(chunk, minX, minZ, HOUSE_X + 3, baseY + 1, HOUSE_Z,
                Blocks.BOOKSHELF.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 3, baseY + 2, HOUSE_Z,
                Blocks.BOOKSHELF.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 3, baseY + 1, HOUSE_Z + 2,
                Blocks.CRAFTING_TABLE.defaultBlockState());

        // the way home: the door behind the house

        // the way back: the door behind the house leads out of the field entirely
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X, baseY + dy, HOUSE_Z + halfZ + 1,
                    ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY, HOUSE_Z + halfZ + 1,
                Blocks.STONE_BRICKS.defaultBlockState());
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X, baseY + dy, HOUSE_Z + halfZ,
                    Blocks.AIR.defaultBlockState());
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
        return getSurfaceY(x, z) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        int surface = getSurfaceY(x, z);
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) {
                states[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < surface - 3) {
                states[i] = Blocks.STONE.defaultBlockState();
            } else if (y < surface) {
                states[i] = ModBlocks.FIELD_DIRT.get().defaultBlockState();
            } else if (y == surface) {
                states[i] = isTrack(x, z) ? ModBlocks.FIELD_TRACK.get().defaultBlockState()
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
        info.add("field: furrow " + (isFurrow(pos.getX(), pos.getZ()) ? "yes" : "no")
                + ", house " + Math.round(Math.hypot(pos.getX() - HOUSE_X, pos.getZ() - HOUSE_Z)) + "m"
                + ", crest " + getSurfaceY(pos.getX(), pos.getZ()));
    }
}
