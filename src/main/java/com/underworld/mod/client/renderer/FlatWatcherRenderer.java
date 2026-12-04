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
 * A watcher's eye, drawn as four stacked quads so that it reads as a wet, round eyeball rather
 * than a sticker stuck to the sky:
 * <ol>
 *   <li>a soft dark socket, wider than the eye, so it sits <em>in</em> something;</li>
 *   <li>a shaded rim, a slightly squashed copy of the eye in a duller tone, which fakes the
 *       curvature of the sclera;</li>
 *   <li>the eye itself, drawn from the reference photograph's shapes and colours;</li>
 *   <li>an emissive copy of the sclera on top, so the white of the eye glows in the dark.</li>
 * </ol>
 *
 * <p>The quad turns to face whoever is looking, which is what makes the single huge pupil
 * follow you around - the same trick the reference picture plays.
 */
public abstract class FlatWatcherRenderer<T extends AbstractWatcherEntity> extends EntityRenderer<T> {
    private final ResourceLocation texture;
    private final ResourceLocation glow;

    /** Ticks between blinks. */
    protected int blinkPeriodTicks() {
        return 220;
    }

    protected FlatWatcherRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                  float shadowRadius) {
        this(context, texture, null, shadowRadius);
    }

    protected FlatWatcherRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                  ResourceLocation glow, float shadowRadius) {
        super(context);
        this.texture = texture;
        this.glow = glow;
        this.shadowRadius = shadowRadius;
    }

    /** Quad size in blocks, (width, height). */
    protected abstract float[] quadSize(T entity);

    /** Slow sideways drift, so the eye floats instead of being pinned to a point. */
    protected float[] drift(T entity, float partialTick) {
        float t = entity.tickCount + partialTick;
        return new float[]{Mth.sin(t * 0.012F) * 0.35F, Mth.sin(t * 0.021F + 1.1F) * 0.16F};
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        float[] drift = drift(entity, partialTick);
        poseStack.pushPose();
        poseStack.translate(drift[0],
                entity.getBbHeight() * 0.5D + Math.sin((entity.tickCount + partialTick) * 0.06D) * 0.18D,
                drift[1]);

        Entity camera = this.entityRenderDispatcher.camera.getEntity();
        if (camera != null) {
            double dx = camera.getX() - entity.getX();
            double dz = camera.getZ() - entity.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-yaw));
        }
        // a slow roll, so it is never perfectly level
        poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(
                (float) Math.sin((entity.tickCount + partialTick) * 0.021D) * 2.2F));

        float[] size = this.quadSize(entity);
        float halfW = size[0] * 0.5F;
        float halfH = size[1] * 0.5F;

        // A slow blink: the lids come down, the eye narrows to a slit, then opens again.
        float period = this.blinkPeriodTicks();
        float cycle = (entity.tickCount + partialTick) % period;
        float blinkStart = period - 14.0F;
        float blink = 1.0F;
        if (cycle > blinkStart) {
            float t = (cycle - blinkStart) / 14.0F;
            blink = Math.max(0.03F, Math.abs(t * 2.0F - 1.0F));
        }

        Matrix4f pose = poseStack.last().pose();
        Matrix3f norm = poseStack.last().normal();
        int light = LightTexture.FULL_BRIGHT;

        // 1. socket: a soft dark halo, barely there, which stops the eye floating in nothing
        VertexConsumer socket = buffers.getBuffer(RenderType.entityTranslucent(this.texture));
        quad(socket, pose, norm, light, halfW * 1.10F, halfH * 1.24F, -0.05F, 12, 8, 14, 90);

        // 2. rim: the same picture, squashed and dulled, reads as the back of the eyeball
        quad(socket, pose, norm, light, halfW * 0.985F, halfH * blink * 0.90F, -0.025F,
                104, 66, 78, 210);

        // 3. the eye
        quad(socket, pose, norm, light, halfW, halfH * blink, 0.0F, 255, 255, 255, 255);

        // 4. the glow: only the sclera is opaque in this texture, the pupil stays a hole
        if (this.glow != null) {
            VertexConsumer shine = buffers.getBuffer(RenderType.entityTranslucentEmissive(this.glow));
            quad(shine, pose, norm, light, halfW, halfH * blink, 0.008F, 255, 255, 255, 190);
        }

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
