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

public class WindOceanChunkGenerator extends ChunkGenerator {
    public static final int SEA_LEVEL = 63;
    public static final int ABYSS_FLOOR = -52;

    public static final Codec<WindOceanChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, WindOceanChunkGenerator::new)
    );

    public WindOceanChunkGenerator(BiomeSource biomeSource) {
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
        return 384;
    }

    @Override
    public int getSeaLevel() {
        return SEA_LEVEL;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structureManager, ChunkAccess chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState bedrock = Blocks.BEDROCK.defaultBlockState();
        BlockState abyss = Blocks.BLACK_CONCRETE.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                pos.set(lx, -64, lz);
                chunk.setBlockState(pos, bedrock, false);
                for (int y = -63; y <= ABYSS_FLOOR; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, abyss, false);
                }
                for (int y = ABYSS_FLOOR + 1; y <= SEA_LEVEL; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, water, false);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
        int cx = chunk.getPos().x;
        int cz = chunk.getPos().z;
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();

        // Oil Rig landmark strictly checked per chunk around (144, 0) + every 32 chunks
        int rigSectorX = Math.floorDiv(cx, 32) * 32 + 9;
        int rigSectorZ = Math.floorDiv(cz, 32) * 32;
        if (Math.abs(cx - rigSectorX) <= 1 && Math.abs(cz - rigSectorZ) <= 1) {
            placeOilRigInChunk(chunk, minX, minZ, new BlockPos(rigSectorX * 16 + 8, SEA_LEVEL, rigSectorZ * 16 + 8));
        }

        // Underwater Coral Hill + Abandoned Air-Filled Ruin with Coral Reef Portal around (72, 72) + every 32 chunks
        int reefSectorX = Math.floorDiv(cx, 32) * 32 + 4;
        int reefSectorZ = Math.floorDiv(cz, 32) * 32 + 4;
        if (Math.abs(cx - reefSectorX) <= 2 && Math.abs(cz - reefSectorZ) <= 2) {
            placeCoralHillAndRuinInChunk(chunk, minX, minZ, reefSectorX * 16 + 8, reefSectorZ * 16 + 8);
        }

        // Do not obstruct spawn boat landing (chunk 0, 0)
        if (cx == 0 && cz == 0) {
            return;
        }

        // Regular grid of offshore wind turbines (check nearby turbine grid cell so blades clip cleanly at chunk edges!)
        for (int tcx = cx - 1; tcx <= cx + 1; tcx++) {
            for (int tcz = cz - 1; tcz <= cz + 1; tcz++) {
                if (Math.floorMod(tcx, 3) == 1 && Math.floorMod(tcz, 3) == 1
                        && !(Math.abs(tcx - rigSectorX) <= 1 && Math.abs(tcz - rigSectorZ) <= 1)
                        && !(Math.abs(tcx - reefSectorX) <= 2 && Math.abs(tcz - reefSectorZ) <= 2)) {
                    placeOffshoreTurbineInChunk(chunk, minX, minZ,
                            new BlockPos(tcx * 16 + 8, SEA_LEVEL, tcz * 16 + 8), tcx, tcz);
                }
            }
        }
    }

    private static void placeCoralHillAndRuinInChunk(ChunkAccess chunk, int minX, int minZ, int centerX, int centerZ) {
        final int peakY = 50;
        final int outerRadius = 29;
        final int plateauRadius = 12;

        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        BlockState limestone = ModBlocks.CORAL_LIMESTONE.get().defaultBlockState();
        BlockState glowCoral = ModBlocks.GLOW_CORAL_BLOCK.get().defaultBlockState();
        BlockState crimsonCoral = ModBlocks.CRIMSON_CORAL_BLOCK.get().defaultBlockState();
        BlockState abyssCoral = ModBlocks.ABYSS_CORAL_BLOCK.get().defaultBlockState();
        BlockState tubePlant = ModBlocks.CORAL_TUBE_PLANT.get().defaultBlockState();
        BlockState anemone = ModBlocks.REEF_ANEMONE.get().defaultBlockState();
        BlockState kelpPlant = ModBlocks.ABYSSAL_KELP_PLANT.get().defaultBlockState();

        // 1. Massive underwater hill rising from the abyss (-52) up to a coral-covered summit plateau (Y=50)
        for (int lx = 0; lx < 16; lx++) {
            int wx = minX + lx;
            int dx = wx - centerX;
            if (Math.abs(dx) > outerRadius) continue;

            for (int lz = 0; lz < 16; lz++) {
                int wz = minZ + lz;
                int dz = wz - centerZ;
                if (Math.abs(dz) > outerRadius) continue;

                double dist = Math.hypot(dx, dz);
                if (dist > outerRadius) continue;

                int topY;
                if (dist <= plateauRadius) {
                    topY = peakY;
                } else {
                    double t = (dist - plateauRadius) / (outerRadius - plateauRadius);
                    double smooth = 1.0D - (t * t * (3.0D - 2.0D * t));
                    double wobble = Math.sin(wx * 0.25D) * Math.cos(wz * 0.25D) * 2.5D;
                    topY = (int) Math.round(ABYSS_FLOOR + (peakY - ABYSS_FLOOR) * smooth + wobble * (1.0D - t * 0.5D));
                    topY = Mth.clamp(topY, ABYSS_FLOOR + 1, peakY);
                }

                long h = hash2(wx * 31 + 3, wz * 17 + 9);
                for (int y = ABYSS_FLOOR + 1; y <= topY; y++) {
                    BlockState fill;
                    if (y < topY - 4) {
                        fill = y < 0 ? deepslate : stone;
                    } else if (y < topY) {
                        fill = limestone;
                    } else if (topY >= 36) {
                        int pick = (int) Math.floorMod(h, 7);
                        fill = switch (pick) {
                            case 0, 1 -> limestone;
                            case 2 -> glowCoral;
                            case 3 -> crimsonCoral;
                            case 4 -> abyssCoral;
                            case 5 -> Blocks.BRAIN_CORAL_BLOCK.defaultBlockState();
                            default -> Blocks.TUBE_CORAL_BLOCK.defaultBlockState();
                        };
                    } else {
                        fill = stone;
                    }
                    chunk.setBlockState(new BlockPos(lx, y, lz), fill, false);
                }

                // Grow colorful coral spires and waterlogged plants around the ruin (dist >= 6)
                if (dist >= 6.0D && topY >= 36 && topY < SEA_LEVEL - 3) {
                    int spireRoll = (int) Math.floorMod(h >> 4, 29);
                    if (spireRoll == 0) {
                        int sh = 3 + (int) Math.floorMod(h >> 9, 6);
                        BlockState body = switch ((int) Math.floorMod(h >> 12, 3)) {
                            case 0 -> crimsonCoral;
                            case 1 -> abyssCoral;
                            default -> glowCoral;
                        };
                        for (int dy = 1; dy <= sh && topY + dy <= SEA_LEVEL - 3; dy++) {
                            chunk.setBlockState(new BlockPos(lx, topY + dy, lz),
                                    dy == sh ? glowCoral : body, false);
                        }
                    } else {
                        int plantRoll = (int) Math.floorMod(h >> 6, 13);
                        BlockPos plantPos = new BlockPos(lx, topY + 1, lz);
                        if (plantRoll <= 1) chunk.setBlockState(plantPos, tubePlant, false);
                        else if (plantRoll == 2) chunk.setBlockState(plantPos, anemone, false);
                        else if (plantRoll == 3) chunk.setBlockState(plantPos, kelpPlant, false);
                    }
                }
            }
        }

        // 2. Small abandoned sealed building on top of the hill with DRY AIR inside + Coral Reef Portal!
        // Footprint: dx in [-4..4], dz in [-4..4], floor Y = 50, air interior Y = 51..54, roof Y = 55
        BlockState mossyBrick = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState crackedBrick = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        BlockState prismarine = Blocks.DARK_PRISMARINE.defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int wx = centerX + dx;
                int wz = centerZ + dz;
                long bh = hash2(wx * 7, wz * 13);

                // Solid floor at Y = 50
                setInChunk(chunk, minX, minZ, wx, peakY, wz,
                        (Math.abs(dx) == 4 || Math.abs(dz) == 4) ? prismarine : limestone);

                // Clear airtight interior Y = 51..54
                for (int dy = peakY + 1; dy <= peakY + 4; dy++) {
                    boolean isWall = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                    if (!isWall) {
                        setInChunk(chunk, minX, minZ, wx, dy, wz, air);
                        continue;
                    }
                    // Corners
                    if (Math.abs(dx) == 4 && Math.abs(dz) == 4) {
                        setInChunk(chunk, minX, minZ, wx, dy, wz, prismarine);
                        continue;
                    }
                    // Sealed glass viewing windows on North, South, East walls
                    boolean isWindow = (dy == peakY + 2 || dy == peakY + 3)
                            && ((Math.abs(dz) == 4 && Math.abs(dx) <= 1)
                            || (dx == 4 && Math.abs(dz) <= 1));
                    if (isWindow) {
                        setInChunk(chunk, minX, minZ, wx, dy, wz, glass);
                    } else if (dx == -4 && dz == 0 && (dy == peakY + 1 || dy == peakY + 2)) {
                        // Doorway placeholder — oak door will keep the water out!
                        setInChunk(chunk, minX, minZ, wx, dy, wz, air);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, dy, wz,
                                Math.floorMod(bh + dy, 3) == 0 ? crackedBrick : mossyBrick);
                    }
                }

                // Roof at Y = 55 with slight ruined overhang + glowing coral beacon on top
                BlockState roofBlock = Math.floorMod(bh, 4) == 0 ? crackedBrick : mossyBrick;
                setInChunk(chunk, minX, minZ, wx, peakY + 5, wz, roofBlock);
            }
        }

        // Oak door on West wall (dx = -4, dz = 0, Y = 51..52) sealing the dry room from the ocean
        setInChunk(chunk, minX, minZ, centerX - 4, peakY + 1, centerZ,
                Blocks.OAK_DOOR.defaultBlockState()
                        .setValue(DoorBlock.FACING, Direction.EAST)
                        .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        setInChunk(chunk, minX, minZ, centerX - 4, peakY + 2, centerZ,
                Blocks.OAK_DOOR.defaultBlockState()
                        .setValue(DoorBlock.FACING, Direction.EAST)
                        .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // Beacon sea lantern outside the entrance & lantern inside so players notice the reef ruin from afar
        setInChunk(chunk, minX, minZ, centerX - 5, peakY + 3, centerZ, Blocks.SEA_LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, centerX, peakY + 6, centerZ, glowCoral);
        setInChunk(chunk, minX, minZ, centerX, peakY + 7, centerZ, Blocks.SEA_LANTERN.defaultBlockState());
        setInChunk(chunk, minX, minZ, centerX - 2, peakY + 1, centerZ - 2, Blocks.LANTERN.defaultBlockState());

        // Coral Reef Portal frame & active portal inside the air-filled building (East side, dx = +2)
        for (int dz = -2; dz <= 2; dz++) {
            for (int dy = peakY + 1; dy <= peakY + 4; dy++) {
                boolean border = Math.abs(dz) == 2 || dy == peakY + 4;
                setInChunk(chunk, minX, minZ, centerX + 2, dy, centerZ + dz,
                        border ? glowCoral : ModBlocks.CORAL_REEF_PORTAL.get().defaultBlockState());
            }
        }
    }

    private static long hash2(int x, int z) {
        long h = x * 341873128712L + z * 132897987541L;
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        return h;
    }

    private static void placeOffshoreTurbineInChunk(ChunkAccess chunk, int minX, int minZ, BlockPos waterCenter, int tcx, int tcz) {
        BlockState pillar = ModBlocks.TURBINE_PILLAR.get().defaultBlockState();
        BlockState blade = ModBlocks.TURBINE_BLADE.get().defaultBlockState();

        for (int dy = -12; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    setInChunk(chunk, minX, minZ, waterCenter.getX() + dx, waterCenter.getY() + dy, waterCenter.getZ() + dz,
                            dy <= 0 ? Blocks.GRAY_CONCRETE.defaultBlockState() : pillar);
                }
            }
        }
        for (int dy = 2; dy <= 28; dy++) {
            setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + dy, waterCenter.getZ(), pillar);
            if (dy < 16) {
                setInChunk(chunk, minX, minZ, waterCenter.getX() + 1, waterCenter.getY() + dy, waterCenter.getZ(), pillar);
                setInChunk(chunk, minX, minZ, waterCenter.getX() - 1, waterCenter.getY() + dy, waterCenter.getZ(), pillar);
                setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + dy, waterCenter.getZ() + 1, pillar);
                setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + dy, waterCenter.getZ() - 1, pillar);
            }
        }
        for (int dz = -2; dz <= 3; dz++) {
            setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + 29, waterCenter.getZ() + dz, pillar);
            setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + 30, waterCenter.getZ() + dz, pillar);
        }
        boolean tilt = ((tcx + tcz) & 1) == 0;
        for (int i = 1; i <= 14; i++) {
            if (tilt) {
                setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + 30 + i, waterCenter.getZ() - 3, blade);
                setInChunk(chunk, minX, minZ, waterCenter.getX() + i, waterCenter.getY() + 30 - i / 2, waterCenter.getZ() - 3, blade);
                setInChunk(chunk, minX, minZ, waterCenter.getX() - i, waterCenter.getY() + 30 - i / 2, waterCenter.getZ() - 3, blade);
            } else {
                setInChunk(chunk, minX, minZ, waterCenter.getX() + i, waterCenter.getY() + 30 + i / 2, waterCenter.getZ() - 3, blade);
                setInChunk(chunk, minX, minZ, waterCenter.getX() - i, waterCenter.getY() + 30 + i / 2, waterCenter.getZ() - 3, blade);
                setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + 30 - i, waterCenter.getZ() - 3, blade);
            }
        }
        setInChunk(chunk, minX, minZ, waterCenter.getX(), waterCenter.getY() + 31, waterCenter.getZ() + 3, Blocks.REDSTONE_TORCH.defaultBlockState());
    }

    private static void placeOilRigInChunk(ChunkAccess chunk, int minX, int minZ, BlockPos base) {
        BlockState steel = ModBlocks.OIL_RIG_STEEL.get().defaultBlockState();
        BlockState dark = Blocks.DEEPSLATE_TILES.defaultBlockState();

        int[][] legs = {{-6, -6}, {6, -6}, {-6, 6}, {6, 6}};
        for (int[] leg : legs) {
            for (int dy = -24; dy <= 8; dy++) {
                for (int ox = 0; ox <= 1; ox++) {
                    for (int oz = 0; oz <= 1; oz++) {
                        setInChunk(chunk, minX, minZ, base.getX() + leg[0] + ox, base.getY() + dy, base.getZ() + leg[1] + oz, steel);
                    }
                }
            }
        }
        for (int dy = 0; dy <= 8; dy++) {
            setInChunk(chunk, minX, minZ, base.getX() - 7, base.getY() + dy, base.getZ(), Blocks.LADDER.defaultBlockState());
            setInChunk(chunk, minX, minZ, base.getX() - 8, base.getY() + 1, base.getZ(), steel);
        }

        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                setInChunk(chunk, minX, minZ, base.getX() + dx, base.getY() + 8, base.getZ() + dz,
                        (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) ? dark : steel);
                if (Math.abs(dx) == 8 || Math.abs(dz) == 8) {
                    setInChunk(chunk, minX, minZ, base.getX() + dx, base.getY() + 9, base.getZ() + dz, Blocks.IRON_BARS.defaultBlockState());
                }
            }
        }

        for (int dx = 3; dx <= 7; dx++) {
            for (int dz = -5; dz <= -1; dz++) {
                for (int dy = 9; dy <= 13; dy++) {
                    boolean wall = dx == 3 || dx == 7 || dz == -5 || dz == -1 || dy == 13;
                    setInChunk(chunk, minX, minZ, base.getX() + dx, base.getY() + dy, base.getZ() + dz,
                            wall ? steel : Blocks.AIR.defaultBlockState());
                }
            }
        }
        setInChunk(chunk, minX, minZ, base.getX() + 3, base.getY() + 10, base.getZ() - 3, Blocks.AIR.defaultBlockState());
        setInChunk(chunk, minX, minZ, base.getX() + 3, base.getY() + 11, base.getZ() - 3, Blocks.AIR.defaultBlockState());
        setInChunk(chunk, minX, minZ, base.getX() + 2, base.getY() + 11, base.getZ() - 3, Blocks.LANTERN.defaultBlockState());

        for (int dy = 9; dy <= 28; dy++) {
            setInChunk(chunk, minX, minZ, base.getX() - 5, base.getY() + dy, base.getZ() + 5, steel);
            setInChunk(chunk, minX, minZ, base.getX() - 4, base.getY() + dy, base.getZ() + 5, steel);
        }
        setInChunk(chunk, minX, minZ, base.getX() - 5, base.getY() + 29, base.getZ() + 5, Blocks.NETHERRACK.defaultBlockState());
        setInChunk(chunk, minX, minZ, base.getX() - 5, base.getY() + 30, base.getZ() + 5, Blocks.FIRE.defaultBlockState());
        setInChunk(chunk, minX, minZ, base.getX() - 4, base.getY() + 29, base.getZ() + 5, Blocks.LANTERN.defaultBlockState());

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setInChunk(chunk, minX, minZ, base.getX() + dx, base.getY() + 9, base.getZ() + dz,
                        ModBlocks.OIL_RIG_PORTAL.get().defaultBlockState());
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
        return SEA_LEVEL + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int height = level.getHeight();
        BlockState[] states = new BlockState[height];
        int minY = level.getMinBuildHeight();
        for (int i = 0; i < height; i++) {
            int y = minY + i;
            if (y == -64) states[i] = Blocks.BEDROCK.defaultBlockState();
            else if (y <= ABYSS_FLOOR) states[i] = Blocks.BLACK_CONCRETE.defaultBlockState();
            else if (y <= SEA_LEVEL) states[i] = Blocks.WATER.defaultBlockState();
            else states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: The Wind Ocean");
    }
}
