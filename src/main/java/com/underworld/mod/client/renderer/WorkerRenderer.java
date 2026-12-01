package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * worker — a former player in a black suit with a CRT monitor for a head and a long
 * cable tail ending in a wall plug. The monitor face swaps between a volume icon
 * (idle, he hears nothing) and question marks (he is hunting a sound).
 */
public class WorkerRenderer extends EntityRenderer<WorkerEntity> {
    private static final ResourceLocation WORKER_SKIN =
            UnderWorldMod.id("textures/entity/worker/worker.png");
    private static final ResourceLocation WHITE =
            UnderWorldMod.id("textures/entity/worker/white.png");

    private final PlayerModel<WorkerEntity> model;

    public WorkerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        this.shadowRadius = 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(WorkerEntity entity) {
        return WORKER_SKIN;
    }

    @Override
    public void render(WorkerEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        boolean alert = entity.hasHeardSomething();
        int state = entity.getWorkerState();

        this.model.young = false;
        this.model.crouching = false;
        this.model.attackTime = 0.0F;
        this.model.setAllVisible(true);
        // the skin head and hat are hidden: the CRT monitor below replaces them
        this.model.head.visible = false;
        this.model.hat.visible = false;

        float bodyRot = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        float age = entity.tickCount + partialTick;
        float limbSwing = entity.walkAnimation.position(partialTick);
        float limbSwingAmount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));
        float headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());

        this.model.setupAnim(entity, limbSwing, limbSwingAmount, age,
                headRot - bodyRot, headPitch);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        poseStack.scale(-0.9375F, -0.9375F, 0.9375F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entityCutoutNoCull(WORKER_SKIN));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        this.model.renderToBuffer(poseStack, vc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);

        // Everything below lives in model space: a monitor sits where the head would be
        // (y ~ 24..32) and the cable tail drags behind the feet (y ~ 0..2).
        VertexConsumer solid = bufferSource.getBuffer(RenderType.entitySolid(WHITE));
        float glow = state == WorkerEntity.STATE_HUNTING ? 1.0F
                : state == WorkerEntity.STATE_SEARCHING ? 0.7F : 0.3F;

        // Bezel
        drawBox(poseStack, solid, packedLight, -4.0F, 24.0F, -4.0F, 4.0F, 34.0F, 4.0F,
                0.90F, 0.91F, 0.93F, 1.0F);
        // Screen, slightly proud of the bezel on the face side (-Z in model space)
        drawBox(poseStack, solid, packedLight, -3.0F, 25.0F, -5.0F, 3.0F, 33.0F, -4.0F,
                0.06F + 0.18F * glow, 0.10F + 0.42F * glow, 0.14F + 0.72F * glow, 1.0F);
        // Status LEDs on the bezel side
        drawBox(poseStack, solid, packedLight, 4.0F, 31.0F, -1.5F, 4.6F, 32.6F, -0.2F, 0.90F, 0.14F, 0.10F, 1.0F);
        drawBox(poseStack, solid, packedLight, 4.0F, 28.4F, -1.5F, 4.6F, 30.0F, -0.2F, 0.16F, 0.86F, 0.24F, 1.0F);
        drawBox(poseStack, solid, packedLight, 4.0F, 25.8F, -1.5F, 4.6F, 27.4F, -0.2F, 0.10F, 0.10F, 0.10F, 1.0F);
        // Antenna
        drawBox(poseStack, solid, packedLight, 2.6F, 34.0F, -0.4F, 3.4F, 39.0F, 0.4F, 0.86F, 0.87F, 0.89F, 1.0F);

        // Long cable tail: leaves the hip and drags on the floor behind him
        float sway = Mth.sin(age * 0.12F) * 0.6F;
        drawBox(poseStack, solid, packedLight, 1.0F + sway, 0.6F, 2.0F, 2.0F + sway, 1.8F, 20.0F,
                0.06F, 0.06F, 0.08F, 1.0F);
        // The plug at the very end
        drawBox(poseStack, solid, packedLight, 0.4F + sway, 0.2F, 19.4F, 2.6F + sway, 2.4F, 22.0F,
                0.78F, 0.80F, 0.84F, 1.0F);
        // Two prongs sticking out of the plug
        drawBox(poseStack, solid, packedLight, 0.9F + sway, 1.0F, 22.0F, 1.4F + sway, 1.6F, 23.4F,
                0.62F, 0.64F, 0.68F, 1.0F);
        drawBox(poseStack, solid, packedLight, 1.8F + sway, 1.0F, 22.0F, 2.3F + sway, 1.6F, 23.4F,
                0.62F, 0.64F, 0.68F, 1.0F);

        // Question marks hovering over the monitor whenever he is listening for someone
        if (alert) {
            VertexConsumer glint = bufferSource.getBuffer(RenderType.entityTranslucent(WHITE));
            float bob = Mth.sin(age * 0.2F) * 0.4F;
            drawBox(poseStack, glint, 0xF000F0, -0.8F, 39.5F + bob, -0.2F, 0.8F, 42.0F + bob, 0.2F,
                    1.0F, 1.0F, 1.0F, 0.9F);
            drawBox(poseStack, glint, 0xF000F0, -0.8F, 42.8F + bob, -0.2F, 0.8F, 43.6F + bob, 0.2F,
                    1.0F, 1.0F, 1.0F, 0.9F);
            // ...or a low "volume" glyph when he is still idle and listening passively
        } else if (state == WorkerEntity.STATE_IDLE) {
            VertexConsumer glint = bufferSource.getBuffer(RenderType.entityTranslucent(WHITE));
            drawBox(poseStack, glint, 0xF000F0, -1.4F, 39.6F, -0.2F, -0.2F, 41.4F, 0.2F,
                    0.75F, 0.85F, 0.95F, 0.55F);
        }
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void drawBox(PoseStack poseStack, VertexConsumer vc, int packedLight,
                                float x0, float y0, float z0, float x1, float y1, float z1,
                                float r, float g, float b, float a) {
        PoseStack.Pose pose = poseStack.last();
        float px0 = x0 / 16.0F, py0 = y0 / 16.0F, pz0 = z0 / 16.0F;
        float px1 = x1 / 16.0F, py1 = y1 / 16.0F, pz1 = z1 / 16.0F;
        drawQuad(vc, pose, packedLight, r, g, b, a, px0, py0, pz1, px1, py0, pz1, px1, py1, pz1, px0, py1, pz1, 0.0F, 0.0F, 0.0F, 1.0F);
        drawQuad(vc, pose, packedLight, r, g, b, a, px1, py0, pz0, px0, py0, pz0, px0, py1, pz0, px1, py1, pz0, 0.0F, 0.0F, 0.0F, -1.0F);
        drawQuad(vc, pose, packedLight, r, g, b, a, px0, py0, pz0, px0, py0, pz1, px0, py1, pz1, px0, py1, pz0, -1.0F, 0.0F, 0.0F, 0.0F);
        drawQuad(vc, pose, packedLight, r, g, b, a, px1, py0, pz1, px1, py0, pz0, px1, py1, pz0, px1, py1, pz1, 1.0F, 0.0F, 0.0F, 0.0F);
        drawQuad(vc, pose, packedLight, r, g, b, a, px0, py1, pz1, px1, py1, pz1, px1, py1, pz0, px0, py1, pz0, 0.0F, 1.0F, 0.0F, 0.0F);
        drawQuad(vc, pose, packedLight, r, g, b, a, px0, py0, pz0, px1, py0, pz0, px1, py0, pz1, px0, py0, pz1, 0.0F, -1.0F, 0.0F, 0.0F);
    }

    private static void drawQuad(VertexConsumer vc, PoseStack.Pose pose, int light,
                                 float r, float g, float b, float a,
                                 float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3,
                                 float nx, float ny, float nz) {
        vc.vertex(pose.pose(), x0, y0, z0).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x1, y1, z1).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x2, y2, z2).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), nx, ny, nz).endVertex();
        vc.vertex(pose.pose(), x3, y3, z3).color(r, g, b, a).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(), nx, ny, nz).endVertex();
    }
}
