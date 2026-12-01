package com.underworld.mod.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The House lamp: dark and inert until the lever puzzle is solved, then it glows
 * and lights the way through the corridor toward the iron gate out of the house.
 */
public class HouseLampBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public HouseLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
