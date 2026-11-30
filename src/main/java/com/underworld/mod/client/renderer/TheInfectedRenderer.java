package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheInfectedEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TheInfectedRenderer extends GeoEntityRenderer<TheInfectedEntity> {
    public TheInfectedRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<TheInfectedEntity>(UnderWorldMod.id("the_infected"), true)
                .withAltTexture(UnderWorldMod.id("the_infected/the_infected")));
        this.shadowRadius = 0.50F;
    }
}
