package com.underworld.mod.world.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.underworld.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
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
 * Infinite Caves: endless underground cavern network between bedrock ceiling (Y=127)
 * and bedrock floor (Y=-64), filled with vanilla ores and rare wooden mining rooms
 * whose tall ladder shaft leads up to a portal into Old City.
 */
public class InfiniteCavesChunkGenerator extends ChunkGenerator {
    public static final Codec<InfiniteCavesChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, InfiniteCavesChunkGenerator::new)
    );

    public static final int MIN_Y = -64;
    public static final int ROOF_Y = 127;
    public static final int SPAWN_X = 8;
    public static final int SPAWN_Y = 42;
    public static final int SPAWN_Z = 8;
    private static final int EXIT_SECTOR_SIZE = 96;

    public InfiniteCavesChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static boolean isCaveAir(int wx, int wy, int wz) {
        if (wy <= MIN_Y + 1 || wy >= ROOF_Y - 1) {
            return false;
        }
        // Safe spawn cavern around (8, 42, 8)
        double dxSpawn = wx - SPAWN_X;
        double dySpawn = (wy - (SPAWN_Y + 2)) * 1.35D;
        double dzSpawn = wz - SPAWN_Z;
        if (dxSpawn * dxSpawn + dySpawn * dySpawn + dzSpawn * dzSpawn <= 9.0D * 9.0D && wy >= SPAWN_Y - 1) {
            return true;
        }

        // Keep roof and floor buffers solid near bedrock
        if (wy <= MIN_Y + 3 || wy >= ROOF_Y - 4) {
            return false;
        }

        // Large cavern chambers + winding tunnel network
        double x = wx * 0.048D;
        double y = wy * 0.068D;
        double z = wz * 0.048D;

        double tunnelA = Math.sin(x + Math.cos(z * 1.13D + y * 0.7D))
                + Math.cos(y * 1.25D + Math.sin(x * 0.87D - z * 0.91D));
        double tunnelB = Math.sin(z * 1.19D - Math.sin(x * 0.93D) + y * 0.85D)
                + Math.cos(x * 0.77D + y * 1.41D);

        if (Math.abs(tunnelA) + Math.abs(tunnelB) < 1.18D) {
            return true;
        }

        double chamber = Math.sin(wx * 0.024D) * Math.cos(wz * 0.024D)
                + 0.65D * Math.sin(wy * 0.045D + wx * 0.017D - wz * 0.019D)
                + 0.35D * Math.cos((wx + wz) * 0.031D);
        return chamber > 0.76D;
    }

    private static int hash3(int x, int y, int z) {
        int h = x * 374761393 + y * 668265263 + z * 2147483647;
        h = (h ^ (h >> 13)) * 1274126177;
        return h ^ (h >> 16);
    }

    private static BlockState pickSolidBlock(int wx, int wy, int wz) {
        if (wy <= MIN_Y) {
            return Blocks.BEDROCK.defaultBlockState();
        }
        if (wy >= ROOF_Y) {
            return Blocks.BEDROCK.defaultBlockState();
        }

        boolean deepslateZone = wy < -3 || (wy <= 3 && ((hash3(wx, wy, wz) & 3) < (3 - wy) / 2));

        // 2x2x2 clustered ore veins for authentic cave mining
        int vx = Math.floorDiv(wx, 2);
        int vy = Math.floorDiv(wy, 2);
        int vz = Math.floorDiv(wz, 2);
        int veinHash = hash3(vx, vy, vz);
        int veinRoll = Math.floorMod(veinHash, 1000);
        int cellHash = hash3(wx, wy, wz);

        if ((cellHash & 3) != 0) { // ~75% fill inside 2x2x2 vein clusters
            if (veinRoll < 26 && wy > -4) {
                return deepslateZone ? Blocks.DEEPSLATE_COAL_ORE.defaultBlockState() : Blocks.COAL_ORE.defaultBlockState();
            }
            if (veinRoll >= 26 && veinRoll < 48 && wy > -24 && wy < 105) {
                return deepslateZone ? Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState() : Blocks.COPPER_ORE.defaultBlockState();
            }
            if (veinRoll >= 48 && veinRoll < 74) {
                return deepslateZone ? Blocks.DEEPSLATE_IRON_ORE.defaultBlockState() : Blocks.IRON_ORE.defaultBlockState();
            }
            if (veinRoll >= 74 && veinRoll < 86 && wy < 36) {
                return deepslateZone ? Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState() : Blocks.GOLD_ORE.defaultBlockState();
            }
            if (veinRoll >= 86 && veinRoll < 98 && wy < 18) {
                return deepslateZone ? Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState() : Blocks.REDSTONE_ORE.defaultBlockState();
            }
            if (veinRoll >= 98 && veinRoll < 106 && wy > -36 && wy < 32) {
                return deepslateZone ? Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState() : Blocks.LAPIS_ORE.defaultBlockState();
            }
            if (veinRoll >= 106 && veinRoll < 113 && wy < 16) {
                return deepslateZone ? Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState();
            }
            if (veinRoll >= 113 && veinRoll < 116 && wy > -12) {
                return deepslateZone ? Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState() : Blocks.EMERALD_ORE.defaultBlockState();
            }
        }

        // Stone pockets
        int pocketRoll = Math.floorMod(hash3(Math.floorDiv(wx, 4), Math.floorDiv(wy, 4), Math.floorDiv(wz, 4)), 64);
        if (pocketRoll < 3) return Blocks.GRAVEL.defaultBlockState();
        if (!deepslateZone) {
            if (pocketRoll == 4 || pocketRoll == 5) return Blocks.ANDESITE.defaultBlockState();
            if (pocketRoll == 6) return Blocks.DIORITE.defaultBlockState();
            if (pocketRoll == 7) return Blocks.GRANITE.defaultBlockState();
            return Blocks.STONE.defaultBlockState();
        } else {
            if (pocketRoll == 4 || pocketRoll == 5) return Blocks.TUFF.defaultBlockState();
            return Blocks.DEEPSLATE.defaultBlockState();
        }
    }

    private static boolean hasExitRoomInSector(int sx, int sz) {
        if (sx == 1 && sz == 0) {
            return true; // Discoverable first wooden ladder room near (128, 42, 48)
        }
        if (sx == 0 && sz == 0) {
            return false;
        }
        return Math.floorMod(sx * 7 + sz * 13, 11) == 0;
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
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return -52;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState caveAir = Blocks.CAVE_AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                for (int wy = MIN_Y; wy <= ROOF_Y; wy++) {
                    pos.set(lx, wy, lz);
                    if (isCaveAir(wx, wy, wz)) {
                        chunk.setBlockState(pos, caveAir, false);
                    } else {
                        chunk.setBlockState(pos, pickSolidBlock(wx, wy, wz), false);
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
        int maxX = minX + 15;
        int maxZ = minZ + 15;

        // Ensure small wooden entry frame + torch in the spawn cavern
        if (minX <= SPAWN_X && maxX >= SPAWN_X && minZ <= SPAWN_Z && maxZ >= SPAWN_Z) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    setInChunk(chunk, minX, minZ, SPAWN_X + dx, SPAWN_Y - 1, SPAWN_Z + dz, Blocks.COBBLESTONE.defaultBlockState());
                }
            }
            setInChunk(chunk, minX, minZ, SPAWN_X + 2, SPAWN_Y, SPAWN_Z, Blocks.TORCH.defaultBlockState());
        }

        // Rare wooden rooms with a tall ladder shaft ascending to Old City
        int sx0 = Math.floorDiv(minX, EXIT_SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(maxX, EXIT_SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, EXIT_SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(maxZ, EXIT_SECTOR_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                if (hasExitRoomInSector(sx, sz)) {
                    int cx = sx * EXIT_SECTOR_SIZE + 48;
                    int cz = sz * EXIT_SECTOR_SIZE + 48;
                    placeWoodenExitRoom(chunk, minX, minZ, cx, cz);
                }
            }
        }
    }

    private static void placeWoodenExitRoom(ChunkAccess chunk, int minX, int minZ, int cx, int cz) {
        if (cx + 10 < minX || cx - 10 >= minX + 16 || cz + 10 < minZ || cz - 10 >= minZ + 16) {
            return;
        }
        int baseY = 40;
        int topY = 82;

        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH);
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();
        BlockState portal = ModBlocks.CAVES_OLD_CITY_PORTAL.get().defaultBlockState();

        // Carve short cave approach corridors from the 4 sides so caves always intersect the room
        for (int d = -9; d <= 9; d++) {
            for (int w = -1; w <= 1; w++) {
                for (int y = baseY + 1; y <= baseY + 3; y++) {
                    setInChunk(chunk, minX, minZ, cx + d, y, cz + w, air);
                    setInChunk(chunk, minX, minZ, cx + w, y, cz + d, air);
                }
                setInChunk(chunk, minX, minZ, cx + d, baseY, cz + w, Blocks.COBBLESTONE.defaultBlockState());
                setInChunk(chunk, minX, minZ, cx + w, baseY, cz + d, Blocks.COBBLESTONE.defaultBlockState());
            }
        }

        // Main 11x7x11 wooden miners' room
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                setInChunk(chunk, minX, minZ, wx, baseY, wz, planks);
                boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                boolean corner = Math.abs(dx) == 5 && Math.abs(dz) == 5;
                boolean doorway = (Math.abs(dx) <= 1 && Math.abs(dz) == 5) || (Math.abs(dz) <= 1 && Math.abs(dx) == 5);
                for (int dy = 1; dy <= 5; dy++) {
                    int wy = baseY + dy;
                    if (edge) {
                        if (corner) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, log);
                        } else if (doorway && dy <= 3) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, planks);
                        }
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                    }
                }
                if (Math.abs(dx) > 2 || Math.abs(dz) > 2) {
                    setInChunk(chunk, minX, minZ, wx, baseY + 6, wz, planks);
                }
            }
        }

        // Wooden support fence posts & lantern inside room
        setInChunk(chunk, minX, minZ, cx - 3, baseY + 1, cz - 3, fence);
        setInChunk(chunk, minX, minZ, cx + 3, baseY + 1, cz - 3, fence);
        setInChunk(chunk, minX, minZ, cx - 3, baseY + 1, cz + 3, fence);
        setInChunk(chunk, minX, minZ, cx + 3, baseY + 1, cz + 3, fence);
        setInChunk(chunk, minX, minZ, cx - 3, baseY + 5, cz - 3, Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, cx + 3, baseY + 5, cz + 3, Blocks.LANTERN.defaultBlockState());

        // Tall vertical wooden ladder shaft ascending from room center to top loft (baseY+1 .. topY)
        for (int wy = baseY + 1; wy <= topY; wy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int wx = cx + dx;
                    int wz = cz + dz;
                    boolean sEdge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    boolean sCorner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    boolean bottomEntry = wy <= baseY + 3 && dz == -2 && Math.abs(dx) <= 1;
                    if (sEdge) {
                        if (bottomEntry) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, sCorner ? log : planks);
                        }
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, air);
                    }
                }
            }
            // Central support column + ladder climbing up on North side (dz = -1)
            setInChunk(chunk, minX, minZ, cx, wy, cz, log);
            setInChunk(chunk, minX, minZ, cx, wy, cz - 1, ladder);
            if (wy % 10 == 0) {
                setInChunk(chunk, minX, minZ, cx + 1, wy, cz + 1, Blocks.TORCH.defaultBlockState());
            }
        }

        // Top loft landing & portal frame leading into Old City (wy = topY .. topY+5)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                boolean hole = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && !(dx == 0 && dz == 0));
                setInChunk(chunk, minX, minZ, wx, topY, wz, hole ? air : planks);
                boolean e = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                for (int dy = 1; dy <= 5; dy++) {
                    if (dy == 5) {
                        setInChunk(chunk, minX, minZ, wx, topY + dy, wz, planks);
                    } else if (e) {
                        setInChunk(chunk, minX, minZ, wx, topY + dy, wz,
                                (Math.abs(dx) == 3 && Math.abs(dz) == 3) ? log : planks);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, topY + dy, wz, air);
                    }
                }
            }
        }
        setInChunk(chunk, minX, minZ, cx, topY, cz - 1, ladder);

        // Old City portal on the South wall of the top loft (dz = 2, dx = -1..1)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 1; dy <= 3; dy++) {
                setInChunk(chunk, minX, minZ, cx + dx, topY + dy, cz + 2, portal);
            }
        }
        setInChunk(chunk, minX, minZ, cx - 2, topY + 2, cz + 1, Blocks.LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, cx + 2, topY + 2, cz + 1, Blocks.LANTERN.defaultBlockState());
    }

    private static void setInChunk(ChunkAccess chunk, int minX, int minZ, int wx, int wy, int wz, BlockState state) {
        int lx = wx - minX;
        int lz = wz - minZ;
        if (lx >= 0 && lx < 16 && lz >= 0 && lz < 16 && wy >= MIN_Y && wy <= ROOF_Y) {
            chunk.setBlockState(new BlockPos(lx, wy, lz), state, false);
        }
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return SPAWN_Y;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        int minY = level.getMinBuildHeight();
        BlockState[] column = new BlockState[height];
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y > ROOF_Y) {
                column[i] = Blocks.AIR.defaultBlockState();
            } else if (isCaveAir(x, y, z)) {
                column[i] = Blocks.CAVE_AIR.defaultBlockState();
            } else {
                column[i] = pickSolidBlock(x, y, z);
            }
        }
        return new NoiseColumn(minY, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Infinite Caves");
    }
}
