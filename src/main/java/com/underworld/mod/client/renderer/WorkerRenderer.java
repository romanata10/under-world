package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * worker — the_computer_boy_: a black-suited former player with a CRT monitor for a
 * head (question marks on screen when he hears something) and a long cable tail that
 * ends in a wall plug dragging behind him.
 */
public class WorkerRenderer extends GeoEntityRenderer<WorkerEntity> {
    public WorkerRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<WorkerEntity>(UnderWorldMod.id("worker"), true)
                .withAltTexture(UnderWorldMod.id("worker/worker")));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.5F;
    }
}
