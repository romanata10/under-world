package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.VoidPlayerEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class VoidPlayerRenderer extends EntityRenderer<VoidPlayerEntity> {
    private static final ResourceLocation STEVE_SKIN = DefaultPlayerSkin.getDefaultSkin();
    private static final ResourceLocation VOID_BLACK_SKIN =
            UnderWorldMod.id("textures/entity/void_player/void_black.png");

    private final PlayerModel<VoidPlayerEntity> playerModel;

    public VoidPlayerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.playerModel = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        this.shadowRadius = 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(VoidPlayerEntity entity) {
        return entity.isTransformed() ? VOID_BLACK_SKIN : STEVE_SKIN;
    }

    @Override
    public void render(VoidPlayerEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        boolean transformed = entity.isTransformed();
        float stretch = transformed ? entity.getInterpolatedStretch(partialTick) : 0.0F;

        this.playerModel.young = false;
        this.playerModel.crouching = false;
        this.playerModel.attackTime = 0.0F;
        this.playerModel.setAllVisible(true);

        float bodyRot = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float headRot = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
        float netHeadYaw = headRot - bodyRot;
        float headPitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        float ageInTicks = entity.tickCount + partialTick;
        float limbSwing = entity.walkAnimation.position(partialTick);
        float limbSwingAmount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));

        this.playerModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        if (transformed) {
            // Elongate head/arms awkwardly for the super-black stretched horror silhouette
            this.playerModel.head.y -= stretch * 2.5F;
            this.playerModel.head.zRot += Mth.sin(ageInTicks * 0.55F) * 0.14F * stretch;
            this.playerModel.hat.copyFrom(this.playerModel.head);
            this.playerModel.rightArm.xRot -= stretch * 0.65F;
            this.playerModel.leftArm.xRot -= stretch * 0.65F;
        }

        float scaleXZ = Mth.lerp(stretch, 0.9375F, 0.68F);
        float scaleY = Mth.lerp(stretch, 0.9375F, 1.98F);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
        poseStack.scale(-scaleXZ, -scaleY, scaleXZ);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        ResourceLocation tex = getTextureLocation(entity);
        RenderType renderType = transformed ? RenderType.entitySolid(tex) : this.playerModel.renderType(tex);
        VertexConsumer vc = bufferSource.getBuffer(renderType);
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);

        if (transformed) {
            // Render in absolute pitch-black (#000000) with zero light tint
            this.playerModel.renderToBuffer(poseStack, vc, 0, overlay, 0.0F, 0.0F, 0.0F, 1.0F);
        } else {
            this.playerModel.renderToBuffer(poseStack, vc, packedLight, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
