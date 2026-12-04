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
 * Endless Mountains - the grassland of image-15.
 *
 * <p>The photograph is not an alpine ridge. It is an enormous, quiet plain of olive grass,
 * folded into long soft ridges that run away from the camera, with a pale chalky track winding
 * up the middle of a shallow valley and one gigantic lattice transmission pylon standing on the
 * crest, its wires strung away over the horizon. Low silvery cloud, violet haze at the edge of
 * sight, white flowers scattered through the grass.
 *
 * <p>Everything here follows from that: two very low frequencies of noise (no cliffs, no
 * peaks), a track that <em>winds</em>, pylons every {@link #PYLON_SPACING} blocks with sagging
 * wires strung between them, and flowers in the grass.
 */
public class EndlessMountainsChunkGenerator extends ChunkGenerator {
    public static final Codec<EndlessMountainsChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource)
            ).apply(instance, EndlessMountainsChunkGenerator::new)
    );

    public static final int SPAWN_X = 8;
    public static final int SPAWN_Z = 8;
    /** The stone stairway back up to Sky City, on the first ridge. */
    public static final int STAIRS_X = 44;
    public static final int STAIRS_Z = 34;
    /** The track's mean X, and how far it wanders either side of it. */
    public static final int TRACK_X = 8;
    public static final int TRACK_SWING = 11;
    public static final int TRACK_WIND_LENGTH = 120;
    public static final int TRACK_HALF_WIDTH = 1;
    /** A pylon every this many blocks, standing just off the track. */
    public static final int PYLON_SPACING = 96;
    public static final int PYLON_HEIGHT = 38;
    /** Forest groves sit on this grid: one cell may hold one small copse. */
    public static final int GROVE_CELL = 56;
    /** Only one cell in this many gets a copse, so the mountains stay open. */
    public static final int GROVE_RARITY = 2;

    public EndlessMountainsChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    /** The X of the track at a given Z: it swings gently, like the trodden path in the photo. */
    public static int trackX(int wz) {
        double swing = Math.sin(wz / (double) TRACK_WIND_LENGTH * Math.PI * 2.0D) * TRACK_SWING
                + Math.sin(wz / 47.0D) * 2.5D;
        return TRACK_X + (int) Math.round(swing);
    }

    public static boolean isTrack(int wx, int wz) {
        return Math.abs(wx - trackX(wz)) <= TRACK_HALF_WIDTH;
    }

    /**
     * Long soft ridges: three sine terms, all of them wide, none of them steep. The valley
     * follows the track, so the path always runs along the bottom of the fold, as in the photo.
     */
    public static int getSurfaceY(int wx, int wz) {
        double ridge = Math.sin(wz * 0.0062D) * 13.0D
                + Math.sin(wz * 0.0021D + 1.9D) * 9.0D
                + Math.cos(wx * 0.0044D) * 6.0D
                + Math.sin((wx + wz) * 0.0017D) * 5.0D;
        // the shallow valley the track runs down
        double dx = wx - trackX(wz);
        double valley = -Math.exp(-(dx / 30.0D) * (dx / 30.0D)) * 5.0D;
        // and a very slow ripple of texture, never a bump you could trip on
        double ripple = Math.sin(wx * 0.021D + 0.6D) * Math.cos(wz * 0.018D) * 1.4D;
        return Mth.clamp((int) Math.round(74.0D + ridge + valley + ripple), 58, 112);
    }

    /**
     * Is this column inside a copse? Forests are what the reference has on the far hills: small
     * dark clumps of trees, never a continuous wood, so they read as islands of green in the
     * olive grass rather than a forest that swallows the whole dimension.
     */
    public static boolean inGrove(int wx, int wz) {
        int gx = Math.floorDiv(wx, GROVE_CELL);
        int gz = Math.floorDiv(wz, GROVE_CELL);
        if (Math.floorMod(gx * 31 + gz * 17, GROVE_RARITY) != 0) {
            return false;
        }
        int cx = gx * GROVE_CELL + GROVE_CELL / 2 + Math.floorMod(gx * 53 + gz * 29, 24) - 12;
        int cz = gz * GROVE_CELL + GROVE_CELL / 2 + Math.floorMod(gx * 71 + gz * 41, 24) - 12;
        int radius = 10 + Math.floorMod(gx * 13 + gz * 7, 5);
        int dx = wx - cx;
        int dz = wz - cz;
        // a lumpy edge, so the copse is not a perfect circle
        int wobble = (int) (Math.sin(wx * 0.31D + gz) * 2.2D) + (int) (Math.cos(wz * 0.27D - gx) * 2.2D);
        return dx * dx + dz * dz < (radius + wobble) * (radius + wobble);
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
        return 62;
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
        BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
        BlockState grass = ModBlocks.MOUNTAIN_GRASS_BLOCK.get().defaultBlockState();
        BlockState dirt = Blocks.DIRT.defaultBlockState();
        BlockState track = ModBlocks.FIELD_TRACK.get().defaultBlockState();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int wx = minX + lx;
                int wz = minZ + lz;
                int surface = getSurfaceY(wx, wz);
                boolean onTrack = isTrack(wx, wz);
                for (int y = -64; y <= surface; y++) {
                    pos.set(lx, y, lz);
                    if (y <= -60) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y < surface - 4) {
                        chunk.setBlockState(pos, y < -20 ? deepslate : stone, false);
                    } else if (y < surface) {
                        chunk.setBlockState(pos, dirt, false);
                    } else if (onTrack) {
                        chunk.setBlockState(pos, track, false);
                    } else {
                        chunk.setBlockState(pos, grass, false);
                    }
                }
                for (int y = surface + 1; y <= surface + 3; y++) {
                    pos.set(lx, y, lz);
                    chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), false);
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
        RandomSource rng = RandomSource.create(level.getSeed()
                ^ (cx * 0x2545F4914F6CDD1DL + cz * 0x9E3779B97F4A7C15L));

        // The transmission line: a pylon every PYLON_SPACING blocks, each with the wires
        // running from it to the next one, sagging as they go.
        int firstPylonZ = Math.floorDiv(minZ - PYLON_SPACING, PYLON_SPACING) * PYLON_SPACING;
        for (int pz = firstPylonZ; pz < minZ + 16 + PYLON_SPACING; pz += PYLON_SPACING) {
            if (pz >= minZ - 4 && pz < minZ + 16) {
                placePylon(chunk, minX, minZ, trackX(pz) + 7, pz);
            }
            drawWires(chunk, minX, minZ, pz);
        }

        // flowers: the reference grass is dusted with small white heads
        for (int i = 0; i < 14; i++) {
            int wx = minX + rng.nextInt(16);
            int wz = minZ + rng.nextInt(16);
            if (isTrack(wx, wz)) {
                continue;
            }
            int surface = getSurfaceY(wx, wz);
            int roll = rng.nextInt(11);
            if (roll < 4) {
                setInChunk(chunk, minX, minZ, wx, surface + 1, wz, Blocks.OXEYE_DAISY.defaultBlockState());
            } else if (roll < 6) {
                setInChunk(chunk, minX, minZ, wx, surface + 1, wz, Blocks.GRASS.defaultBlockState());
            } else if (roll == 6) {
                setInChunk(chunk, minX, minZ, wx, surface + 1, wz, Blocks.FERN.defaultBlockState());
            }
        }

        // The copses: a sparse scatter of spruce and oak inside every grove cell, with a
        // fern or two underneath. Nothing on the track, and never on a cliffless steep slope.
        for (int gz = minZ - 1; gz < minZ + 17; gz++) {
            for (int gx = minX - 1; gx < minX + 17; gx++) {
                if (!inGrove(gx, gz) || isTrack(gx, gz)) {
                    continue;
                }
                int surface = getSurfaceY(gx, gz);
                // one trunk per column at most, and only where the roll says so
                if (Math.floorMod(gx * 7349 + gz * 9151, 100) >= 9) {
                    continue;
                }
                // not right next to another trunk
                boolean crowded = false;
                for (int ox = -2; ox <= 2 && !crowded; ox++) {
                    for (int oz = -2; oz <= 2; oz++) {
                        if ((ox == 0 && oz == 0) || !inGrove(gx + ox, gz + oz)) {
                            continue;
                        }
                        if (Math.floorMod((gx + ox) * 7349 + (gz + oz) * 9151, 100) < 9) {
                            crowded = true;
                            break;
                        }
                    }
                }
                if (crowded) {
                    continue;
                }
                boolean spruce = Math.floorMod(gx * 31 + gz * 17, 3) != 0;
                plantTree(chunk, minX, minZ, gx, surface + 1, gz, spruce);
            }
        }

        // The stone stairway back up to Sky City, and the cloud gate at its top.
        if (STAIRS_X >= minX - 1 && STAIRS_X < minX + 17 && STAIRS_Z >= minZ - 1 && STAIRS_Z < minZ + 17) {
            placeSkyStairs(chunk, minX, minZ);
        }

        // A portal back into the Infinite Caves, at a fixed spot near spawn.
        if (44 >= minX && 44 < minX + 16 && -6 >= minZ && -6 < minZ + 16) {
            int y = getSurfaceY(44, -6);
            for (int dy = 0; dy < 3; dy++) {
                setInChunk(chunk, minX, minZ, 44, y + 1 + dy, -6,
                        ModBlocks.INFINITE_CAVES_PORTAL.get().defaultBlockState());
            }
            setInChunk(chunk, minX, minZ, 44, y, -6, Blocks.STONE_BRICKS.defaultBlockState());
        }
    }

    /**
     * One lattice pylon: four splayed legs that taper inward, four horizontal belts, three
     * cross-arms with insulators hanging off them. Built at the top of whatever hill it stands
     * on, so it always reads as a pylon on a ridge.
     */
    private static void placePylon(ChunkAccess chunk, int minX, int minZ, int cx, int cz) {
        BlockState steel = ModBlocks.PYLON_STEEL.get().defaultBlockState();
        int baseY = 0;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                baseY = Math.max(baseY, getSurfaceY(cx + dx, cz + dz));
            }
        }
        // legs and belts
        for (int y = 0; y <= PYLON_HEIGHT; y++) {
            double t = y / (double) PYLON_HEIGHT;
            int half = Math.max(1, (int) Math.round(4.0D - 3.0D * t));
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sz = -1; sz <= 1; sz += 2) {
                    setInChunk(chunk, minX, minZ, cx + sx * half, baseY + y, cz + sz * half, steel);
                }
            }
            if (y % 5 == 0) {
                for (int d = -half; d <= half; d++) {
                    setInChunk(chunk, minX, minZ, cx + d, baseY + y, cz - half, steel);
                    setInChunk(chunk, minX, minZ, cx + d, baseY + y, cz + half, steel);
                    setInChunk(chunk, minX, minZ, cx - half, baseY + y, cz + d, steel);
                    setInChunk(chunk, minX, minZ, cx + half, baseY + y, cz + d, steel);
                }
            }
            // the diagonal lattice: a cross brace every few blocks
            if (y % 4 == 2) {
                int brace = Math.max(1, (int) Math.round(4.0D - 3.0D * ((y + 2) / (double) PYLON_HEIGHT)));
                for (int d = 1; d < brace; d++) {
                    setInChunk(chunk, minX, minZ, cx - brace + d, baseY + y, cz - brace, steel);
                    setInChunk(chunk, minX, minZ, cx + brace - d, baseY + y, cz + brace, steel);
                }
            }
        }
        // three cross-arms with insulators
        for (int armY : new int[]{baseY + PYLON_HEIGHT - 14, baseY + PYLON_HEIGHT - 8,
                baseY + PYLON_HEIGHT - 2}) {
            for (int dx = -9; dx <= 9; dx++) {
                setInChunk(chunk, minX, minZ, cx + dx, armY, cz, steel);
            }
            for (int dx : new int[]{-9, -5, 5, 9}) {
                setInChunk(chunk, minX, minZ, cx + dx, armY - 1, cz, Blocks.GLASS.defaultBlockState());
            }
        }
    }

    /**
     * The wires between the pylon at {@code pz} and the one at {@code pz + PYLON_SPACING}: a
     * catenary of steel, dropping and rising again over the hill.
     */
    private static void drawWires(ChunkAccess chunk, int minX, int minZ, int pz) {
        BlockState wire = ModBlocks.PYLON_STEEL.get().defaultBlockState();
        int nextZ = pz + PYLON_SPACING;
        int y0 = getSurfaceY(trackX(pz) + 7, pz);
        int y1 = getSurfaceY(trackX(nextZ) + 7, nextZ);
        int startY = Math.max(y0, y1) + PYLON_HEIGHT - 14;
        int from = Math.max(pz, minZ - 1);
        int to = Math.min(nextZ, minZ + 16);
        for (int z = from; z <= to; z++) {
            double t = (z - pz) / (double) PYLON_SPACING;
            double sag = -Math.sin(t * Math.PI) * 9.0D;
            int y = (int) Math.round(startY + sag);
            for (int dx : new int[]{-9, -5, 5, 9}) {
                setInChunk(chunk, minX, minZ, trackX(z) + 7 + dx, y, z, wire);
            }
        }
    }

    private static void placeSkyStairs(ChunkAccess chunk, int minX, int minZ) {
        int baseY = getSurfaceY(STAIRS_X, STAIRS_Z);
        BlockState stair = Blocks.STONE_BRICKS.defaultBlockState();
        for (int step = 0; step < 40; step++) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    setInChunk(chunk, minX, minZ, STAIRS_X + dx, baseY + step, STAIRS_Z + dz, stair);
                    setInChunk(chunk, minX, minZ, STAIRS_X + dx, baseY + step + 1, STAIRS_Z + dz,
                            Blocks.AIR.defaultBlockState());
                }
            }
        }
        // the cloud gate at the top takes you back to Sky City
        for (int dy = 1; dy <= 3; dy++) {
            setInChunk(chunk, minX, minZ, STAIRS_X, baseY + 41 + dy, STAIRS_Z,
                    ModBlocks.MOUNTAIN_SKY_GATE.get().defaultBlockState());
        }
    }

    /**
     * A small conifer or a small broadleaf. Kept to six or seven blocks tall on purpose: the
     * reference forests are bushes on a hillside, not a canopy over the player's head.
     */
    private static void plantTree(ChunkAccess chunk, int minX, int minZ, int wx, int baseY, int wz,
                                  boolean spruce) {
        RandomSource rng = RandomSource.create(wx * 0x9E3779B97F4A7C15L ^ wz * 0x2545F4914F6CDD1DL);
        int trunk = spruce ? 6 : 5;
        BlockState log = spruce ? Blocks.SPRUCE_LOG.defaultBlockState() : Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = spruce ? Blocks.SPRUCE_LEAVES.defaultBlockState()
                : Blocks.OAK_LEAVES.defaultBlockState();

        for (int dy = 0; dy < trunk; dy++) {
            setInChunk(chunk, minX, minZ, wx, baseY + dy, wz, log);
        }
        if (spruce) {
            // a cone: widest at the bottom, narrowing to one block at the top
            for (int layer = 0; layer < 4; layer++) {
                int y = baseY + trunk - 3 + layer;
                int r = 2 - layer / 2;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) + Math.abs(dz) > r + 1) {
                            continue;
                        }
                        setInChunk(chunk, minX, minZ, wx + dx, y, wz + dz, leaves);
                    }
                }
            }
            setInChunk(chunk, minX, minZ, wx, baseY + trunk, wz, leaves);
            setInChunk(chunk, minX, minZ, wx, baseY + trunk + 1, wz, leaves);
        } else {
            // a round-ish crown
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = trunk - 2; dy <= trunk + 1; dy++) {
                        int d = Math.abs(dx) + Math.abs(dz) + Math.abs(dy - trunk);
                        if (d > 4 || rng.nextInt(7) == 0) {
                            continue;
                        }
                        setInChunk(chunk, minX, minZ, wx + dx, baseY + dy, wz + dz, leaves);
                    }
                }
            }
        }
        // and a flower or a fern at the foot of the trunk
        setInChunk(chunk, minX, minZ, wx + 1, baseY, wz, Blocks.FERN.defaultBlockState());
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
            if (y <= -60) {
                states[i] = Blocks.BEDROCK.defaultBlockState();
            } else if (y < surface - 4) {
                states[i] = Blocks.STONE.defaultBlockState();
            } else if (y < surface) {
                states[i] = Blocks.DIRT.defaultBlockState();
            } else if (y == surface) {
                states[i] = isTrack(x, z) ? ModBlocks.FIELD_TRACK.get().defaultBlockState()
                        : ModBlocks.MOUNTAIN_GRASS_BLOCK.get().defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Under World: Endless Mountains");
        info.add("surface: " + getSurfaceY(pos.getX(), pos.getZ())
                + ", track " + Math.abs(pos.getX() - trackX(pos.getZ())) + "m");
    }
}
