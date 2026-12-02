package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

/**
 * worker — two skins: the quiet CRT and the "?" screen he switches to the moment
 * something makes a sound. Each skin has its own _glowmask, so the question mark
 * is the only thing actually lit up on his face.
 */
public class WorkerModel extends DefaultedEntityGeoModel<WorkerEntity> {
    private static final ResourceLocation CALM_TEXTURE =
            UnderWorldMod.id("textures/entity/worker/worker.png");
    private static final ResourceLocation ALERT_TEXTURE =
            UnderWorldMod.id("textures/entity/worker/worker_alert.png");

    public WorkerModel() {
        super(UnderWorldMod.id("worker"), true);
    }

    @Override
    public ResourceLocation getTextureResource(WorkerEntity animatable) {
        return animatable.isAlert() ? ALERT_TEXTURE : CALM_TEXTURE;
    }
}
