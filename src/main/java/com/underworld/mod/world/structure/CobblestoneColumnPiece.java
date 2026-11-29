package com.underworld.mod.world.structure;

import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * 6-block-wide weathered cobblestone column generating in the Overworld with
 * an entrance opening at the base and a Freedom Portal hidden inside.
 */
public class CobblestoneColumnPiece extends StructurePiece {
    private final BlockPos origin;

    public CobblestoneColumnPiece(BlockPos origin) {
        super(ModStructures.COBBLESTONE_COLUMN_PIECE.get(), 0,
                new BoundingBox(origin.getX() - 4, origin.getY() - 3, origin.getZ() - 4,
                        origin.getX() + 4, origin.getY() + 28, origin.getZ() + 4));
        this.origin = origin;
    }

    public CobblestoneColumnPiece(CompoundTag tag) {
        super(ModStructures.COBBLESTONE_COLUMN_PIECE.get(), tag);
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
        build(level, box, this.origin, random);
    }

    public static void placeAt(ServerLevel level, BlockPos origin) {
        BoundingBox box = new BoundingBox(
                origin.getX() - 4, origin.getY() - 3, origin.getZ() - 4,
                origin.getX() + 4, origin.getY() + 28, origin.getZ() + 4
        );
        build(level, box, origin, level.getRandom());
    }

    private static void build(ServerLevelAccessor level, BoundingBox box, BlockPos origin, RandomSource rng) {
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState mossy = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        BlockState portal = ModBlocks.FREEDOM_PORTAL.get().defaultBlockState();

        // Exact 6x6 footprint centered around origin: dx in [-3..2], dz in [-3..2]
        for (int dx = -3; dx <= 2; dx++) {
            for (int dz = -3; dz <= 2; dz++) {
                // Solid footing below origin
                for (int dy = -2; dy <= 0; dy++) {
                    setIfInside(level, box, origin.offset(dx, dy, dz), cobble);
                }

                boolean isShell = (dx == -3 || dx == 2 || dz == -3 || dz == 2);
                boolean isDoorway = (dz == -3 && (dx == -1 || dx == 0));

                for (int dy = 1; dy <= 24; dy++) {
                    BlockPos p = origin.offset(dx, dy, dz);
                    if (isDoorway && dy >= 1 && dy <= 3) {
                        setIfInside(level, box, p, Blocks.AIR.defaultBlockState());
                    } else if (isShell) {
                        // Top crenellated / weathered edge at dy=24
                        if (dy == 24 && rng.nextFloat() < 0.35F) {
                            setIfInside(level, box, p, Blocks.AIR.defaultBlockState());
                        } else {
                            BlockState wall = rng.nextFloat() < 0.25F ? mossy : cobble;
                            setIfInside(level, box, p, wall);
                        }
                    } else {
                        // Interior 4x4: portal column at center dy=1..3, hollow shaft above
                        boolean isInnerPortal = (dx == -1 || dx == 0) && (dz == -1 || dz == 0) && dy >= 1 && dy <= 3;
                        if (isInnerPortal) {
                            setIfInside(level, box, p, portal);
                        } else if (dy == 23) {
                            setIfInside(level, box, p, cobble);
                        } else {
                            setIfInside(level, box, p, Blocks.AIR.defaultBlockState());
                        }
                    }
                }
            }
        }
    }

    private static void setIfInside(ServerLevelAccessor level, BoundingBox box, BlockPos pos, BlockState state) {
        if (box.isInside(pos)) {
            level.setBlock(pos, state, 2);
        }
    }
}
