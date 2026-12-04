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
 * One flat textured quad, always turned toward the player - but not a paper cut-out: the quad
 * is drawn twice, a darker copy behind and a brighter copy in front, so a big eye reads as a
 * curved shape with depth rather than a sticker. Drawn full-bright, because an eye hanging in
 * the sky is the light source, not a lit object.
 */
public abstract class FlatWatcherRenderer<T extends AbstractWatcherEntity> extends EntityRenderer<T> {
    private final ResourceLocation texture;

    /** Ticks between blinks. */
    protected int blinkPeriodTicks() {
        return 220;
    }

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
        float period = this.blinkPeriodTicks();
        float cycle = (entity.tickCount + partialTick) % period;
        float blinkStart = period - 12.0F;
        float blink = 1.0F;
        if (cycle > blinkStart) {
            float t = (cycle - blinkStart) / 12.0F;
            blink = Math.max(0.04F, Math.abs(t * 2.0F - 1.0F));
        }
        halfH *= blink;

        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f norm = last.normal();
        // eyes are drawn at full brightness: they are the light source, not a lit object
        int light = LightTexture.FULL_BRIGHT;

        // back copy: slightly larger, darker, further away - the curve of the eyeball
        quad(vc, pose, norm, light, halfW * 1.04F, halfH * 1.06F, -0.03F, 90, 70, 82, 190);
        // front copy: the photo itself
        quad(vc, pose, norm, light, halfW, halfH, 0.0F, 255, 255, 255, 240);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    private static void quad(VertexConsumer vc, Matrix4f pose, Matrix3f norm, int light,
                             float halfW, float halfH, float z, int r, int g, int b, int a) {
        vc.vertex(pose, -halfW, -halfH, z).color(r, g, b, a).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, halfW, -halfH, z).color(r, g, b, a).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, halfW, halfH, z).color(r, g, b, a).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(pose, -halfW, halfH, z).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(norm, 0.0F, 0.0F, 1.0F).endVertex();
    }

    public static ResourceLocation tex(String path) {
        return UnderWorldMod.id("textures/entity/" + path);
    }
}
