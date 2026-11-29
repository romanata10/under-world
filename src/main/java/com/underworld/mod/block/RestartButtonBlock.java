package com.underworld.mod.block;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.event.UnderWorldEventDirector;
import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RestartButtonBlock extends Block {
    public RestartButtonBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && player instanceof ServerPlayer sp && !sp.isOnPortalCooldown()) {
            sp.setPortalCooldown(100);
            level.playSound(null, pos, ModSounds.RESTART_PRESS.get(), SoundSource.BLOCKS, 1.5F, 1.0F);
            MinecraftServer server = serverLevel.getServer();
            Advancement adv = server.getAdvancements().getAdvancement(UnderWorldMod.id("the_frist_test"));
            if (adv != null) {
                AdvancementProgress prog = sp.getAdvancements().getOrStartProgress(adv);
                for (String criterion : prog.getRemainingCriteria()) {
                    sp.getAdvancements().award(adv, criterion);
                }
            }
            sp.displayClientMessage(
                    Component.translatable("message.under_world.beta_ai_restart").withStyle(ChatFormatting.AQUA),
                    false
            );
            java.util.UUID pid = sp.getUUID();
            UnderWorldEventDirector.schedule(1, () -> {
                ServerPlayer p = server.getPlayerList().getPlayer(pid);
                if (p != null && p.isAlive() && p.level() == serverLevel) {
                    ModDimensions.sendToFunWorld(p);
                }
            });
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            level.addParticle(
                    ParticleTypes.END_ROD,
                    pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D,
                    pos.getY() + 1.1D,
                    pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.8D,
                    0.0D, 0.06D, 0.0D
            );
        }
    }
}
