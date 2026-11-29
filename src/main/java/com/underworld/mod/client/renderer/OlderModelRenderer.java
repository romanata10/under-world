package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.OlderModelEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OlderModelRenderer extends GeoEntityRenderer<OlderModelEntity> {
    public OlderModelRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<OlderModelEntity>(UnderWorldMod.id("the_older_models"), true)
                .withAltTexture(UnderWorldMod.id("the_older_models/the_older_models")));
        this.shadowRadius = 0.45F;
    }

    @Override
    public RenderType getRenderType(OlderModelEntity animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
