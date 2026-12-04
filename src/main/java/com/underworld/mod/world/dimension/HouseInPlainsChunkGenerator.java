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
 * "house in plains": an endless field, gentle and green, with one narrow path running dead
 * straight to one small house with a red roof on the horizon.
 *
 * <p>The house is not decoration - it is the only thing here, and it holds the way back to
 * Old City. Crops in neat rows stretch away from the path in every direction.
 */
public class HouseInPlainsChunkGenerator extends ChunkGenerator {
    public static final Codec<HouseInPlainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, HouseInPlainsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** The one house, a couple of minutes' walk along the path. */
    public static final int HOUSE_X = 8;
    public static final int HOUSE_Z = 120;
    public static final int FLOOR_Y = 66;
    /** The path is this wide on each side. */
    public static final int PATH_HALF_WIDTH = 2;

    public HouseInPlainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static int getSurfaceY(int wx, int wz) {
        double flat = Math.sin(wx * 0.010D) * Math.cos(wz * 0.008D) * 1.6D
                + Math.sin((wx - wz) * 0.004D) * 1.2D;
        return Mth.clamp((int) Math.round(FLOOR_Y + flat), FLOOR_Y - 2, FLOOR_Y + 2);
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
        return 63;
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
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState path = ModBlocks.PLAINS_PATH_BLOCK.get().defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surface = getSurfaceY(wx, wz);
                boolean onPath = Math.abs(wx - SPAWN_X) <= PATH_HALF_WIDTH;
                for (int y = -64; y <= surface; y++) {
                    pos.set(lx, y, lz);
                    if (y == -64) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y < surface - 3) {
                        chunk.setBlockState(pos, stone, false);
                    } else if (y < surface) {
                        chunk.setBlockState(pos, dirt, false);
                    } else {
                        chunk.setBlockState(pos, onPath ? path : grass, false);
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
        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;
        RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 0x9E3779B97F4A7C15L + cz * 0x2545F4914F6CDD1DL));

        // Neat crop rows either side of the path: this is farmland, not wilderness
        for (int i = 0; i < 26; i++) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            if (Math.abs(wx - SPAWN_X) <= PATH_HALF_WIDTH + 1) {
                continue;
            }
            int y = getSurfaceY(wx, wz);
            if (rng.nextInt(3) == 0) {
                setInChunk(chunk, minX, minZ, wx, y, wz, Blocks.FARMLAND.defaultBlockState());
                BlockState crop = switch (rng.nextInt(4)) {
                    case 0 -> Blocks.WHEAT.defaultBlockState();
                    case 1 -> Blocks.CARROTS.defaultBlockState();
                    case 2 -> Blocks.POTATOES.defaultBlockState();
                    default -> Blocks.BEETROOTS.defaultBlockState();
                };
                setInChunk(chunk, minX, minZ, wx, y + 1, wz, crop);
            } else if (rng.nextInt(6) == 0) {
                setInChunk(chunk, minX, minZ, wx, y + 1, wz, Blocks.GRASS.defaultBlockState());
            }
        }

        // Lone trees, far apart: a field, not a forest
        if (Math.floorMod(cx * 13 + cz * 29, 11) == 0) {
            int wx = minX + 4 + rng.nextInt(8);
            int wz = minZ + 4 + rng.nextInt(8);
            int y = getSurfaceY(wx, wz);
            if (Math.abs(wx - SPAWN_X) > 6) {
                setInChunk(chunk, minX, minZ, wx, y + 1, wz, Blocks.OAK_LOG.defaultBlockState());
                for (int dy = 2; dy <= 5; dy++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            if (Math.abs(dx) + Math.abs(dz) > 3) {
                                continue;
                            }
                            setInChunk(chunk, minX, minZ, wx + dx, y + dy, wz + dz,
                                    Blocks.OAK_LEAVES.defaultBlockState());
                        }
                    }
                }
                setInChunk(chunk, minX, minZ, wx, y + 6, wz, Blocks.OAK_LEAVES.defaultBlockState());
            }
        }

        // The house itself
        if (HOUSE_X + 8 >= minX && HOUSE_X - 8 < minX + 16
                && HOUSE_Z + 8 >= minZ && HOUSE_Z - 8 < minZ + 16) {
            placeHouse(chunk, minX, minZ);
        }
    }

    /** A small white house with a red roof, furniture inside, and a door back to Old City. */
    private static void placeHouse(ChunkAccess chunk, int minX, int minZ) {
        BlockState wall = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState roof = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState floor = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState trim = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        int baseY = getSurfaceY(HOUSE_X, HOUSE_Z);

        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int wx = HOUSE_X + dx;
                int wz = HOUSE_Z + dz;
                setInChunk(chunk, minX, minZ, wx, baseY, wz, floor);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean wallX = Math.abs(dx) == 6;
                    boolean wallZ = Math.abs(dz) == 5;
                    boolean isWall = wallX || wallZ;
                    if (!isWall) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    boolean isDoor = dz == -5 && Math.abs(dx) <= 1 && dy <= 2;
                    boolean isWindow = ((Math.abs(dx) == 3 && wallZ) || (Math.abs(dz) == 3 && wallX)) && dy == 2;
                    if (isDoor) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, Blocks.AIR.defaultBlockState());
                    } else if (isWindow) {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, Blocks.GLASS_PANE.defaultBlockState());
                    } else {
                        setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, wall);
                    }
                }
                setInChunk(chunk, minX, minZ, wx, baseY + 5, wz, roof);
            }
        }
        // gable roof, one step in
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) == 5 || Math.abs(dz) == 4) {
                    setInChunk(chunk, minX, minZ, HOUSE_X + dx, baseY + 6, HOUSE_Z + dz, roof);
                }
            }
        }

        // furniture: table, chairs, a bed, a bookshelf, a lamp
        setInChunk(chunk, minX, minZ, HOUSE_X - 3, baseY + 1, HOUSE_Z + 1, Blocks.OAK_FENCE.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 3, baseY + 2, HOUSE_Z + 1, Blocks.OAK_PRESSURE_PLATE.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 4, baseY + 1, HOUSE_Z + 2, Blocks.OAK_STAIRS.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 2, baseY + 1, HOUSE_Z + 2, Blocks.OAK_STAIRS.defaultBlockState());
        for (int dz = -1; dz <= 1; dz++) {
            setInChunk(chunk, minX, minZ, HOUSE_X + 3, baseY + 1, HOUSE_Z + dz, Blocks.RED_BED.defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, HOUSE_X + 4, baseY + 1, HOUSE_Z - 3, Blocks.BOOKSHELF.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 4, baseY + 2, HOUSE_Z - 3, Blocks.BOOKSHELF.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY + 4, HOUSE_Z, Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 5, baseY + 1, HOUSE_Z - 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X - 1, baseY + 1, HOUSE_Z + 3, Blocks.FURNACE.defaultBlockState());
        setInChunk(chunk, minX, minZ, HOUSE_X + 2, baseY + 3, HOUSE_Z - 4, trim);

        // the way back: a doorframe of ordinary dark wood at the back of the house, which
        // is really a door into Old City
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, HOUSE_X, baseY + dy, HOUSE_Z + 6,
                    ModBlocks.HOUSE_IN_PLAINS_PORTAL.get().defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, HOUSE_X, baseY, HOUSE_Z + 6, Blocks.STONE_BRICKS.defaultBlockState());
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
        int surface = getSurfaceY(x, z);
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) {
                states[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < surface - 3) {
                states[i] = Blocks.STONE.defaultBlockState();
            } else if (y < surface) {
                states[i] = Blocks.DIRT.defaultBlockState();
            } else if (y == surface) {
                states[i] = Blocks.GRASS_BLOCK.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: House in Plains");
    }
}
