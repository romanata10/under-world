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
 * The star: three stacked sprites, the way a light is drawn rather than a model.
 *
 * <ol>
 *   <li>a wide soft halo, breathing slowly;</li>
 *   <li>eight thin rays, spinning the other way, which is what makes it twinkle;</li>
 *   <li>a small hard four-point core, never quite steady.</li>
 * </ol>
 *
 * <p>All of it is full-bright, so a star cuts through the darkest night, and none of it casts a
 * shadow, because light does not.
 */
public class StarRenderer extends EntityRenderer<StarEntity> {
    private static final ResourceLocation HALO = UnderWorldMod.id("textures/entity/star/star_halo.png");
    private static final ResourceLocation CORE = UnderWorldMod.id("textures/entity/star/star_core.png");
    private static final ResourceLocation SPARKLE = UnderWorldMod.id("textures/entity/star/star_sparkle.png");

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

        float t = entity.tickCount + partialTick;
        float pulse = 0.86F + 0.14F * Mth.sin(t * 0.18F);

        // halo: soft, wide, barely turning
        poseStack.pushPose();
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.sin(t * 0.05F) * 12.0F));
        drawQuad(poseStack, buffers, HALO, 1.75F * pulse, 255, 255, 255, 170);
        poseStack.popPose();

        // rays: thin, spinning the other way
        poseStack.pushPose();
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-t * 1.1F));
        drawQuad(poseStack, buffers, SPARKLE, 2.05F * pulse, 255, 250, 214, 190);
        poseStack.popPose();

        // core: small and hard
        poseStack.pushPose();
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(t * 0.4F));
        drawQuad(poseStack, buffers, CORE, 0.55F * pulse, 255, 255, 255, 255);
        poseStack.popPose();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    private static void drawQuad(PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture,
                                 float half, int r, int g, int b, int alpha) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(texture));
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
