package com.underworld.mod.client.renderer;

import com.underworld.mod.entity.HumansEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

public class HumansRenderer extends MobRenderer<HumansEntity, PlayerModel<HumansEntity>> {
    private static final ResourceLocation STEVE_SKIN = DefaultPlayerSkin.getDefaultSkin();

    public HumansRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<HumansEntity>(context.bakeLayer(ModelLayers.PLAYER), false) {
            @Override
            public void setupAnim(HumansEntity entity, float limbSwing, float limbSwingAmount,
                                  float ageInTicks, float netHeadYaw, float headPitch) {
                super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                applyRandomBodyTwitches(this, entity, ageInTicks);
            }
        }, 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(HumansEntity entity) {
        return STEVE_SKIN;
    }

    private static void applyRandomBodyTwitches(PlayerModel<HumansEntity> model, HumansEntity entity, float ageInTicks) {
        int step = (int) (ageInTicks * 0.25F); // changes every 4 ticks (~0.2s)
        int hash = step * 1103515245 + entity.getId() * 265443576;
        // Twitch occurs sporadically in ~22% of short intervals
        if (Math.floorMod(hash, 9) < 2) {
            int part = Math.floorMod(hash >> 4, 6);
            float rx = (((hash >> 8) & 31) - 15) * 0.11F;
            float ry = (((hash >> 13) & 31) - 15) * 0.11F;
            float rz = (((hash >> 18) & 31) - 15) * 0.11F;
            switch (part) {
                case 0 -> {
                    model.head.xRot += rx;
                    model.head.yRot += ry;
                    model.head.zRot += rz;
                }
                case 1 -> {
                    model.rightArm.xRot += rx * 1.4F;
                    model.rightArm.zRot += rz * 1.4F;
                }
                case 2 -> {
                    model.leftArm.xRot += rx * 1.4F;
                    model.leftArm.zRot += rz * 1.4F;
                }
                case 3 -> {
                    model.rightLeg.xRot += rx;
                    model.rightLeg.zRot += rz * 0.8F;
                }
                case 4 -> {
                    model.leftLeg.xRot += rx;
                    model.leftLeg.zRot += rz * 0.8F;
                }
                default -> {
                    model.body.xRot += rx * 0.5F;
                    model.body.zRot += rz * 0.7F;
                }
            }
            model.hat.copyFrom(model.head);
            model.jacket.copyFrom(model.body);
            model.rightSleeve.copyFrom(model.rightArm);
            model.leftSleeve.copyFrom(model.leftArm);
            model.rightPants.copyFrom(model.rightLeg);
            model.leftPants.copyFrom(model.leftLeg);
        }
    }
}
