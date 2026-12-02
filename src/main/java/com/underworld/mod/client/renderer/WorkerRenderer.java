package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * worker — the_computer_boy_: a black-suited former player wearing a skin whose face
 * is a CRT monitor. Eleven skins are used (the tube is the only expressive part of him)
 * and each one has its own glowmask, so only the screen itself is lit.
 *
 * <p>His player name floats over the monitor the way a real player's nametag does — he
 * is, after all, still wearing it.
 */
@OnlyIn(Dist.CLIENT)
public class WorkerRenderer extends GeoEntityRenderer<WorkerEntity> {
    private static final Component NAME =
            Component.literal("the_computer_boy_").setStyle(Style.EMPTY.withColor(0xC9CDD6));
    private static final float NAME_SCALE = 0.025F;

    public WorkerRenderer(EntityRendererProvider.Context context) {
        super(context, new WorkerModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.45F;
    }

    @Override
    public void render(WorkerEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        this.renderHeldItem(entity, poseStack, bufferSource, packedLight);
        this.renderNameTag(entity, poseStack, bufferSource);
    }

    /**
     * Whatever his owner handed him, drawn in his right hand. The rig has a hand_r bone at
     * roughly hip height, x -5.2, y 7 - so the item is anchored there and swung slightly
     * forward the way a held tool sits in a player's hand.
     */
    private void renderHeldItem(WorkerEntity entity, PoseStack poseStack, MultiBufferSource bufferSource,
                                int packedLight) {
        ItemStack held = entity.getHeldItem();
        if (held.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        // GeckoLib renders in model space: 16 units per block, so divide by 16.
        poseStack.translate(-5.2F / 16.0F, 7.1F / 16.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-50.0F));
        poseStack.scale(0.85F, 0.85F, 0.85F);
        Minecraft.getInstance().getItemRenderer().renderStatic(held, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                poseStack, bufferSource, entity.level(), entity.getId());
        poseStack.popPose();
    }

    private void renderNameTag(WorkerEntity entity, PoseStack poseStack, MultiBufferSource bufferSource) {
        Minecraft mc = Minecraft.getInstance();
        if (entity.isInvisible() || entity.isDiscrete()) {
            return;
        }
        double distSq = this.entityRenderDispatcher.distanceToSqr(entity);
        if (distSq > 64.0D * 64.0D) {
            return;
        }
        Font font = this.getFont();
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() + 0.55D, 0.0D);
        poseStack.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(-NAME_SCALE, -NAME_SCALE, NAME_SCALE);
        Matrix4f matrix = poseStack.last().pose();
        float x = -font.width(NAME) / 2.0F;
        // background plaque, exactly like a vanilla nametag
        int bgAlpha = (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
        font.drawInBatch(NAME, x, 0.0F, 0xC9CDD6, false, matrix, bufferSource,
                Font.DisplayMode.SEE_THROUGH, bgAlpha, 0xF000F0);
        font.drawInBatch(NAME, x, 0.0F, -1, false, matrix, bufferSource,
                Font.DisplayMode.NORMAL, 0, 0xF000F0);
        poseStack.popPose();
    }
}
