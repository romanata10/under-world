package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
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
 * The Office?: an endless glass-and-marble office block from the late 90s — white
 * columns, floor-to-ceiling windows, mezzanines, marble slabs and blue monitor glare.
 * Everything here is listened to, never seen, by worker.
 */
public class OfficeChunkGenerator extends ChunkGenerator {
    public static final Codec<OfficeChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, OfficeChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int CEILING_Y = FLOOR_Y + 13;
    public static final int SECTOR_SIZE = 48;
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;

    public static final int OFFICE_SECTOR_X = 1;
    public static final int OFFICE_SECTOR_Z = 0;

    public OfficeChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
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

    private static int sectorVariant(int sx, int sz) {
        if (sx == 0 && sz == 0) return 0; // open lobby with marble floor
        if (sx == OFFICE_SECTOR_X && sz == OFFICE_SECTOR_Z) return 1; // worker's office
        return Math.floorMod(sx * 5 + sz * 11, 3);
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
                int variant = sectorVariant(sx, sz);

                placeFloor(chunk, minX, minZ, bx, bz, variant);
                placeOuterWalls(chunk, minX, minZ, bx, bz, sx, sz);
                switch (variant) {
                    case 0 -> placeLobby(chunk, minX, minZ, bx, bz);
                    case 1 -> placeWorkerOffice(chunk, minX, minZ, bx, bz);
                    default -> placeOpenPlanFloor(chunk, minX, minZ, bx, bz, sx, sz);
                }
            }
        }
    }

    private static void placeFloor(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int variant) {
        int tileSize = (variant == 0) ? 8 : 12;
        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                int segX = Math.floorDiv(x, tileSize);
                int segZ = Math.floorDiv(z, tileSize);
                BlockState state;
                if (variant == 0) {
                    // Glossy blue marble like the reference lobby
                    state = Math.floorMod(segX * 3 + segZ * 5, 4) == 0
                            ? Blocks.POLISHED_DIORITE.defaultBlockState()
                            : ModBlocks.OFFICE_FLOOR_TILE.get().defaultBlockState();
                } else if (variant == 1) {
                    state = Math.floorMod(segX + segZ, 2) == 0
                            ? Blocks.POLISHED_ANDESITE.defaultBlockState()
                            : Blocks.STONE_BRICKS.defaultBlockState();
                } else {
                    state = Math.floorMod(segX * 2 + segZ, 3) == 0
                            ? Blocks.WHITE_TERRACOTTA.defaultBlockState()
                            : Blocks.SMOOTH_STONE.defaultBlockState();
                }
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, state);
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y - 1, bz + z, Blocks.STONE.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + x, CEILING_Y, bz + z,
                        ModBlocks.OFFICE_CEILING_TILE.get().defaultBlockState());
                for (int dy = 1; dy < CEILING_Y - FLOOR_Y; dy++) {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + z, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    /** Outer glass curtain walls with structural columns every 8 blocks. */
    private static void placeOuterWalls(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState glass = ModBlocks.OFFICE_GLASS_WALL.get().defaultBlockState();
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState slab = Blocks.QUARTZ_SLAB.defaultBlockState();

        for (int i = 0; i < SECTOR_SIZE; i++) {
            for (int side = 0; side < 4; side++) {
                int x = switch (side) {
                    case 0 -> i;
                    case 1 -> i;
                    case 2 -> 0;
                    default -> SECTOR_SIZE - 1;
                };
                int z = switch (side) {
                    case 0 -> 0;
                    case 1 -> SECTOR_SIZE - 1;
                    case 2 -> i;
                    default -> i;
                };
                int wx = bx + x;
                int wz = bz + z;
                boolean column = (i % 8 == 0);
                for (int dy = 1; dy <= CEILING_Y - FLOOR_Y; dy++) {
                    if (column) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, white);
                    } else if (dy <= 2 || dy >= CEILING_Y - FLOOR_Y - 1) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, slab);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, glass);
                    }
                }
            }
        }
    }

    // image-50/54 vibes: tall open lobby with white columns, glass and blue marble
    private static void placeLobby(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();

        for (int cx = 8; cx <= 40; cx += 16) {
            for (int cz = 8; cz <= 40; cz += 16) {
                for (int dx = 0; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 1; dz++) {
                        for (int dy = 1; dy < CEILING_Y - FLOOR_Y; dy++) {
                            setInChunk(chunk, minX, minZ, bx + cx + dx, FLOOR_Y + dy, bz + cz + dz,
                                    dy % 6 == 0 ? white : quartz);
                        }
                    }
                }
            }
        }
        // Black cubic lounge seating around a glass table
        for (int x = 22; x <= 28; x++) {
            for (int z = 22; z <= 28; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, Blocks.BLACK_CONCRETE.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + z, Blocks.AIR.defaultBlockState());
            }
        }
        setInChunk(chunk, minX, minZ, bx + 24, FLOOR_Y + 2, bz + 24, Blocks.GLASS.defaultBlockState());
        setInChunk(chunk, minX, minZ, bx + 25, FLOOR_Y + 2, bz + 24, Blocks.GLASS.defaultBlockState());
        // Mezzanine band with white railing
        for (int x = 0; x < SECTOR_SIZE; x++) {
            for (int z = 0; z < SECTOR_SIZE; z++) {
                if (x % 16 < 3 || z % 16 < 3) {
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 7, bz + z, Blocks.SMOOTH_QUARTZ.defaultBlockState());
                    setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 8, bz + z, Blocks.WHITE_STAINED_GLASS_PANE.defaultBlockState());
                }
            }
        }
        // The only way out: the same blue screen that brought you here, mounted on
        // the lobby wall. Touching it spits you back into Sky City.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                setInChunk(chunk, minX, minZ, bx + 24 + dx, FLOOR_Y + dy, bz + 4,
                        ModBlocks.OFFICE_PORTAL.get().defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 4; dy++) {
                if (Math.abs(dx) <= 1 && dy >= 1 && dy <= 3) {
                    continue;
                }
                setInChunk(chunk, minX, minZ, bx + 24 + dx, FLOOR_Y + dy, bz + 3,
                        Blocks.BLACK_CONCRETE.defaultBlockState());
            }
        }
        setInChunk(chunk, minX, minZ, bx + 24, FLOOR_Y + 5, bz + 4,
                Blocks.REDSTONE_LAMP.defaultBlockState());

        // Monitor-blue glow strips along the ceiling
        for (int x = 0; x < SECTOR_SIZE; x += 6) {
            setInChunk(chunk, minX, minZ, bx + x, CEILING_Y - 1, bz + 12, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, CEILING_Y - 1, bz + 36, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
        }
    }

    private static void placeOpenPlanFloor(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState desk = ModBlocks.OFFICE_DESK.get().defaultBlockState();
        BlockState monitor = ModBlocks.OFFICE_MONITOR.get().defaultBlockState();
        BlockState dark = Blocks.GRAY_CONCRETE.defaultBlockState();

        // Rows of identical desks with dead monitors
        for (int x = 6; x < SECTOR_SIZE - 6; x += 10) {
            for (int z = 6; z < SECTOR_SIZE - 6; z += 10) {
                for (int dx = 0; dx <= 3; dx++) {
                    for (int dz = 0; dz <= 2; dz++) {
                        setInChunk(chunk, minX, minZ, bx + x + dx, FLOOR_Y + 1, bz + z + dz, desk);
                    }
                }
                setInChunk(chunk, minX, minZ, bx + x + 1, FLOOR_Y + 2, bz + z + 1, monitor);
                setInChunk(chunk, minX, minZ, bx + x + 1, FLOOR_Y + 1, bz + z + 4, dark);
                setInChunk(chunk, minX, minZ, bx + x + 2, FLOOR_Y + 1, bz + z + 4, dark);
            }
        }
        // Half-height partition walls making the floor plan feel wrong
        int variant = Math.floorMod(sx * 3 + sz * 7, 3);
        for (int i = 4; i < SECTOR_SIZE - 4; i++) {
            for (int dy = 1; dy <= 4; dy++) {
                BlockState partition = ModBlocks.OFFICE_PARTITION.get().defaultBlockState();
                BlockState glassWall = ModBlocks.OFFICE_GLASS_WALL.get().defaultBlockState();
                if (variant == 0 && i >= 12 && i <= 30) {
                    setInChunk(chunk, minX, minZ, bx + i, FLOOR_Y + dy, bz + 18, partition);
                } else if (variant == 1 && i >= 16 && i <= 36) {
                    setInChunk(chunk, minX, minZ, bx + 26, FLOOR_Y + dy, bz + i, partition);
                } else if (variant == 2 && i >= 20 && i <= 34) {
                    setInChunk(chunk, minX, minZ, bx + i, FLOOR_Y + dy, bz + 30, glassWall);
                }
            }
        }
    }

    /** worker's office: cable salad, a lone desk and the rare lore chest. */
    private static void placeWorkerOffice(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState dark = Blocks.GRAY_CONCRETE.defaultBlockState();
        BlockState desk = ModBlocks.OFFICE_DESK.get().defaultBlockState();

        for (int x = 12; x <= 36; x++) {
            for (int z = 12; z <= 36; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y, bz + z, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
            }
        }
        for (int dy = 1; dy <= 6; dy++) {
            BlockState part = ModBlocks.OFFICE_PARTITION.get().defaultBlockState();
            for (int x = 12; x <= 36; x++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 12, dy <= 2 ? part : Blocks.WHITE_CONCRETE.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + dy, bz + 36, dy <= 2 ? part : Blocks.WHITE_CONCRETE.defaultBlockState());
            }
            for (int z = 12; z <= 36; z++) {
                setInChunk(chunk, minX, minZ, bx + 12, FLOOR_Y + dy, bz + z, dy <= 2 ? part : Blocks.WHITE_CONCRETE.defaultBlockState());
                setInChunk(chunk, minX, minZ, bx + 36, FLOOR_Y + dy, bz + z, dy <= 2 ? part : Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        for (int x = 13; x <= 35; x++) {
            for (int z = 13; z <= 35; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 6, bz + z, Blocks.WHITE_CONCRETE.defaultBlockState());
            }
        }
        // Doorway back out toward the lobby
        for (int dy = 1; dy <= 3; dy++) {
            for (int z = 23; z <= 25; z++) {
                setInChunk(chunk, minX, minZ, bx + 12, FLOOR_Y + dy, bz + z, Blocks.AIR.defaultBlockState());
            }
        }
        // The desk, the chair and the wall of dead monitors
        for (int x = 22; x <= 26; x++) {
            for (int z = 20; z <= 22; z++) {
                setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 1, bz + z, desk);
            }
        }
        for (int x = 22; x <= 27; x++) {
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 34,
                    ModBlocks.OFFICE_MONITOR.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 3, bz + 34,
                    ModBlocks.OFFICE_MONITOR.get().defaultBlockState());
            setInChunk(chunk, minX, minZ, bx + x, FLOOR_Y + 2, bz + 33, dark);
        }
        // Tangle of cable blocks across the floor
        for (int i = 0; i < 26; i++) {
            int cx = 14 + Math.floorMod(i * 7, 22);
            int cz = 14 + Math.floorMod(i * 11, 22);
            setInChunk(chunk, minX, minZ, bx + cx, FLOOR_Y + 1, bz + cz, Blocks.LIGHT_BLUE_CARPET.defaultBlockState());
        }
        // Ceiling light over the desk
        setInChunk(chunk, minX, minZ, bx + 24, FLOOR_Y + 5, bz + 21, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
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
        info.add("Under World: The Office?");
    }
}
