package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.block.VoidcraftRedBedBlock;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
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
 * Voidcraft: Pitch-black fever-dream void with single-color "its not ..." blocks,
 * uncanny floating corridors/stairs/cubes, torch-only darkness, and rare red beds to wake up.
 */
public class VoidcraftChunkGenerator extends ChunkGenerator {
    public static final Codec<VoidcraftChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, VoidcraftChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int SECTOR_SIZE = 32;

    public VoidcraftChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static int getSectorVariant(int sx, int sz) {
        if (sx == 0 && sz == 0) {
            return 0; // Entrance corridor with flower dead-end
        }
        if (hasExitRedBed(sx, sz)) {
            return 3; // Fever-dream house with yellow ceiling lights, lime floor, and rare red bed
        }
        return Math.floorMod(sx * 7 + sz * 13, 4);
    }

    public static boolean hasExitRedBed(int sx, int sz) {
        if (sx == 2 && sz == 2) {
            return true; // Guaranteed discoverable red-bed house within walking distance of spawn
        }
        if (sx == 0 && sz == 0) {
            return false;
        }
        return Math.floorMod(sx * 5 + sz * 9, 13) == 0;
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
        // Pure void by default; all fever-dream structures float over the abyss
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
                int variant = getSectorVariant(sx, sz);

                // Narrow fever-dream walkways linking sectors
                placeCrossWalkways(chunk, minX, minZ, bx, bz);

                switch (variant) {
                    case 0 -> placeFlowerCorridor(chunk, minX, minZ, bx, bz, sx == 0 && sz == 0);
                    case 1 -> placeFloatingStairsRoom(chunk, minX, minZ, bx, bz);
                    case 2 -> placeFloatingVoidCubes(chunk, minX, minZ, bx, bz, sx, sz);
                    default -> placeFeverHouse(chunk, minX, minZ, bx, bz, hasExitRedBed(sx, sz));
                }
            }
        }
    }

    private static void placeCrossWalkways(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState path = ModBlocks.ITS_NOT_STONE.get().defaultBlockState();
        BlockState edge = ModBlocks.ITS_NOT_GRASS.get().defaultBlockState();
        for (int i = 0; i < SECTOR_SIZE; i++) {
            if ((i % 7) == 5) {
                continue; // Small dream-like gaps to hop across
            }
            for (int w = 15; w <= 17; w++) {
                setInChunk(chunk, minX, minZ, bx + i, FLOOR_Y, bz + w, w == 16 ? path : edge);
                setInChunk(chunk, minX, minZ, bx + w, FLOOR_Y, bz + i, w == 16 ? path : edge);
            }
        }
    }

    // Reference image-35: dim stone corridor, stairs rising into dead end, grass floor strip, flower pot at end
    private static void placeFlowerCorridor(ChunkAccess chunk, int minX, int minZ, int bx, int bz, boolean isSpawn) {
        BlockState stone = ModBlocks.ITS_NOT_STONE.get().defaultBlockState();
        BlockState cobble = ModBlocks.ITS_NOT_COBBLESTONE.get().defaultBlockState();
        BlockState grass = ModBlocks.ITS_NOT_GRASS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int x = 6; x <= 26; x++) {
            for (int z = 11; z <= 21; z++) {
                int wx = bx + x;
                int wz = bz + z;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, z <= 16 ? grass : stone);
                boolean sideWall = (z == 11 || z == 21);
                boolean endWall = (x == 26);
                boolean startOpen = (x == 6 && z >= 15 && z <= 17);
                for (int dy = 1; dy <= 7; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (dy == 7) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, stone);
                    } else if ((sideWall || endWall) && !startOpen) {
                        if (sideWall && x == 16 && dy <= 3) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, stone);
                        }
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                    }
                }
            }
        }

        // Blocky monochrome stairs rising into the upper wall
        for (int step = 0; step < 6; step++) {
            int sx = bx + 13 + step;
            for (int h = 1; h <= step + 1; h++) {
                setInChunk(chunk, minX, minZ, sx, FLOOR_Y + h, bz + 19, cobble);
                setInChunk(chunk, minX, minZ, sx, FLOOR_Y + h, bz + 20, cobble);
            }
        }

        // Single flower in a pot at the dead end of the grass strip
        setInChunk(chunk, minX, minZ, bx + 24, FLOOR_Y + 1, bz + 13, Blocks.POTTED_PINK_TULIP.defaultBlockState());

        if (isSpawn) {
            // Safe landing pad & a few starter torches players can pick up to navigate the pitch-black fog
            for (int dx = 6; dx <= 11; dx++) {
                for (int dz = 6; dz <= 16; dz++) {
                    setInChunk(chunk, minX, minZ, bx + dx, FLOOR_Y, bz + dz, grass);
                }
            }
            setInChunk(chunk, minX, minZ, bx + 8, FLOOR_Y + 1, bz + 10, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + 16, FLOOR_Y + 1, bz + 13, Blocks.TORCH.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + 23, FLOOR_Y + 1, bz + 13, Blocks.TORCH.defaultBlockState());
        }
    }

    // Reference image-36: dark chamber with jagged sandstone stairs clinging mid-air along walls
    private static void placeFloatingStairsRoom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState wall = ModBlocks.ITS_NOT_STONE.get().defaultBlockState();
        BlockState sand = ModBlocks.ITS_NOT_SANDSTONE.get().defaultBlockState();
        BlockState cobble = ModBlocks.ITS_NOT_COBBLESTONE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int x = 9; x <= 23; x++) {
            for (int z = 9; z <= 23; z++) {
                int wx = bx + x;
                int wz = bz + z;
                boolean hole = (x >= 18 && x <= 20 && z >= 18 && z <= 20);
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, hole ? air : cobble);

                boolean isBorder = (x == 9 || x == 23 || z == 9 || z == 23);
                boolean door = ((x == 16 && (z == 9 || z == 23)) || (z == 16 && (x == 9 || x == 23)));
                for (int dy = 1; dy <= 9; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (dy == 9) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, wall);
                    } else if (isBorder && !(door && dy <= 3)) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, wall);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                    }
                }
            }
        }

        // Mid-air hovering floating stair fragments along walls
        for (int s = 0; s < 6; s++) {
            int sy = FLOOR_Y + 2 + s;
            setInChunk(chunk, minX, minZ, bx + 11 + s * 2, sy, bz + 11, sand);
            setInChunk(chunk, minX, minZ, bx + 12 + s * 2, sy, bz + 11, sand);
            setInChunk(chunk, minX, minZ, bx + 11, sy + 1, bz + 13 + s, sand);
        }
    }

    // Reference image-37: floating grass/dirt cubes and monochrome white/green/sand stairs in pitch void
    private static void placeFloatingVoidCubes(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState grass = ModBlocks.ITS_NOT_GRASS.get().defaultBlockState();
        BlockState dirt = ModBlocks.ITS_NOT_DIRT.get().defaultBlockState();
        BlockState white = ModBlocks.ITS_NOT_WOOL.get().defaultBlockState();
        BlockState leaves = ModBlocks.ITS_NOT_LEAVES.get().defaultBlockState();
        BlockState sand = ModBlocks.ITS_NOT_SANDSTONE.get().defaultBlockState();
        BlockState dark = ModBlocks.ITS_NOT_COBBLESTONE.get().defaultBlockState();

        int hShift = Math.floorMod(sx * 3 + sz * 5, 4);

        // Floating 3x3 grass/dirt cube
        for (int x = 10; x <= 13; x++) {
            for (int z = 10; z <= 13; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 2 + hShift, bz + z, dirt);
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 3 + hShift, bz + z, grass);
            }
        }

        // Floating white stairs leading nowhere
        for (int s = 0; s < 5; s++) {
            setInChunk(chunk, minX, minZ, bx + 19, FLOOR_Y + 1 + s, bz + 10 + s, white);
            setInChunk(chunk, minX, minZ, bx + 20, FLOOR_Y + 1 + s, bz + 10 + s, white);
        }

        // Green & sandstone L-platform floating at opposite corner
        for (int s = 0; s < 4; s++) {
            setInChunk(chunk, minX, minZ, bx + 9 + s, FLOOR_Y + 4, bz + 21, leaves);
            setInChunk(chunk, minX, minZ, bx + 9, FLOOR_Y + 4 + s, bz + 21 + s, sand);
        }

        // Shadowy monolith pillar in corner of sector
        for (int dy = -6; dy <= 14; dy++) {
            for (int dx = 24; dx <= 25; dx++) {
                for (int dz = 24; dz <= 25; dz++) {
                    setInChunk(chunk, minX, minZ, bx + dx, FLOOR_Y + dy, bz + dz, dark);
                }
            }
        }
    }

    // Reference image-38: distorted fever-dream house with glowing yellow ceiling cutouts, lime floor, and rare red bed
    private static void placeFeverHouse(ChunkAccess chunk, int minX, int minZ, int bx, int bz, boolean hasBed) {
        BlockState wall = ModBlocks.ITS_NOT_STONE.get().defaultBlockState();
        BlockState planks = ModBlocks.ITS_NOT_PLANKS.get().defaultBlockState();
        BlockState lime = ModBlocks.ITS_NOT_LIME_CONCRETE.get().defaultBlockState();
        BlockState yellow = ModBlocks.ITS_NOT_GLOWSTONE.get().defaultBlockState();
        BlockState glass = ModBlocks.ITS_NOT_GLASS.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int x = 9; x <= 23; x++) {
            for (int z = 9; z <= 23; z++) {
                int wx = bx + x;
                int wz = bz + z;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, lime);

                boolean border = (x == 9 || x == 23 || z == 9 || z == 23);
                boolean door = ((x == 16 && (z == 9 || z == 23)) || (z == 16 && (x == 9 || x == 23)));
                boolean awkwardInnerWall = (x == 13 && z >= 12 && z <= 18 && z != 15);
                for (int dy = 1; dy <= 7; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (dy == 7) {
                        boolean yellowWindow = ((x >= 11 && x <= 13) || (x >= 19 && x <= 21))
                                && ((z >= 11 && z <= 13) || (z >= 19 && z <= 21));
                        setInChunk(chunk, minX, minZ, wx, wy, wz, yellowWindow ? yellow : wall);
                    } else if (border && !(door && dy <= 3)) {
                        if (dy == 3 && (x == 11 || z == 11)) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, glass);
                        } else if (dy == 5 && (x == 21 || z == 21)) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, yellow);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, (dy % 2 == 0) ? wall : planks);
                        }
                    } else if (awkwardInnerWall && dy <= 5) {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, planks);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                    }
                }
            }
        }

        // Misplaced floating door-frame block & crooked staircase
        setInChunk(chunk, minX, minZ, bx + 19, FLOOR_Y + 1, bz + 12, ModBlocks.ITS_NOT_SANDSTONE.get().defaultBlockState());
        setInChunk(chunk, minX, minZ, bx + 20, FLOOR_Y + 2, bz + 12, ModBlocks.ITS_NOT_SANDSTONE.get().defaultBlockState());

        if (hasBed) {
            BlockState foot = ModBlocks.VOIDCRAFT_RED_BED.get().defaultBlockState()
                    .setValue(VoidcraftRedBedBlock.FACING, Direction.EAST)
                    .setValue(VoidcraftRedBedBlock.PART, BedPart.FOOT);
            BlockState head = ModBlocks.VOIDCRAFT_RED_BED.get().defaultBlockState()
                    .setValue(VoidcraftRedBedBlock.FACING, Direction.EAST)
                    .setValue(VoidcraftRedBedBlock.PART, BedPart.HEAD);
            setInChunk(chunk, minX, minZ, bx + 16, FLOOR_Y + 1, bz + 16, foot);
            setInChunk(chunk, minX, minZ, bx + 17, FLOOR_Y + 1, bz + 16, head);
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
            states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Voidcraft");
    }
}
