package com.underworld.mod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A spring of water hanging in mid-air: water without a source, in a place water has no
 * business being. It stays where it appears and pours nothing - which is the point.
 */
public class SkySpringBlock extends Block {
    /** Ageing flag so it visibly "settles" after a while. */
    public static final BooleanProperty SETTLED = BooleanProperty.create("settled");

    public SkySpringBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SETTLED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SETTLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(SETTLED, true);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextInt(3) != 0) {
                continue;
            }
            BlockPos neighbour = pos.below();
            if (level.getBlockState(neighbour).is(Blocks.WATER)) {
                continue;
            }
            double x = pos.getX() + 0.5D + direction.getStepX() * 0.55D + (random.nextDouble() - 0.5D) * 0.4D;
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + 0.5D + direction.getStepZ() * 0.55D + (random.nextDouble() - 0.5D) * 0.4D;
            level.addParticle(ParticleTypes.FALLING_WATER, x, y, z, 0.0D, -0.08D, 0.0D);
        }
        if (random.nextInt(22) == 0) {
            level.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5D, pos.getY() + 0.05D, pos.getZ() + 0.5D,
                    0.0D, 0.0D, 0.0D);
        }
    }
}
