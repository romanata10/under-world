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
 * The blue-screen-of-death monitor inside the cobblestone office of Sky City.
 * Touching the screen drops the player into The Office? dimension; touching it
 * again inside the office returns them to Sky City.
 */
public class OfficePortalBlock extends Block {
    public OfficePortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        tryUse(level, pos, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        tryUse(level, pos, entity);
    }

    private static void tryUse(Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof ServerPlayer player) || player.isOnPortalCooldown()) {
            return;
        }
        boolean inOffice = ModDimensions.isTheOffice(serverLevel);
        player.setPortalCooldown(100);
        level.playSound(null, pos, ModSounds.OFFICE_WARP.get(), SoundSource.AMBIENT, 1.3F,
                inOffice ? 1.2F : 0.9F);
        UUID id = player.getUUID();
        UnderWorldEventDirector.schedule(1, () -> {
            ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (p != null && p.isAlive() && p.level() == serverLevel) {
                if (inOffice) {
                    ModDimensions.sendToSkyCity(p);
                } else {
                    ModDimensions.sendToTheOffice(p);
                }
            }
        });
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.END_ROD,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(),
                    0.0D, 0.01D, 0.0D);
        }
    }
}
