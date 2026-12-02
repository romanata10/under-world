package com.underworld.mod.client.renderer;

import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * worker — the_computer_boy_: a black-suited former player wearing a skin whose face
 * is a CRT monitor. Two skins are used: a dark idle screen, and a lit "?" screen that
 * swaps in as soon as he hears something (his cable tail shoots straight up at the
 * same time). The tail ends in a wall plug that he can drive into the ground.
 */
public class WorkerRenderer extends GeoEntityRenderer<WorkerEntity> {
    public WorkerRenderer(EntityRendererProvider.Context context) {
        super(context, new WorkerModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
    }
}
