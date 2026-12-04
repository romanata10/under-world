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
 * The Sky House: an endless beige house, in sectors.
 *
 * <p>Every 32-block sector is one room of the same flat apartment: pale carpet, low ceiling,
 * and a window or a doorway in the blue sky. Rooms repeat forever, so walking always looks
 * like walking down a corridor you have already walked down.
 *
 * <p>There is no exit block. To leave you break a window and jump out of it - the empty sky
 * outside the house is what takes you back to Sky City.
 */
public class SkyHouseChunkGenerator extends ChunkGenerator {
    public static final Codec<SkyHouseChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, SkyHouseChunkGenerator::new)
    );

    public static final int SECTOR = 32;
    public static final int FLOOR_Y = 64;
    public static final int CEILING_Y = FLOOR_Y + 6;
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    public SkyHouseChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** Deterministic per-sector layout hash. */
    private static long sectorHash(int sx, int sz) {
        long h = sx * 0x9E3779B97F4A7C15L + sz * 0xC2B2AE3D27D4EB4FL + 0x51A7F9L;
        h ^= (h >>> 30);
        h *= 0xBF58476D1CE4E5B9L;
        h ^= (h >>> 27);
        h *= 0x94D049BB133111EBL;
        h ^= (h >>> 31);
        return h;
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
        BlockState ceiling = Blocks.SMOOTH_STONE.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int localX = Math.floorMod(wx, SECTOR);
                int localZ = Math.floorMod(wz, SECTOR);
                boolean onSectorEdge = localX == 0 || localZ == 0;

                // solid block of house: floor, walls only on sector seams, flat ceiling
                pos.set(lx, FLOOR_Y - 1, lz);
                chunk.setBlockState(pos, wall, false);
                pos.set(lx, FLOOR_Y, lz);
                chunk.setBlockState(pos, carpet, false);
                for (int y = FLOOR_Y + 1; y < CEILING_Y; y++) {
                    pos.set(lx, y, lz);
                    if (onSectorEdge) {
                        chunk.setBlockState(pos, wall, false);
                    } else {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
                    }
                }
                pos.set(lx, CEILING_Y, lz);
                chunk.setBlockState(pos, ceiling, false);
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

        // Punch doors and windows through the sector seams so the rooms connect and you can
        // always see far too much blue sky.
        for (int sx = Math.floorDiv(minX, SECTOR) - 1; sx <= Math.floorDiv(minX + 15, SECTOR) + 1; sx++) {
            for (int sz = Math.floorDiv(minZ, SECTOR) - 1; sz <= Math.floorDiv(minZ + 15, SECTOR) + 1; sz++) {
                openSeams(chunk, minX, minZ, sx, sz);
                furnishRoom(chunk, minX, minZ, sx, sz);
            }
        }

        // Nobody ever lived here, but the lights are on in every sector
        for (int i = 0; i < 2; i++) {
            RandomSource rng = RandomSource.create(level.getSeed() ^ (cx * 0x27D4EB2FL + cz * 0x165667B1L) ^ i);
            int wx = minX + 2 + rng.nextInt(12);
            int wz = minZ + 2 + rng.nextInt(12);
            setInChunk(chunk, minX, minZ, wx, CEILING_Y - 1, wz, Blocks.LANTERN.defaultBlockState());
        }

        // The Sky Eye lives here: one per handful of sectors, quietly watching
        if (Math.floorMod(Math.floorDiv(minX, SECTOR) * 31 + Math.floorDiv(minZ, SECTOR) * 17, 6) == 0
                && level.getRandom().nextInt(3) == 0) {
            RandomSource spawnRng = RandomSource.create(level.getSeed() ^ (cx * 0x51EDL + cz * 0x27D4L));
            net.minecraft.world.entity.Mob eye = com.underworld.mod.registry.ModEntities.SKY_EYE.get()
                    .create(level.getLevel());
            if (eye != null) {
                double ex = minX + 8 + spawnRng.nextInt(8);
                double ez = minZ + 8 + spawnRng.nextInt(8);
                eye.moveTo(ex, FLOOR_Y + 2.5D, ez, spawnRng.nextFloat() * 360.0F, 0.0F);
                level.addFreshEntityWithPassengers(eye);
            }
        }

        // Rare broken window: the glass is gone and the sky is just a hole
        RandomSource glitch = RandomSource.create(level.getSeed() ^ (cx * 0x9E37L + cz * 0x85EBL));
        if (glitch.nextInt(9) == 0) {
            int wx = minX + glitch.nextInt(16);
            int wz = minZ + glitch.nextInt(16);
            setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 3, wz, Blocks.AIR.defaultBlockState());
        }
    }

    private static void openSeams(ChunkAccess chunk, int minX, int minZ, int sx, int sz) {
        int seamX = sx * SECTOR;
        int seamZ = sz * SECTOR;
        long h = sectorHash(sx, sz);
        // doorway on the X seam
        int doorZ = seamZ + 4 + (int) Math.floorMod(h >> 8, SECTOR - 8);
        for (int dy = 1; dy <= 3; dy++) {
            for (int dz = 0; dz <= 1; dz++) {
                setInChunk(chunk, minX, minZ, seamX, FLOOR_Y + dy, doorZ + dz, Blocks.AIR.defaultBlockState());
            }
        }
        // doorway on the Z seam
        int doorX = seamX + 4 + (int) Math.floorMod(h >> 16, SECTOR - 8);
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = 0; dx <= 1; dx++) {
                setInChunk(chunk, minX, minZ, doorX + dx, FLOOR_Y + dy, seamZ, Blocks.AIR.defaultBlockState());
            }
        }
        // windows in the seam, floor to almost ceiling, in wall-facing pairs
        for (int i = 0; i < 4; i++) {
            int wz = seamZ + 2 + i * 7;
            int wx = seamX + 2 + i * 7;
            for (int dy = 1; dy <= 4; dy++) {
                setInChunk(chunk, minX, minZ, seamX, FLOOR_Y + dy, wz, Blocks.GLASS.defaultBlockState());
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, seamZ, Blocks.GLASS.defaultBlockState());
            }
        }
    }

    private static void furnishRoom(ChunkAccess chunk, int minX, int minZ, int sx, int sz) {
        long h = sectorHash(sx, sz);
        int baseX = sx * SECTOR + 6 + (int) Math.floorMod(h >> 3, 12);
        int baseZ = sz * SECTOR + 6 + (int) Math.floorMod(h >> 11, 12);
        BlockState[] furniture = {
                Blocks.WHITE_WOOL.defaultBlockState(),
                Blocks.OAK_PLANKS.defaultBlockState(),
                Blocks.BOOKSHELF.defaultBlockState(),
                Blocks.OAK_STAIRS.defaultBlockState(),
                Blocks.FLOWER_POT.defaultBlockState(),
                Blocks.WHITE_CARPET.defaultBlockState(),
        };
        int count = (int) Math.floorMod(h >> 19, 3);
        for (int i = 0; i < count; i++) {
            int wx = baseX + (int) Math.floorMod(h >> (i * 5 + 2), 5);
            int wz = baseZ + (int) Math.floorMod(h >> (i * 7 + 3), 5);
            BlockState state = furniture[(int) Math.floorMod(h >> (i * 3 + 1), furniture.length)];
            setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 1, wz, state);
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
        return CEILING_Y + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] states = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == FLOOR_Y - 1) {
                states[i] = ModBlocks.SKY_HOUSE_WALL.get().defaultBlockState();
            } else if (y == FLOOR_Y) {
                states[i] = ModBlocks.SKY_HOUSE_CARPET.get().defaultBlockState();
            } else if (y > FLOOR_Y && y < CEILING_Y) {
                states[i] = Blocks.AIR.defaultBlockState();
            } else if (y == CEILING_Y) {
                states[i] = Blocks.SMOOTH_STONE.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Sky House");
        info.add("sector: " + Math.floorDiv(pos.getX(), SECTOR) + ", " + Math.floorDiv(pos.getZ(), SECTOR));
        double sky = 1.0D - Mth.clamp(1.0D - Math.abs(pos.getY() - (FLOOR_Y + 3)) / 3.0D, 0.0D, 1.0D);
        info.add("sky: " + (int) (sky * 100) + "%");
    }
}
