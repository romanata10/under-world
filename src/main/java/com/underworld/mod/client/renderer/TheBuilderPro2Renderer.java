package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheBuilderPro2Entity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * the_builder_pro2 — a corrupted former builder still wearing his old skin, with
 * a stag-antler crown of dead branches and a bright red mask over a half-melted face.
 */
public class TheBuilderPro2Renderer extends EntityRenderer<TheBuilderPro2Entity> {
    private static final ResourceLocation BUILDER_SKIN =
            UnderWorldMod.id("textures/entity/the_builder_pro2/builder.png");

    private final PlayerModel<TheBuilderPro2Entity> model;

    public TheBuilderPro2Renderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        this.shadowRadius = 0.55F;
    }

    @Override
    public ResourceLocation getTextureLocation(TheBuilderPro2Entity entity) {
        return BUILDER_SKIN;
    }

    @Override
    public void render(TheBuilderPro2Entity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        boolean hunting = entity.isHunting();
        float gust = hunting ? 1.0F : 0.35F;

        this.model.young = false;
        this.model.crouching = false;
        this.model.setAllVisible(true);
        this.model.attackTime = 0.0F;

        float bodyRot = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        float netHeadYaw = headRot - bodyRot;
        float headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        float age = entity.tickCount + partialTick;
        float limbSwing = entity.walkAnimation.position(partialTick);
        float limbSwingAmount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));

        this.model.setupAnim(entity, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);

        // Jerky, wrong-looking head tilt while it just stands and stares
        this.model.head.zRot += (hunting ? 0.16F : 0.05F) * Mth.sin(age * (hunting ? 0.9F : 0.15F));
        this.model.hat.copyFrom(this.model.head);
        this.model.rightArm.xRot -= 0.25F * gust;
        this.model.leftArm.xRot -= 0.55F * gust;
        this.model.leftArm.zRot += 0.22F * gust;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        float scale = hunting ? 1.02F : 0.99F;
        poseStack.scale(-0.9375F * scale, -0.9375F * (hunting ? 1.12F : 1.0F), 0.9375F * scale);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        RenderType type = RenderType.entityCutoutNoCull(BUILDER_SKIN);
        VertexConsumer vc = bufferSource.getBuffer(type);
        int overlay = OverlayTexture.NO_OVERLAY;
        float tint = hunting ? 0.92F : 0.72F;
        this.model.renderToBuffer(poseStack, vc, packedLight, overlay, tint, tint, tint, 1.0F);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
