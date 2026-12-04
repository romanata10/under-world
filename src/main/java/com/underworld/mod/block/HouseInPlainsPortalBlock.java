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
 * The barn door that leads into the endless plain - and, in the plain, the door of the one
 * house that leads back out to Old City.
 *
 * <p>One block, two directions: outside the plain it takes you in, inside the plain it takes
 * you out. That keeps the two ends symmetric no matter which side you touch first.
 */
public class HouseInPlainsPortalBlock extends Block {
    public HouseInPlainsPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof ServerPlayer player) || player.isOnPortalCooldown()) {
            return;
        }
        player.setPortalCooldown(100);
        boolean leaving = ModDimensions.isHouseInPlains(level);
        level.playSound(null, pos, ModSounds.FUN_WORLD_WARP.get(), SoundSource.AMBIENT, 1.2F,
                leaving ? 0.8F : 0.9F);
        UUID id = player.getUUID();
        UnderWorldEventDirector.schedule(1, () -> {
            ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (p == null || !p.isAlive() || p.level() != serverLevel) {
                return;
            }
            if (leaving) {
                ModDimensions.sendToOldCity(p);
            } else {
                ModDimensions.sendToHouseInPlains(p);
            }
        });
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.WITCH,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    0.0D, 0.01D, 0.0D);
        }
    }
}
