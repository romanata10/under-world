package com.underworld.mod.world.structure;

import com.mojang.serialization.Codec;
import com.underworld.mod.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * Rare Overworld underground/cave stair shaft with wooden supports & ladders
 * descending to a portal into Infinite Caves.
 */
public class CaveEntranceShaftStructure extends Structure {
    public static final Codec<CaveEntranceShaftStructure> CODEC = simpleCodec(CaveEntranceShaftStructure::new);

    public CaveEntranceShaftStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int surfaceY = context.chunkGenerator().getFirstOccupiedHeight(
                x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
        if (surfaceY < 48) {
            return Optional.empty();
        }
        int maxTopY = Math.min(38, surfaceY - 14);
        int minTopY = 10;
        if (maxTopY <= minTopY) {
            return Optional.empty();
        }
        int y = minTopY + context.random().nextInt(maxTopY - minTopY + 1);
        BlockPos origin = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(new CaveEntranceShaftPiece(origin))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CAVE_ENTRANCE_SHAFT.get();
    }
}
