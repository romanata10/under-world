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
 * Old City: Toy play-mat / road-carpet city built entirely out of wool blocks.
 * Every house contains a basement staircase descending to a wool cellar with a
 * portal leading to The Fun World.
 */
public class OldCityChunkGenerator extends ChunkGenerator {
    public static final Codec<OldCityChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, OldCityChunkGenerator::new)
    );

    public static final int FLOOR_Y = 64;
    public static final int BLOCK_SIZE = 48;

    public OldCityChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static BlockState getPlayMatTopBlock(int wx, int wz) {
        int sx = Math.floorDiv(wx, BLOCK_SIZE);
        int sz = Math.floorDiv(wz, BLOCK_SIZE);
        int mx = Math.floorMod(wx, BLOCK_SIZE); // 0..47
        int mz = Math.floorMod(wz, BLOCK_SIZE); // 0..47

        // Road bands occupy mx in [0..4] or [44..47] and mz in [0..4] or [44..47]
        boolean roadX = (mx <= 4 || mx >= 44);
        boolean roadZ = (mz <= 4 || mz >= 44);

        // Roundabouts at alternating intersections (centered at corner 0,0 of sector)
        int dxCorner = mx <= 24 ? mx : mx - BLOCK_SIZE;
        int dzCorner = mz <= 24 ? mz : mz - BLOCK_SIZE;
        if (((sx + sz) & 1) == 0) {
            double rDist = Math.hypot(dxCorner, dzCorner);
            if (rDist <= 2.6D) {
                return Blocks.LIME_WOOL.defaultBlockState();
            }
            if (rDist <= 3.6D) {
                return Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
            }
            if (rDist <= 6.2D) {
                return Blocks.GRAY_WOOL.defaultBlockState();
            }
        }

        if (roadX && roadZ) {
            return Blocks.GRAY_WOOL.defaultBlockState();
        }
        if (roadX) {
            if (mx == 4 || mx == 44) return Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
            if (mx == 0 && Math.floorMod(wz, 4) < 2) return Blocks.WHITE_WOOL.defaultBlockState();
            if ((mz == 7 || mz == 41) && (mx & 1) == 0) return Blocks.WHITE_WOOL.defaultBlockState();
            return Blocks.GRAY_WOOL.defaultBlockState();
        }
        if (roadZ) {
            if (mz == 4 || mz == 44) return Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
            if (mz == 0 && Math.floorMod(wx, 4) < 2) return Blocks.WHITE_WOOL.defaultBlockState();
            if ((mx == 7 || mx == 41) && (mz & 1) == 0) return Blocks.WHITE_WOOL.defaultBlockState();
            return Blocks.GRAY_WOOL.defaultBlockState();
        }

        // Sidewalks bordering roads inside the block
        if (mx == 5 || mx == 43 || mz == 5 || mz == 43) {
            return Blocks.LIGHT_GRAY_WOOL.defaultBlockState();
        }

        // Occasional carpet pond inside the block corner (away from the 2 houses)
        if (((sx * 3 + sz * 7) & 3) == 1) {
            double pd = Math.hypot(mx - 34.0D, mz - 14.0D);
            if (pd <= 4.2D) {
                return pd <= 2.4D ? Blocks.BLUE_WOOL.defaultBlockState() : Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
            }
            if (pd <= 5.2D) {
                return Blocks.YELLOW_WOOL.defaultBlockState();
            }
        }

        // Tufted wool playmat lawn pattern
        return ((wx + wz) & 3) == 0 ? Blocks.GREEN_WOOL.defaultBlockState() : Blocks.LIME_WOOL.defaultBlockState();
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

        BlockState deepWool = Blocks.BLACK_WOOL.defaultBlockState();
        BlockState subWool = Blocks.GRAY_WOOL.defaultBlockState();
        BlockState padWool = Blocks.WHITE_WOOL.defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                BlockState top = getPlayMatTopBlock(wx, wz);

                // Thin wool crust down to Y=48 (no bedrock beneath -> digging down drops into Voidcraft)
                for (int y = 48; y < 52; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, deepWool, false);
                }
                for (int y = 52; y < 62; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, subWool, false);
                }
                for (int y = 62; y < FLOOR_Y; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, padWool, false);
                }
                pos.set(lx, FLOOR_Y, lz);
                chunk.setBlockState(pos, top, false);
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

        int sx0 = Math.floorDiv(minX, BLOCK_SIZE) - 1;
        int sx1 = Math.floorDiv(maxX, BLOCK_SIZE) + 1;
        int sz0 = Math.floorDiv(minZ, BLOCK_SIZE) - 1;
        int sz1 = Math.floorDiv(maxZ, BLOCK_SIZE) + 1;

        for (int sx = sx0; sx <= sx1; sx++) {
            for (int sz = sz0; sz <= sz1; sz++) {
                int bx = sx * BLOCK_SIZE;
                int bz = sz * BLOCK_SIZE;
                int variantA = Math.floorMod(sx * 7 + sz * 13, 4);
                int variantB = Math.floorMod(sx * 11 + sz * 5 + 2, 4);

                // Every sector gets 2 full-wool toy city houses, each with a basement portal to The Fun World
                placeWoolHouseWithBasement(chunk, minX, minZ, bx + 15, bz + 15, variantA);
                placeWoolHouseWithBasement(chunk, minX, minZ, bx + 31, bz + 31, variantB);

                // Rare playground structure with a portal to The Playground in its center
                boolean hasPlayground = (sx == 1 && sz == 0)
                        || (!(sx == 0 && sz == 0) && Math.floorMod(sx * 5 + sz * 3, 7) == 0);
                if (hasPlayground) {
                    placeWoolPlaygroundEntrance(chunk, minX, minZ, bx + 34, bz + 14);
                }

                // Wool trees along lawns
                placeWoolTree(chunk, minX, minZ, bx + 8, bz + 34);
                if (!hasPlayground) {
                    placeWoolTree(chunk, minX, minZ, bx + 38, bz + 8);
                }
                placeWoolTree(chunk, minX, minZ, bx + 23, bz + 21);

                // Wool streetlamps along roads
                placeWoolLamp(chunk, minX, minZ, bx + 5, bz + 14);
                placeWoolLamp(chunk, minX, minZ, bx + 43, bz + 32);
            }
        }
    }

    private static void placeWoolHouseWithBasement(ChunkAccess chunk, int minX, int minZ, int cx, int cz, int variant) {
        if (cx + 6 < minX || cx - 6 >= minX + 16 || cz + 6 < minZ || cz - 6 >= minZ + 16) {
            return;
        }

        BlockState wall;
        BlockState trim;
        BlockState roof;
        BlockState floor = Blocks.WHITE_WOOL.defaultBlockState();
        switch (variant) {
            case 0 -> { // Red Firehouse / Brick House
                wall = Blocks.RED_WOOL.defaultBlockState();
                trim = Blocks.WHITE_WOOL.defaultBlockState();
                roof = Blocks.ORANGE_WOOL.defaultBlockState();
            }
            case 1 -> { // White/Red Hospital
                wall = Blocks.WHITE_WOOL.defaultBlockState();
                trim = Blocks.RED_WOOL.defaultBlockState();
                roof = Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
            }
            case 2 -> { // Blue Police / Station
                wall = Blocks.BLUE_WOOL.defaultBlockState();
                trim = Blocks.LIGHT_BLUE_WOOL.defaultBlockState();
                roof = Blocks.BLACK_WOOL.defaultBlockState();
            }
            default -> { // Yellow / Brown Townhouse
                wall = Blocks.YELLOW_WOOL.defaultBlockState();
                trim = Blocks.BROWN_WOOL.defaultBlockState();
                roof = Blocks.BROWN_WOOL.defaultBlockState();
            }
        }
        BlockState glassWool = Blocks.CYAN_WOOL.defaultBlockState();
        BlockState basementWall = Blocks.GRAY_WOOL.defaultBlockState();
        BlockState basementFloor = Blocks.BLACK_WOOL.defaultBlockState();
        BlockState basementLight = Blocks.YELLOW_WOOL.defaultBlockState();
        BlockState portal = ModBlocks.OLD_CITY_FUN_PORTAL.get().defaultBlockState();

        // 1. Basement room (dy = -8..-1 relative to FLOOR_Y -> Y=56..63)
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y - 8, wz, basementFloor);
                boolean bEdge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                for (int y = FLOOR_Y - 7; y <= FLOOR_Y - 2; y++) {
                    if (bEdge) {
                        setInChunk(chunk, minX, minZ, wx, y, wz, basementWall);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, y, wz, Blocks.AIR.defaultBlockState());
                    }
                }
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y - 1, wz, basementWall);
            }
        }

        // Wool stair opening descending inside the house (along dx = -3, dz = -2..3)
        for (int step = 0; step <= 6; step++) {
            int sz = -2 + step;
            int stepTopY = FLOOR_Y - step;
            // Clear headroom above stair
            for (int cy = stepTopY + 1; cy <= FLOOR_Y + 2; cy++) {
                setInChunk(chunk, minX, minZ, cx - 3, cy, cz + sz, Blocks.AIR.defaultBlockState());
            }
            setInChunk(chunk, minX, minZ, cx - 3, stepTopY, cz + sz, Blocks.LIGHT_GRAY_WOOL.defaultBlockState());
        }

        // Portal frame in basement back wall (dz = 3, dx = -1..2) leading to The Fun World
        for (int dx = -1; dx <= 2; dx++) {
            for (int y = FLOOR_Y - 7; y <= FLOOR_Y - 3; y++) {
                boolean frame = (dx == -1 || dx == 2 || y == FLOOR_Y - 7 || y == FLOOR_Y - 3);
                setInChunk(chunk, minX, minZ, cx + dx, y, cz + 3,
                        frame ? Blocks.MAGENTA_WOOL.defaultBlockState() : portal);
            }
        }
        // Bright wool ceiling accents in basement
        setInChunk(chunk, minX, minZ, cx, FLOOR_Y - 2, cz, basementLight);

        // 2. Ground floor & wool building walls (dx in [-5..5], dz in [-5..5])
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                // Keep stairwell hole clear on floor
                boolean isStairHole = (dx == -3 && dz >= -2 && dz <= 3);
                if (!isStairHole) {
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, floor);
                } else {
                    setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, Blocks.AIR.defaultBlockState());
                }

                boolean isEdge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                boolean isCorner = Math.abs(dx) == 5 && Math.abs(dz) == 5;
                boolean isDoor = (dz == -5 && Math.abs(dx) <= 1);
                for (int dy = 1; dy <= 5; dy++) {
                    int wy = FLOOR_Y + dy;
                    if (isEdge) {
                        if (isDoor && dy <= 3) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                        } else if ((dy == 2 || dy == 3) && (Math.abs(dx) == 3 || Math.abs(dz) == 3) && !isCorner) {
                            setInChunk(chunk, minX, minZ, wx, wy, wz, glassWool);
                        } else {
                            BlockState b = isCorner ? trim : wall;
                            // Hospital red cross emblem on front/back wall
                            if (variant == 1 && Math.abs(dz) == 5 && ((dx == 0 && dy >= 2 && dy <= 4) || (dy == 3 && Math.abs(dx) <= 1))) {
                                b = Blocks.RED_WOOL.defaultBlockState();
                            }
                            setInChunk(chunk, minX, minZ, wx, wy, wz, b);
                        }
                    } else {
                        setInChunk(chunk, minX, minZ, wx, wy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        // 3. Pitched wool roof (dy = 6..9)
        for (int layer = 0; layer <= 3; layer++) {
            int wy = FLOOR_Y + 6 + layer;
            int r = 5 - layer;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    setInChunk(chunk, minX, minZ, cx + dx, wy, cz + dz, roof);
                }
            }
        }
    }

    private static void placeWoolTree(ChunkAccess chunk, int minX, int minZ, int cx, int cz) {
        if (cx + 2 < minX || cx - 2 >= minX + 16 || cz + 2 < minZ || cz - 2 >= minZ + 16) {
            return;
        }
        BlockState trunk = Blocks.BROWN_WOOL.defaultBlockState();
        BlockState canopy = Blocks.GREEN_WOOL.defaultBlockState();
        BlockState highlight = Blocks.LIME_WOOL.defaultBlockState();
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, cx, FLOOR_Y + dy, cz, trunk);
        }
        for (int dy = 4; dy <= 6; dy++) {
            int r = dy == 6 ? 1 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                    setInChunk(chunk, minX, minZ, cx + dx, FLOOR_Y + dy, cz + dz,
                            ((dx + dz + dy) & 1) == 0 ? canopy : highlight);
                }
            }
        }
    }

    private static void placeWoolLamp(ChunkAccess chunk, int minX, int minZ, int wx, int wz) {
        if (wx < minX || wx >= minX + 16 || wz < minZ || wz >= minZ + 16) {
            return;
        }
        for (int dy = 1; dy <= 4; dy++) {
            setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, Blocks.GRAY_WOOL.defaultBlockState());
        }
        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + 5, wz, Blocks.YELLOW_WOOL.defaultBlockState());
    }

    private static void placeWoolPlaygroundEntrance(ChunkAccess chunk, int minX, int minZ, int cx, int cz) {
        if (cx + 5 < minX || cx - 5 >= minX + 16 || cz + 5 < minZ || cz - 5 >= minZ + 16) {
            return;
        }
        BlockState redMat = ModBlocks.PLAYGROUND_TILE_RED.get().defaultBlockState();
        BlockState blueMat = ModBlocks.PLAYGROUND_TILE_BLUE.get().defaultBlockState();
        BlockState yellowMat = ModBlocks.PLAYGROUND_TILE_YELLOW.get().defaultBlockState();
        BlockState greenMat = ModBlocks.PLAYGROUND_TILE_GREEN.get().defaultBlockState();
        BlockState pRed = ModBlocks.PLAYGROUND_PLASTIC_RED.get().defaultBlockState();
        BlockState pBlue = ModBlocks.PLAYGROUND_PLASTIC_BLUE.get().defaultBlockState();
        BlockState pYellow = ModBlocks.PLAYGROUND_PLASTIC_YELLOW.get().defaultBlockState();
        BlockState portal = ModBlocks.PLAYGROUND_PORTAL.get().defaultBlockState();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int wx = cx + dx;
                int wz = cz + dz;
                int pat = (Math.floorDiv(dx + 4, 2) + Math.floorDiv(dz + 4, 2)) & 3;
                BlockState floorTile = switch (pat) {
                    case 0 -> redMat;
                    case 1 -> blueMat;
                    case 2 -> yellowMat;
                    default -> greenMat;
                };
                setInChunk(chunk, minX, minZ, wx, FLOOR_Y, wz, floorTile);
                boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                for (int dy = 1; dy <= 5; dy++) {
                    if (dy == 5) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz,
                                (dx == 0 && dz == 0)
                                        ? ModBlocks.PLAYGROUND_CEILING_LIGHT.get().defaultBlockState()
                                        : ((dx + dz) % 2 == 0 ? pYellow : pBlue));
                    } else if (corner) {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, pRed);
                    } else {
                        setInChunk(chunk, minX, minZ, wx, FLOOR_Y + dy, wz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // Central portal arch to The Playground
        for (int dy = 1; dy <= 4; dy++) {
            if (dy == 4) {
                for (int dx = -1; dx <= 1; dx++) {
                    setInChunk(chunk, minX, minZ, cx + dx, FLOOR_Y + dy, cz, pYellow);
                }
            } else {
                setInChunk(chunk, minX, minZ, cx - 1, FLOOR_Y + dy, cz, pBlue);
                setInChunk(chunk, minX, minZ, cx, FLOOR_Y + dy, cz, portal);
                setInChunk(chunk, minX, minZ, cx + 1, FLOOR_Y + dy, cz, pBlue);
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
            if (y < 48) states[i] = Blocks.AIR.defaultBlockState();
            else if (y < 52) states[i] = Blocks.BLACK_WOOL.defaultBlockState();
            else if (y < 62) states[i] = Blocks.GRAY_WOOL.defaultBlockState();
            else if (y < FLOOR_Y) states[i] = Blocks.WHITE_WOOL.defaultBlockState();
            else if (y == FLOOR_Y) states[i] = getPlayMatTopBlock(x, z);
            else states[i] = Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Old City");
    }
}
