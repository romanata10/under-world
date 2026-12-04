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
 * The Sky House, rebuilt from the reference photographs.
 *
 * <p>The references are a liminal apartment corridor: cream painted walls, a deep blue blotchy
 * carpet, a suspended tiled ceiling with fluorescent panels, a white door at the end, and -
 * the strange part - framed pictures of blue sky hanging where windows should be.
 *
 * <p>So this dimension is one long, absolutely straight corridor rather than a field of rooms:
 * <ul>
 *   <li>a 7-block-wide corridor running north to south without end;</li>
 *   <li>cream walls on both sides, a tiled ceiling 3 blocks up with a light every 8 blocks;</li>
 *   <li>blue carpet floor;</li>
 *   <li>a framed sky panel on one wall and a white door on the other, every 16 blocks; and</li>
 *   <li>narrow side stubs - the corridor "turning" - every 64 blocks, always ending in a wall,
 *       so it never becomes a maze but always feels like it should.</li>
 * </ul>
 *
 * <p>There is still no exit block: break a sky panel, or fall off the end of the floor, and the
 * open sky outside returns you to Sky City.
 */
public class SkyHouseChunkGenerator extends ChunkGenerator {
    public static final Codec<SkyHouseChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, SkyHouseChunkGenerator::new)
    );

    /** The corridor is centred on x = SPAWN_X and this wide. */
    public static final int CORRIDOR_HALF_WIDTH = 3;
    public static final int FLOOR_Y = 64;
    /** Ceiling is 3 blocks above the carpet: the reference corridor is low and flat. */
    public static final int CEILING_Y = FLOOR_Y + 3;
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** How often a side branch opens off the corridor, and how far it reaches. */
    public static final int STUB_PERIOD = 64;
    public static final int STUB_LENGTH = 5;
    public static final int STUB_REACH = 8;

    public SkyHouseChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static long sectorHash(int sx, int sz) {
        long h = sx * 0x9E3779B97F4A7C15L + sz * 0xC2B2AE3D27D4EB4FL + 0x51A7F9L;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return h;
    }

    /** Is this column inside the main corridor? */
    public static boolean inCorridor(int wx) {
        return Math.abs(wx - SPAWN_X) <= CORRIDOR_HALF_WIDTH;
    }

    /**
     * A short branch that opens off the corridor to the east every {@link #STUB_PERIOD} blocks:
     * the corridor "turns" and then simply stops at a wall with a picture of sky in it.
     */
    public static boolean inStub(int wx, int wz) {
        int mod = Math.floorMod(wz, STUB_PERIOD);
        if (mod >= STUB_LENGTH) {
            return false;
        }
        return wx > SPAWN_X + CORRIDOR_HALF_WIDTH && wx <= SPAWN_X + CORRIDOR_HALF_WIDTH + STUB_REACH;
    }

    public static boolean isFloor(int wx, int wz) {
        return inCorridor(wx) || inStub(wx, wz);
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

                for (int y = FLOOR_Y - 1; y <= CEILING_Y; y++) {
                    pos.set(lx, y, lz);
                    if (y == FLOOR_Y - 1) {
                        chunk.setBlockState(pos, floor ? wall : air, false);
                    } else if (y == FLOOR_Y) {
                        chunk.setBlockState(pos, floor ? carpet : air, false);
                    } else if (y == CEILING_Y) {
                        chunk.setBlockState(pos, floor ? ceiling : air, false);
                    } else if (floor) {
                        // a wall wherever the floor stops, so the corridor has sides and the
                        // branch has a dead end - and nowhere else
                        boolean edge = !isFloor(wx - 1, wz) || !isFloor(wx + 1, wz)
                                || !isFloor(wx, wz - 1) || !isFloor(wx, wz + 1);
                        chunk.setBlockState(pos, edge ? wall : air, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }
                // nothing above or below the house: it hangs in the sky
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

        // Fluorescent ceiling panels every 8 blocks: the corridor's only source of light.
        for (int wz = minZ - Math.floorMod(minZ, 8); wz < minZ + 16; wz += 8) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    if (isFloor(SPAWN_X + dx, wz + dz)) {
                        setInChunk(chunk, minX, minZ, SPAWN_X + dx, CEILING_Y - 1, wz + dz,
                                Blocks.OCHRE_FROGLIGHT.defaultBlockState());
                    }
                }
            }
        }

        for (int wz = minZ - Math.floorMod(minZ, 16) + 5; wz < minZ + 16; wz += 16) {
            // west wall: the big framed photograph of a blue sky, two blocks high
            for (int dy = FLOOR_Y + 1; dy <= FLOOR_Y + 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    setInChunk(chunk, minX, minZ, SPAWN_X - CORRIDOR_HALF_WIDTH, dy, wz + dz,
                            ModBlocks.SKY_HOUSE_WINDOW.get().defaultBlockState());
                }
            }
            // east wall: a plain white door, both halves, one block in front of the wall
            BlockPos doorPos = new BlockPos(SPAWN_X + CORRIDOR_HALF_WIDTH, FLOOR_Y + 1, wz);
            BlockState lower = Blocks.BIRCH_DOOR.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.DoorBlock.FACING, net.minecraft.core.Direction.WEST)
                    .setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                            net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER);
            BlockState upper = lower.setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                    net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER);
            setInChunk(chunk, minX, minZ, doorPos.getX(), doorPos.getY(), doorPos.getZ(), lower);
            setInChunk(chunk, minX, minZ, doorPos.getX(), doorPos.getY() + 1, doorPos.getZ(), upper);
        }

        // The dead end of every side branch: a wall with a picture of sky in it.
        int stubStart = minZ - Math.floorMod(minZ, STUB_PERIOD);
        if (stubStart + STUB_LENGTH + 1 >= minZ && stubStart <= minZ + 16) {
            int endX = SPAWN_X + CORRIDOR_HALF_WIDTH + STUB_REACH + 1;
            for (int dy = FLOOR_Y + 1; dy <= FLOOR_Y + 2; dy++) {
                for (int dz = 0; dz < STUB_LENGTH; dz++) {
                    setInChunk(chunk, minX, minZ, endX, dy, stubStart + dz,
                            ModBlocks.SKY_HOUSE_WINDOW.get().defaultBlockState());
                }
            }
        }

        // A rare broken panel: the sky behind it is not a picture at all.
        RandomSource rng = RandomSource.create(level.getSeed()
                ^ (chunk.getPos().x * 0x9E37L + chunk.getPos().z * 0x85EBL));
        if (rng.nextInt(11) == 0) {
            int wz = minZ + rng.nextInt(16);
            if (isFloor(SPAWN_X, wz)) {
                setInChunk(chunk, minX, minZ, SPAWN_X - CORRIDOR_HALF_WIDTH, FLOOR_Y + 2, wz,
                        Blocks.AIR.defaultBlockState());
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
            } else if (y == CEILING_Y) {
                states[i] = ModBlocks.SKY_HOUSE_CEILING.get().defaultBlockState();
            } else if (y > CEILING_Y) {
                states[i] = Blocks.AIR.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Sky House");
        info.add("corridor: " + (inCorridor(pos.getX()) ? "yes" : (inStub(pos.getX(), pos.getZ()) ? "stub" : "wall")));
        double sky = 1.0D - Mth.clamp(1.0D - Math.abs(pos.getY() - (FLOOR_Y + 1.5D)) / 2.0D, 0.0D, 1.0D);
        info.add("sky: " + (int) (sky * 100) + "%");
    }
}
