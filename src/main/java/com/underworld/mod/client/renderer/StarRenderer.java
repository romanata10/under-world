package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.StarEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The star, drawn as two crossed glowing quads: a wide soft halo and a small bright core, both
 * always facing the camera, both full-bright so they cut through a dark night.
 */
public class StarRenderer extends EntityRenderer<StarEntity> {
    private static final ResourceLocation HALO = UnderWorldMod.id("textures/entity/star/star_halo.png");
    private static final ResourceLocation CORE = UnderWorldMod.id("textures/entity/star/star_core.png");

    public StarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(StarEntity entity) {
        return CORE;
    }

    @Override
    public void render(StarEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.5D + entity.renderBob(partialTick), 0.0D);

        Entity camera = this.entityRenderDispatcher.camera.getEntity();
        if (camera != null) {
            double dx = camera.getX() - entity.getX();
            double dz = camera.getZ() - entity.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw));
        }

        float pulse = 0.86F + 0.14F * Mth.sin((entity.tickCount + partialTick) * 0.18F);
        drawQuad(poseStack, buffers, HALO, 1.9F * pulse, 255, 255, 255, 190);
        drawQuad(poseStack, buffers, CORE, 0.42F * pulse, 255, 255, 255, 255);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    private static void drawQuad(PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture,
                                 float half, int r, int g, int b, int alpha) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(texture));
        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f norm = last.normal();
        int light = LightTexture.FULL_BRIGHT;
        vc.vertex(pose, -half, -half, 0.0F).color(r, g, b, alpha).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, half, -half, 0.0F).color(r, g, b, alpha).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, half, half, 0.0F).color(r, g, b, alpha).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, -half, half, 0.0F).color(r, g, b, alpha).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
    }
}
