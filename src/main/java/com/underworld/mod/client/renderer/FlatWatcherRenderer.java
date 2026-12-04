package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.AbstractWatcherEntity;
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
 * One flat textured quad, always turned toward the player.
 *
 * <p>No model, no GeckoLib: an eye hanging in the sky is a picture, and a picture is a quad.
 * It is drawn full-bright so it reads even at night or against a false ceiling.
 */
public abstract class FlatWatcherRenderer<T extends AbstractWatcherEntity> extends EntityRenderer<T> {
    private final ResourceLocation texture;

    protected FlatWatcherRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                  float shadowRadius) {
        super(context);
        this.texture = texture;
        this.shadowRadius = shadowRadius;
    }

    /** Quad size in blocks, (width, height). */
    protected abstract float[] quadSize(T entity);

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() * 0.5D + Math.sin((entity.tickCount + partialTick) * 0.06D) * 0.18D, 0.0D);
        // billboard toward the camera
        Entity camera = this.entityRenderDispatcher.camera.getEntity();
        if (camera != null) {
            double dx = camera.getX() - entity.getX();
            double dz = camera.getZ() - entity.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw));
        }
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
                (float) Math.sin((entity.tickCount + partialTick) * 0.03D) * 1.5F));

        float[] size = this.quadSize(entity);
        float halfW = size[0] * 0.5F;
        float halfH = size[1] * 0.5F;
        // A slow blink, so he is clearly alive
        float cycle = (entity.tickCount + partialTick) % 220.0F;
        float blink = cycle > 208.0F ? Math.max(0.05F, Math.abs(cycle - 214.0F) / 6.0F) : 1.0F;
        halfH *= blink;

        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f norm = last.normal();
        int light = LightTexture.FULL_BRIGHT;

        vc.vertex(pose, -halfW, -halfH, 0.0F).color(255, 255, 255, 235).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, halfW, -halfH, 0.0F).color(255, 255, 255, 235).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, halfW, halfH, 0.0F).color(255, 255, 255, 235).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, -halfW, halfH, 0.0F).color(255, 255, 255, 235).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    public static ResourceLocation tex(String path) {
        return UnderWorldMod.id("textures/entity/" + path);
    }
}
