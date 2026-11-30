package com.underworld.mod.world.structure;

import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Rare Overworld underground/cave structure: a long descending stair shaft reinforced
 * with wooden supports and ladders leading down to a glowing portal into Infinite Caves.
 */
public class CaveEntranceShaftPiece extends StructurePiece {
    private final BlockPos origin;

    public CaveEntranceShaftPiece(BlockPos origin) {
        super(ModStructures.CAVE_ENTRANCE_SHAFT_PIECE.get(), 0,
                new BoundingBox(origin.getX() - 4, origin.getY() - 28, origin.getZ() - 4,
                        origin.getX() + 4, origin.getY() + 6, origin.getZ() + 34));
        this.origin = origin;
    }

    public CaveEntranceShaftPiece(CompoundTag tag) {
        super(ModStructures.CAVE_ENTRANCE_SHAFT_PIECE.get(), tag);
        this.origin = new BlockPos(tag.getInt("OX"), tag.getInt("OY"), tag.getInt("OZ"));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("OX", this.origin.getX());
        tag.putInt("OY", this.origin.getY());
        tag.putInt("OZ", this.origin.getZ());
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        build(level, random, box, this.origin);
    }

    public static void placeAt(ServerLevel level, BlockPos origin) {
        BoundingBox fullBox = new BoundingBox(
                origin.getX() - 4, origin.getY() - 28, origin.getZ() - 4,
                origin.getX() + 4, origin.getY() + 6, origin.getZ() + 34
        );
        build(level, level.getRandom(), fullBox, origin);
    }

    private static void build(ServerLevelAccessor level, RandomSource random, BoundingBox clipBox, BlockPos origin) {
        BlockState cobble = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        BlockState stoneBricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
        BlockState stairs = Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();
        BlockState portal = ModBlocks.INFINITE_CAVES_PORTAL.get().defaultBlockState();

        // 1. Upper entrance landing open on North (-Z) side so nearby caves intersect naturally
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 2; dz++) {
                boolean wallX = Math.abs(dx) == 3;
                boolean frontOpen = (dz == -3 && Math.abs(dx) <= 1);
                setIfInside(level, clipBox, origin.offset(dx, -1, dz), cobble);
                for (int dy = 0; dy <= 4; dy++) {
                    if (dy == 4) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), planks);
                    } else if (wallX || (dz == -3 && !frontOpen)) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), cobble);
                    } else {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), air);
                    }
                }
            }
        }
        // Timber doorway frame at upper cave opening
        for (int dy = 0; dy <= 3; dy++) {
            setIfInside(level, clipBox, origin.offset(-2, dy, -2), log);
            setIfInside(level, clipBox, origin.offset(2, dy, -2), log);
        }
        for (int dx = -2; dx <= 2; dx++) {
            setIfInside(level, clipBox, origin.offset(dx, 3, -2), planks);
        }
        setIfInside(level, clipBox, origin.offset(-2, 1, -3), Blocks.TORCH.defaultBlockState());
        setIfInside(level, clipBox, origin.offset(2, 1, -3), Blocks.TORCH.defaultBlockState());

        // 2. Long descending stair shaft (20 steps down + wooden beam supports + vertical ladder drop at end)
        for (int step = 0; step < 20; step++) {
            int dz = 3 + step;
            int stepY = -step;
            for (int dx = -3; dx <= 3; dx++) {
                boolean isSideWall = Math.abs(dx) == 3;
                setIfInside(level, clipBox, origin.offset(dx, stepY - 1, dz), cobble);
                for (int dy = 0; dy <= 4; dy++) {
                    if (dy == 4) {
                        setIfInside(level, clipBox, origin.offset(dx, stepY + dy, dz),
                                (step % 4 == 0) ? planks : stoneBricks);
                    } else if (isSideWall) {
                        setIfInside(level, clipBox, origin.offset(dx, stepY + dy, dz),
                                (random.nextFloat() < 0.25F) ? cobble : stoneBricks);
                    } else {
                        setIfInside(level, clipBox, origin.offset(dx, stepY + dy, dz), air);
                    }
                }
            }
            // Steps across center 3 blocks
            for (int dx = -1; dx <= 1; dx++) {
                setIfInside(level, clipBox, origin.offset(dx, stepY, dz), stairs);
            }
            // Wooden support beams every 4 steps
            if (step % 4 == 0) {
                for (int dy = 0; dy <= 2; dy++) {
                    setIfInside(level, clipBox, origin.offset(-2, stepY + dy, dz), fence);
                    setIfInside(level, clipBox, origin.offset(2, stepY + dy, dz), fence);
                }
                for (int dx = -2; dx <= 2; dx++) {
                    setIfInside(level, clipBox, origin.offset(dx, stepY + 3, dz), planks);
                }
                if (step % 8 == 0) {
                    setIfInside(level, clipBox, origin.offset(0, stepY + 2, dz), Blocks.LANTERN.defaultBlockState());
                }
            }
        }

        // 3. Final vertical wooden-ladder shaft drop (4 blocks) into the bottom portal chamber
        int topLadderY = -19;
        int bottomFloorY = -26;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = 22; dz <= 25; dz++) {
                boolean border = Math.abs(dx) == 2 || dz == 25;
                for (int dy = bottomFloorY + 1; dy <= topLadderY + 3; dy++) {
                    if (border) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), stoneBricks);
                    } else if (dz >= 23 && Math.abs(dx) <= 1) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), air);
                    }
                }
            }
        }
        // Wooden ladders descending along the northern wall of the drop into the portal hall
        for (int dy = bottomFloorY + 1; dy <= topLadderY; dy++) {
            setIfInside(level, clipBox, origin.offset(0, dy, 23), ladder);
            setIfInside(level, clipBox, origin.offset(-1, dy, 22), planks);
            setIfInside(level, clipBox, origin.offset(0, dy, 22), planks);
            setIfInside(level, clipBox, origin.offset(1, dy, 22), planks);
        }

        // 4. Bottom subterranean portal chamber (dz in [24..33], floor at -26)
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = 24; dz <= 33; dz++) {
                boolean wall = Math.abs(dx) == 3 || dz == 33;
                setIfInside(level, clipBox, origin.offset(dx, bottomFloorY - 1, dz), cobble);
                setIfInside(level, clipBox, origin.offset(dx, bottomFloorY, dz), stoneBricks);
                for (int dy = bottomFloorY + 1; dy <= bottomFloorY + 5; dy++) {
                    if (dy == bottomFloorY + 5) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), cobble);
                    } else if (wall) {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), stoneBricks);
                    } else {
                        setIfInside(level, clipBox, origin.offset(dx, dy, dz), air);
                    }
                }
            }
        }
        // Portal frame at dz = 31 leading to under_world:infinite_caves
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = bottomFloorY + 1; dy <= bottomFloorY + 4; dy++) {
                boolean frame = Math.abs(dx) == 2 || dy == bottomFloorY + 4;
                setIfInside(level, clipBox, origin.offset(dx, dy, 31),
                        frame ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : portal);
            }
        }
        setIfInside(level, clipBox, origin.offset(-2, bottomFloorY + 2, 29), Blocks.SOUL_LANTERN.defaultBlockState());
        setIfInside(level, clipBox, origin.offset(2, bottomFloorY + 2, 29), Blocks.SOUL_LANTERN.defaultBlockState());
    }

    private static void setIfInside(ServerLevelAccessor level, BoundingBox box, BlockPos pos, BlockState state) {
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }
}
