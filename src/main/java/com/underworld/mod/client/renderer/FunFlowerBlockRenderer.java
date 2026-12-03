package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.underworld.mod.block.FunFlowerBlockEntity;
import com.underworld.mod.client.FunFlowerClientState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class FunFlowerBlockRenderer extends GeoBlockRenderer<FunFlowerBlockEntity> {
    /**
     * Flowers only draw close to the camera.
     *
     * <p>They are animated block entities, which is far more expensive per block than a baked
     * model, and a meadow of them could be seen from a long way off. At 32 blocks a flower is a
     * few pixels wide anyway, and the meadow still reads as a meadow because the ground itself
     * is grass; past that distance only the terrain is drawn. This is the single biggest win for
     * frame time in The Fun World.
     */
    private static final int VIEW_DISTANCE = 32;

    public FunFlowerBlockRenderer() {
        super(new FunFlowerBlockModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, FunFlowerBlockEntity animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                // The glow layer is a second full pass over every flower; it only exists to
                // make them shine at night, so in daylight skip it entirely.
                if (!FunFlowerClientState.isNightLook()) {
                    return;
                }
                super.render(poseStack, animatable, bakedModel, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
            }
        });
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    @Override
    public boolean shouldRenderOffScreen(FunFlowerBlockEntity flower) {
        return false;
    }
}
