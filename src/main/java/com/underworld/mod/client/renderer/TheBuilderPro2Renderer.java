package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheBuilderPro2Entity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * the_builder_pro2 — a former player: grey armoured torso with a red chest plate and
 * a red mask, an antler crown of dead branches, long arms and blue legs.
 */
public class TheBuilderPro2Renderer extends GeoEntityRenderer<TheBuilderPro2Entity> {
    public TheBuilderPro2Renderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<TheBuilderPro2Entity>(UnderWorldMod.id("the_builder_pro2"), true)
                .withAltTexture(UnderWorldMod.id("the_builder_pro2/the_builder_pro2")));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.55F;
    }
}
