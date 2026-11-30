package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheCubeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TheCubeRenderer extends GeoEntityRenderer<TheCubeEntity> {
    public TheCubeRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<TheCubeEntity>(UnderWorldMod.id("the_cube"), true)
                .withAltTexture(UnderWorldMod.id("the_cube/the_cube")));
        this.shadowRadius = 0.55F;
    }
}
