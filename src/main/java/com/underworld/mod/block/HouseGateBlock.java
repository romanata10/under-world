package com.underworld.mod.block;

import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.UUID;

/**
 * The iron gate of The House. It stays locked (and silent) until the lever puzzle
 * is solved; once unlocked it carries the player back to the Overworld.
 */
public class HouseGateBlock extends Block {
    public static final BooleanProperty UNLOCKED = BooleanProperty.create("unlocked");

    public HouseGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(UNLOCKED, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UNLOCKED);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        tryLeave(level, pos, state, entity);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        tryLeave(level, pos, state, entity);
    }

    private static void tryLeave(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!state.getValue(UNLOCKED) || !(entity instanceof ServerPlayer player) || player.isOnPortalCooldown()) {
            return;
        }
        player.setPortalCooldown(120);
        level.playSound(null, pos, ModSounds.HOUSE_GATE.get(), SoundSource.AMBIENT, 1.4F, 1.1F);
        UUID id = player.getUUID();
        UnderWorldEventDirector.schedule(1, () -> {
            ServerPlayer p = serverLevel.getServer().getPlayerList().getPlayer(id);
            if (p != null && p.isAlive() && p.level() == serverLevel) {
                ModDimensions.returnFromTheHouse(p);
            }
        });
    }
}
