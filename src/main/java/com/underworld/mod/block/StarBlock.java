package com.underworld.mod.block;

import com.underworld.mod.event.SkyPresenceEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The star: a small white point of light hanging over the ground.
 *
 * <p>Somebody touches it, the world turns white for five seconds - and the star is gone.
 */
public class StarBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(4.0D, 3.0D, 4.0D, 12.0D, 13.0D, 12.0D);

    public StarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (entity instanceof ServerPlayer player && !player.isSpectator()) {
            SkyPresenceEvents.touchStar(serverLevel, pos, player);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
        double y = pos.getY() + 0.55D + (random.nextDouble() - 0.5D) * 0.6D;
        double z = pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D;
        level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0D, 0.006D, 0.0D);
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.FIREWORK, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
