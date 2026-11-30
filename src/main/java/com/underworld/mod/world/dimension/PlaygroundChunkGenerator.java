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
 * The Playground: endless liminal indoor soft-play complex with checkered foam mats,
 * turf rivers, lighthouses, cloud ceilings, and rare 2nd-floor giant plastic-ball pools
 * leading to a wool island drop-portal back to Fun World, Old City, or rarely Overworld.
 */
public class PlaygroundChunkGenerator extends ChunkGenerator {
    public static final Codec<PlaygroundChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, PlaygroundChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int SUB_FLOOR_BOTTOM_Y = 56; // No bedrock beneath floor -> digging down falls into Voidcraft
    public static final int CEILING_1_Y = 82;
    public static final int POOL_FLOOR_Y = 84;
    public static final int POOL_SURFACE_Y = 91;
    public static final int HALL_2_CEIL_Y = 110;
    public static final int SECTOR_SIZE = 64;

    public PlaygroundChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    public static boolean hasSecondFloorBallPool(int sx, int sz) {
        if (sx == 2 && sz == 2) {
            return true; // Guaranteed first 2nd-floor giant ball pool discoverable around X=160, Z=160
        }
        if (sx == 0 && sz == 0) {
            return false;
        }
        return Math.floorMod(sx, 4) == 2 && Math.floorMod(sz, 4) == 2;
    }

    private static int getSectorStyle(int sx, int sz) {
        if (sx == 0 && sz == 0) {
            return 0; // Entrance mat & playhouse hall
        }
        if (hasSecondFloorBallPool(sx, sz)) {
            return 0;
        }
        return Math.floorMod(sx * 5 + sz * 11, 3);
    }

    private static BlockState getFloorTile(int wx, int wz, int sx, int sz) {
        int style = getSectorStyle(sx, sz);
        int mx = Math.floorMod(wx, SECTOR_SIZE);
        int mz = Math.floorMod(wz, SECTOR_SIZE);

        if (style == 1) {
            // Turf playroom with glossy curved blue stream/path (reference image-40)
            double curve = 32.0D + Math.sin(mx * 0.14D) * 10.0D + Math.cos(mx * 0.07D) * 4.0D;
            if (Math.abs(mz - curve) <= 2.6D) {
                return ModBlocks.PLAYGROUND_WATER_TILE.get().defaultBlockState();
            }
            return ModBlocks.PLAYGROUND_TURF.get().defaultBlockState();
        }

        // Checkered square foam mats (reference image-39)
        int tx = Math.floorDiv(wx, 4);
        int tz = Math.floorDiv(wz, 4);
        int pat = Math.floorMod(tx * 3 + tz * 5, 4);
        return switch (pat) {
            case 0 -> ModBlocks.PLAYGROUND_TILE_RED.get().defaultBlockState();
            case 1 -> ModBlocks.PLAYGROUND_TILE_BLUE.get().defaultBlockState();
            case 2 -> ModBlocks.PLAYGROUND_TILE_YELLOW.get().defaultBlockState();
            default -> ModBlocks.PLAYGROUND_TILE_GREEN.get().defaultBlockState();
        };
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
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        BlockState concrete = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState cloudCeil = ModBlocks.PLAYGROUND_CLOUD_CEILING.get().defaultBlockState();
        BlockState ceilLight = ModBlocks.PLAYGROUND_CEILING_LIGHT.get().defaultBlockState();
        BlockState wallTile = ModBlocks.PLAYGROUND_WALL_MURAL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int sx = Math.floorDiv(wx, SECTOR_SIZE);
                int sz = Math.floorDiv(wz, SECTOR_SIZE);
                int mx = Math.floorMod(wx, SECTOR_SIZE);
                int mz = Math.floorMod(wz, SECTOR_SIZE);
                int style = getSectorStyle(sx, sz);

                // Solid floor down to Y=56 (NO bedrock so digging beneath falls into Voidcraft)
                for (int y = SUB_FLOOR_BOTTOM_Y; y < FLOOR_Y; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, concrete, false);
                }
                pos.set(lx, FLOOR_Y, lz);
                chunk.setBlockState(pos, getFloorTile(wx, wz, sx, sz), false);

                // Sector dividing walls with wide open passages
                boolean onWall = (mx == 0 || mz == 0);
                boolean openArch = (mx >= 24 && mx <= 40) || (mz >= 24 && mz <= 40);

                for (int y = FLOOR_Y + 1; y < CEILING_1_Y; y++) {
                    pos.set(lx, y, lz);
                    if (onWall && (!openArch || y >= FLOOR_Y + 10)) {
                        chunk.setBlockState(pos, wallTile, false);
                    } else {
                        chunk.setBlockState(pos, air, false);
                    }
                }

                // 1st floor painted cloud sky / bright panel ceiling at Y=82
                pos.set(lx, CEILING_1_Y, lz);
                boolean isLamp = (mx % 16 == 8 && mz % 16 == 8) || (style == 1 && (mx % 12 == 6) && (mz % 12 == 6));
                chunk.setBlockState(pos, isLamp ? ceilLight : cloudCeil, false);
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

        int sx0 = Math.floorDiv(minX, SECTOR_SIZE) - 1;
        int sx1 = Math.floorDiv(maxX, SECTOR_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, SECTOR_SIZE) - 1;
        int sz1 = Math.floorDiv(maxZ, SECTOR_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * SECTOR_SIZE;
                int bz = sz * SECTOR_SIZE;
                int style = getSectorStyle(sx, sz);

                if (hasSecondFloorBallPool(sx, sz)) {
                    placeSecondFloorBallPoolComplex(chunk, minX, minZ, bx, bz);
                } else if (style == 1) {
                    placeLighthousePlayroom(chunk, minX, minZ, bx, bz);
                } else {
                    placeLiminalPlayFrames(chunk, minX, minZ, bx, bz, sx, sz);
                }
            }
        }
    }

    // Reference image-39: multi-level colorful plastic climb frames, bridges, tunnels, slides
    private static void placeLiminalPlayFrames(ChunkAccess chunk, int minX, int minZ, int bx, int bz, int sx, int sz) {
        BlockState red = ModBlocks.PLAYGROUND_PLASTIC_RED.get().defaultBlockState();
        BlockState blue = ModBlocks.PLAYGROUND_PLASTIC_BLUE.get().defaultBlockState();
        BlockState yellow = ModBlocks.PLAYGROUND_PLASTIC_YELLOW.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Central climbing structure (avoid overlapping directly over (8,65,8) spawn in (0,0))
        int ox = (sx == 0 && sz == 0) ? 26 : 18;
        int oz = (sx == 0 && sz == 0) ? 26 : 18;

        // Corner posts & elevated platform deck at Y=69
        for (int dx = 0; dx <= 10; dx++) {
            for (int dz = 0; dz <= 10; dz++) {
                boolean post = (dx == 0 || dx == 10 || dz == 0 || dz == 10) && (dx % 5 == 0 && dz % 5 == 0);
                if (post) {
                    for (int dy = 1; dy <= 7; dy++) {
                        setInChunk(chunk, minX, minZ, bx + ox + dx, FLOOR_Y + dy, bz + oz + dz, blue);
                    }
                }
                setInChunk(chunk, minX, minZ, bx + ox + dx, FLOOR_Y + 5, bz + oz + dz,
                        ((dx + dz) % 2 == 0) ? yellow : red);
                if (dx == 0 || dx == 10 || dz == 0 || dz == 10) {
                    setInChunk(chunk, minX, minZ, bx + ox + dx, FLOOR_Y + 6, bz + oz + dz, blue);
                }
            }
        }

        // Plastic slide descending along +X side
        for (int s = 0; s < 5; s++) {
            int sy = FLOOR_Y + 5 - s;
            int sxPos = bx + ox + 11 + s;
            for (int w = 4; w <= 6; w++) {
                setInChunk(chunk, minX, minZ, sxPos, sy, bz + oz + w, yellow);
                setInChunk(chunk, minX, minZ, sxPos, sy + 1, bz + oz + w, air);
            }
            setInChunk(chunk, minX, minZ, sxPos, sy + 1, bz + oz + 3, red);
            setInChunk(chunk, minX, minZ, sxPos, sy + 1, bz + oz + 7, red);
        }

        // Stairs up along -Z side
        for (int s = 0; s < 5; s++) {
            int sy = FLOOR_Y + 1 + s;
            for (int w = 4; w <= 6; w++) {
                setInChunk(chunk, minX, minZ, bx + ox + w, sy, bz + oz - 5 + s, red);
            }
        }

        // Distant colorful play pillars
        for (int p = 0; p < 3; p++) {
            int px = bx + 44 + p * 4;
            int pz = bz + 14 + p * 8;
            for (int dy = 1; dy <= 11; dy++) {
                setInChunk(chunk, minX, minZ, px, FLOOR_Y + dy, pz, p == 0 ? red : (p == 1 ? blue : yellow));
            }
        }
    }

    // Reference image-40: red-and-white play lighthouse & small plastic playhouse on turf
    private static void placeLighthousePlayroom(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState red = Blocks.RED_CONCRETE.defaultBlockState();
        BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState yellow = ModBlocks.PLAYGROUND_CEILING_LIGHT.get().defaultBlockState();
        BlockState pBlue = ModBlocks.PLAYGROUND_PLASTIC_BLUE.get().defaultBlockState();
        BlockState pYellow = ModBlocks.PLAYGROUND_PLASTIC_YELLOW.get().defaultBlockState();

        // Red-and-white striped miniature lighthouse at (bx+18, bz+18)
        for (int dy = 1; dy <= 11; dy++) {
            int rad = dy <= 3 ? 2 : 1;
            BlockState stripe = (dy % 2 == 1) ? red : white;
            if (dy == 10) stripe = yellow;
            if (dy == 11) stripe = red;
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                    setInChunk(chunk, minX, minZ, bx + 18 + dx, FLOOR_Y + dy, bz + 18 + dz, stripe);
                }
            }
        }

        // Small colorful plastic playhouse at (bx+42, bz+42)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                boolean door = dz == -3 && Math.abs(dx) <= 1;
                for (int dy = 1; dy <= 4; dy++) {
                    if (dy == 4) {
                        setInChunk(chunk, minX, minZ, bx + 42 + dx, FLOOR_Y + dy, bz + 42 + dz, pYellow);
                    } else if (edge && !(door && dy <= 2)) {
                        setInChunk(chunk, minX, minZ, bx + 42 + dx, FLOOR_Y + dy, bz + 42 + dz, pBlue);
                    } else {
                        setInChunk(chunk, minX, minZ, bx + 42 + dx, FLOOR_Y + dy, bz + 42 + dz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    // Rare staircase -> 2nd-floor giant plastic-ball pool -> wool island -> deep drop to exit portal
    private static void placeSecondFloorBallPoolComplex(ChunkAccess chunk, int minX, int minZ, int bx, int bz) {
        BlockState poolTile = ModBlocks.PLAYGROUND_POOL_TILE.get().defaultBlockState();
        BlockState mural = ModBlocks.PLAYGROUND_WALL_MURAL.get().defaultBlockState();
        BlockState lamp = ModBlocks.PLAYGROUND_CEILING_LIGHT.get().defaultBlockState();
        BlockState stairBlock = ModBlocks.PLAYGROUND_PLASTIC_YELLOW.get().defaultBlockState();
        BlockState railBlock = ModBlocks.PLAYGROUND_PLASTIC_RED.get().defaultBlockState();
        BlockState balls = ModBlocks.PLASTIC_BALLS_BLOCK.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 1. Wide dramatic staircase from 1st floor (mx=35, Y=65) up to 2nd floor platform (mx=8, Y=92)
        for (int step = 0; step <= 27; step++) {
            int sxPos = bx + 35 - step;
            int stepY = FLOOR_Y + 1 + step;
            // Clear tall headroom above the stairs and pierce the 1st-floor ceiling & 2nd-floor deck
            for (int mz = 29; mz <= 35; mz++) {
                for (int cy = stepY + 1; cy <= HALL_2_CEIL_Y - 1; cy++) {
                    if (cy <= stepY + 6) {
                        setInChunk(chunk, minX, minZ, sxPos, cy, bz + mz, air);
                    }
                }
                if (mz == 29 || mz == 35) {
                    setInChunk(chunk, minX, minZ, sxPos, stepY + 1, bz + mz, railBlock);
                    setInChunk(chunk, minX, minZ, sxPos, stepY, bz + mz, stairBlock);
                } else {
                    setInChunk(chunk, minX, minZ, sxPos, stepY, bz + mz, stairBlock);
                    setInChunk(chunk, minX, minZ, sxPos, stepY - 1, bz + mz, stairBlock);
                }
            }
        }

        // 2. Giant 2nd-floor indoor pool hall (mx in [2..61], mz in [2..61], Y in [84..110])
        for (int mx = 2; mx <= 61; mx++) {
            for (int mz = 2; mz <= 61; mz++) {
                int wx = bx + mx;
                int wz = bz + mz;
                boolean onHallWall = (mx == 2 || mx == 61 || mz == 2 || mz == 61);
                boolean isStairWellOpening = (mx >= 8 && mx <= 26 && mz >= 29 && mz <= 35);
                boolean isStairWellWall = (mx >= 12 && mx <= 27 && mz >= 28 && mz <= 36) && !isStairWellOpening;
                boolean isLandingDeck = (mx >= 3 && mx <= 11 && mz >= 24 && mz <= 40) && !isStairWellOpening;
                boolean isPoolBasin = (mx >= 12 && mx <= 58 && mz >= 6 && mz <= 57) && !isStairWellOpening && !isStairWellWall;
                boolean isSideWalkway = !isPoolBasin && !isStairWellOpening && !isStairWellWall;

                // Floor & pool basin walls
                if (!isStairWellOpening) {
                    setInChunk(chunk, minX, minZ, wx, POOL_FLOOR_Y, wz, poolTile);
                    if (isPoolBasin) {
                        for (int y = POOL_FLOOR_Y + 1; y <= POOL_SURFACE_Y; y++) {
                            setInChunk(chunk, minX, minZ, wx, y, wz, balls);
                        }
                    } else if (isLandingDeck || isSideWalkway || isStairWellWall) {
                        for (int y = POOL_FLOOR_Y + 1; y <= POOL_SURFACE_Y + 1; y++) {
                            setInChunk(chunk, minX, minZ, wx, y, wz, poolTile);
                        }
                    }
                }

                // Upper hall air + mosaic tiled walls (reference image-41) + bright ceiling
                int startAirY = isPoolBasin ? POOL_SURFACE_Y + 1 : POOL_SURFACE_Y + 2;
                for (int y = startAirY; y < HALL_2_CEIL_Y; y++) {
                    if (onHallWall) {
                        BlockState wallState = ((y == 96 || y == 97 || y == 102) && ((mx + mz) % 3 != 0))
                                ? mural : poolTile;
                        setInChunk(chunk, minX, minZ, wx, y, wz, wallState);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, y, wz, air);
                    }
                }
                boolean isCeilLight = (mx % 10 == 5 && mz % 10 == 5);
                setInChunk(chunk, minX, minZ, wx, HALL_2_CEIL_Y, wz, isCeilLight ? lamp : poolTile);
            }
        }

        // Keep stair exit landing strictly open onto the deck at (mx=8..11, mz=30..34, Y=92..96)
        for (int mx = 7; mx <= 11; mx++) {
            for (int mz = 30; mz <= 34; mz++) {
                setInChunk(chunk, minX, minZ, bx + mx, POOL_SURFACE_Y + 1, bz + mz, mx == 7 ? stairBlock : poolTile);
                for (int y = POOL_SURFACE_Y + 2; y <= POOL_SURFACE_Y + 6; y++) {
                    setInChunk(chunk, minX, minZ, bx + mx, y, bz + mz, air);
                }
            }
        }

        // 3. Wool Island on the far side of the giant ball pool (mx in [47..55], mz in [28..36])
        for (int mx = 46; mx <= 56; mx++) {
            for (int mz = 27; mz <= 37; mz++) {
                int wx = bx + mx;
                int wz = bz + mz;
                boolean isIsland = mx >= 47 && mx <= 55 && mz >= 28 && mz <= 36;
                boolean isPitShaft = mx >= 50 && mx <= 52 && mz >= 31 && mz <= 33;
                boolean isChamberWall = !isIsland;

                // Isolated lower exit chamber (Y=64..73) directly below the wool island
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, poolTile);
                for (int y = FLOOR_Y + 1; y <= 73; y++) {
                    if (isChamberWall) {
                        setInChunk(chunk, minX, minZ, wx, y, wz, poolTile);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, y, wz, air);
                    }
                }

                // Vertical wool pit tube connecting 2nd-floor island down to the lower exit chamber
                if (isIsland) {
                    BlockState wool = pickWoolColor(mx, mz);
                    for (int y = 74; y <= POOL_SURFACE_Y + 2; y++) {
                        if (isPitShaft) {
                            setInChunk(chunk, minX, minZ, wx, y, wz, air);
                        } else {
                            setInChunk(chunk, minX, minZ, wx, y, wz, wool);
                        }
                    }
                    // Extra step-up rim around pit so players can easily climb onto the wool island from balls
                    if (Math.abs(mx - 51) <= 3 && Math.abs(mz - 32) <= 3 && !isPitShaft) {
                        setInChunk(chunk, minX, minZ, wx, POOL_SURFACE_Y + 3, wz,
                                ((mx + mz) & 1) == 0 ? Blocks.PINK_WOOL.defaultBlockState() : Blocks.WHITE_WOOL.defaultBlockState());
                    }
                }
            }
        }

        // 4. Playground Exit Portal on the floor of the drop pit (Fun World 47% / Old City 47% / Overworld 6%)
        BlockState exitPortal = ModBlocks.PLAYGROUND_EXIT_PORTAL.get().defaultBlockState();
        for (int mx = 49; mx <= 53; mx++) {
            for (int mz = 30; mz <= 34; mz++) {
                setInChunk(chunk, minX, minZ, bx + mx, FLOOR_Y, bz + mz, exitPortal);
                setInChunk(chunk, minX, minZ, bx + mx, FLOOR_Y + 1, bz + mz, air);
            }
        }
        // Subtle glow lamps inside the drop chamber so the exit portal shines warmly when falling down
        setInChunk(chunk, minX, minZ, bx + 48, FLOOR_Y + 4, bz + 29, lamp);
        setInChunk(chunk, minX, minZ, bx + 54, FLOOR_Y + 4, bz + 35, lamp);
    }

    private static BlockState pickWoolColor(int mx, int mz) {
        return switch (Math.floorMod(mx + mz * 2, 4)) {
            case 0 -> Blocks.WHITE_WOOL.defaultBlockState();
            case 1 -> Blocks.PINK_WOOL.defaultBlockState();
            case 2 -> Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
            default -> Blocks.YELLOW_WOOL.defaultBlockState();
        };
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
            if (y >= SUB_FLOOR_BOTTOM_Y && y < FLOOR_Y) {
                states[i] = Blocks.WHITE_CONCRETE.defaultBlockState();
            } else if (y == FLOOR_Y) {
                states[i] = Blocks.WHITE_WOOL.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: The Playground");
    }
}
