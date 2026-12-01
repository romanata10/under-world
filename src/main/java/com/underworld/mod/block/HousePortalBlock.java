package com.underworld.mod.block;

import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * A wooden-door shaped rift at the bottom of the endless Voidcraft shaft that pulls
 * the player into The House.
 */
public class HousePortalBlock extends Block {
    public HousePortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        tryEnter(level, pos, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        tryEnter(level, pos, entity);
    }

    private static void tryEnter(Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof ServerPlayer player) || player.isOnPortalCooldown()) {
            return;
        }
        player.setPortalCooldown(100);
        level.playSound(null, pos, ModSounds.HOUSE_WARP.get(), SoundSource.AMBIENT, 1.35F, 0.85F);
        UUID id = player.getUUID();
        UnderWorldEventDirector.schedule(1, () -> {
            ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (p != null && p.isAlive() && p.level() == serverLevel) {
                ModDimensions.sendToTheHouse(p);
            }
        });
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    0.0D, 0.02D, 0.0D);
        }
    }
}
