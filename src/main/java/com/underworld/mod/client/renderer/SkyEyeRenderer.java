package com.underworld.mod.client.renderer;

import com.underworld.mod.entity.SkyEyeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SkyEyeRenderer extends FlatWatcherRenderer<SkyEyeEntity> {
    public SkyEyeRenderer(EntityRendererProvider.Context context) {
        super(context, com.underworld.mod.UnderWorldMod.id("textures/entity/sky_eye/sky_eye.png"), 0.35F);
    }

    @Override
    protected float[] quadSize(SkyEyeEntity entity) {
        return new float[]{1.7F, 1.7F};
    }
}
