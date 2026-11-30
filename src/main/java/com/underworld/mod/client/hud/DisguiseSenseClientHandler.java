package com.underworld.mod.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.underworld.mod.entity.CaveGiantSpiderEntity;
import com.underworld.mod.entity.HandsEntity;
import com.underworld.mod.entity.TheMimicEntity;
import com.underworld.mod.entity.TreeMimicEntity;
import com.underworld.mod.registry.ModBlocks;
import com.underworld.mod.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Highlights all disguised blocks and disguised entities around the player (visible even through walls)
 * while the 15-second Disguise Sense effect from eating a Distorted Spider Eye is active.
 */
public final class DisguiseSenseClientHandler {
    private static final int BLOCK_SCAN_RADIUS_XZ = 18;
    private static final int BLOCK_SCAN_RADIUS_Y = 12;
    private static final double ENTITY_SCAN_RADIUS = 48.0D;

    private static final List<BlockPos> CACHED_DISGUISED_BLOCKS = new ArrayList<>();
    private static BlockPos lastScanCenter = null;
    private static long lastScanTick = -100L;
    private static int detectedDisguisesCount = 0;

    private DisguiseSenseClientHandler() {}

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null || !player.hasEffect(ModEffects.DISGUISE_SENSE.get())) {
            CACHED_DISGUISED_BLOCKS.clear();
            detectedDisguisesCount = 0;
            return;
        }

        long gameTime = level.getGameTime();
        BlockPos center = player.blockPosition();
        if (lastScanCenter == null
                || gameTime - lastScanTick >= 5L
                || center.distSqr(lastScanCenter) >= 9.0D) {
            refreshBlockCache(level, center);
            lastScanCenter = center;
            lastScanTick = gameTime;
        }

        AABB searchBox = AABB.ofSize(player.position(), ENTITY_SCAN_RADIUS * 2.0D, 40.0D, ENTITY_SCAN_RADIUS * 2.0D);
        List<Entity> disguisedEntities = level.getEntities(player, searchBox, DisguiseSenseClientHandler::isDisguisedEntity);
        detectedDisguisesCount = CACHED_DISGUISED_BLOCKS.size() + disguisedEntities.size();
        if (detectedDisguisesCount == 0) {
            return;
        }

        Vec3 camPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float pulse = 0.72F + 0.28F * Mth.sin((gameTime + event.getPartialTick()) * 0.28F);

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        try {
            VertexConsumer consumer = buffers.getBuffer(RenderType.lines());

            for (BlockPos pos : CACHED_DISGUISED_BLOCKS) {
                BlockState state = level.getBlockState(pos);
                boolean isTrap = state.is(Blocks.TRAPPED_CHEST);
                float r = isTrap ? 1.0F : 0.78F;
                float g = isTrap ? 0.50F : 0.22F;
                float b = isTrap ? 0.14F : 1.0F;
                AABB box = new AABB(pos).inflate(0.015D);
                LevelRenderer.renderLineBox(poseStack, consumer, box, r, g, b, pulse);
                LevelRenderer.renderLineBox(poseStack, consumer, new AABB(pos).deflate(0.18D), r, g, b, pulse * 0.65F);
            }

            for (Entity entity : disguisedEntities) {
                AABB box = entity.getBoundingBox().inflate(0.08D);
                LevelRenderer.renderLineBox(poseStack, consumer, box, 1.0F, 0.18F, 0.78F, 1.0F);
                LevelRenderer.renderLineBox(poseStack, consumer, box.inflate(0.12D), 1.0F, 0.72F, 0.96F, pulse * 0.85F);
            }

            buffers.endBatch(RenderType.lines());
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            poseStack.popPose();
        }
    }

    private static void refreshBlockCache(ClientLevel level, BlockPos center) {
        CACHED_DISGUISED_BLOCKS.clear();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - BLOCK_SCAN_RADIUS_Y);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + BLOCK_SCAN_RADIUS_Y);
        for (int dx = -BLOCK_SCAN_RADIUS_XZ; dx <= BLOCK_SCAN_RADIUS_XZ; dx++) {
            for (int dz = -BLOCK_SCAN_RADIUS_XZ; dz <= BLOCK_SCAN_RADIUS_XZ; dz++) {
                for (int y = minY; y <= maxY; y++) {
                    cursor.set(center.getX() + dx, y, center.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (isDisguisedBlock(state)) {
                        CACHED_DISGUISED_BLOCKS.add(cursor.immutable());
                    }
                }
            }
        }
    }

    public static boolean isDisguisedEntity(Entity entity) {
        if (!entity.isAlive()) {
            return false;
        }
        if (entity instanceof CaveGiantSpiderEntity spider) {
            return spider.isDisguised();
        }
        if (entity instanceof HandsEntity hands) {
            return hands.isDisguised();
        }
        if (entity instanceof TreeMimicEntity tree) {
            return !tree.isAwakened();
        }
        if (entity instanceof TheMimicEntity mimic) {
            return !mimic.isTransformed();
        }
        return entity instanceof Silverfish;
    }

    public static boolean isDisguisedBlock(BlockState state) {
        Block block = state.getBlock();
        return block == ModBlocks.MAZE_FALSE_CEILING.get()
                || block == ModBlocks.GLITCH_BLOCK.get()
                || block == Blocks.INFESTED_STONE
                || block == Blocks.INFESTED_COBBLESTONE
                || block == Blocks.INFESTED_STONE_BRICKS
                || block == Blocks.INFESTED_MOSSY_STONE_BRICKS
                || block == Blocks.INFESTED_CRACKED_STONE_BRICKS
                || block == Blocks.INFESTED_CHISELED_STONE_BRICKS
                || block == Blocks.INFESTED_DEEPSLATE
                || block == Blocks.TRAPPED_CHEST
                || block == Blocks.SUSPICIOUS_SAND
                || block == Blocks.SUSPICIOUS_GRAVEL;
    }

    public static void renderHud(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.hasEffect(ModEffects.DISGUISE_SENSE.get())) {
            return;
        }
        float pulse = 0.5F + 0.5F * Mth.sin((mc.player.tickCount + partialTick) * 0.2F);
        int edgeAlpha = (int) (26 + pulse * 18);
        int borderCol = (edgeAlpha << 24) | 0xC832FF;
        g.fill(0, 0, width, 3, borderCol);
        g.fill(0, height - 3, width, height, borderCol);
        g.fill(0, 3, 3, height - 3, borderCol);
        g.fill(width - 3, 3, width, height - 3, borderCol);

        Component label = Component.translatable("hud.under_world.disguise_sense", detectedDisguisesCount);
        int textW = mc.font.width(label);
        int tx = (width - textW) / 2;
        int ty = 10;
        g.fill(tx - 6, ty - 3, tx + textW + 6, ty + mc.font.lineHeight + 3, 0x90160622);
        g.drawString(mc.font, label, tx, ty, 0xFFF2B6FF, true);
    }
}
