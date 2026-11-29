package com.underworld.mod.client;

import com.underworld.mod.network.BedrockMiningPacket;
import com.underworld.mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;

public final class BedrockMiningClientHandler {
    public static final int BEDROCK_BREAK_TICKS = 160; // 8 seconds at 20 TPS

    @Nullable
    private static BlockPos diggingPos = null;
    private static int digTicks = 0;

    private BedrockMiningClientHandler() {}

    @SubscribeEvent
    public static void onClientTick(final TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.screen != null || mc.isPaused()) {
            abortDig(mc);
            return;
        }

        if (!mc.level.dimension().equals(Level.OVERWORLD) || mc.player.isCreative() || mc.player.isSpectator()) {
            abortDig(mc);
            return;
        }

        if (!mc.options.keyAttack.isDown()
                || !mc.player.getMainHandItem().is(Items.DIAMOND_PICKAXE)
                || !(mc.hitResult instanceof BlockHitResult bhr)) {
            abortDig(mc);
            return;
        }

        BlockPos hitPos = bhr.getBlockPos();
        if (!mc.level.getBlockState(hitPos).is(Blocks.BEDROCK)
                || mc.player.distanceToSqr(hitPos.getX() + 0.5D, hitPos.getY() + 0.5D, hitPos.getZ() + 0.5D) > 36.0D) {
            abortDig(mc);
            return;
        }

        if (diggingPos == null || !diggingPos.equals(hitPos)) {
            abortDig(mc);
            diggingPos = hitPos.immutable();
            digTicks = 0;
            NetworkHandler.sendBedrockMining(diggingPos, BedrockMiningPacket.ACTION_START);
        }

        digTicks++;
        if (digTicks % 4 == 1) {
            mc.player.swing(InteractionHand.MAIN_HAND);
            mc.particleEngine.crack(diggingPos, bhr.getDirection());
            mc.level.playLocalSound(
                    diggingPos.getX() + 0.5D, diggingPos.getY() + 0.5D, diggingPos.getZ() + 0.5D,
                    SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.35F, 0.65F, false
            );
        }

        int stage = Math.min(9, (digTicks * 10) / BEDROCK_BREAK_TICKS);
        mc.level.destroyBlockProgress(mc.player.getId(), diggingPos, stage);

        if (digTicks >= BEDROCK_BREAK_TICKS) {
            NetworkHandler.sendBedrockMining(diggingPos, BedrockMiningPacket.ACTION_COMPLETE);
            mc.level.destroyBlockProgress(mc.player.getId(), diggingPos, -1);
            diggingPos = null;
            digTicks = 0;
        }
    }

    private static void abortDig(Minecraft mc) {
        if (diggingPos != null) {
            if (mc.level != null && mc.player != null) {
                mc.level.destroyBlockProgress(mc.player.getId(), diggingPos, -1);
            }
            if (mc.getConnection() != null) {
                NetworkHandler.sendBedrockMining(diggingPos, BedrockMiningPacket.ACTION_ABORT);
            }
            diggingPos = null;
            digTicks = 0;
        }
    }
}
