package com.underworld.mod.client.renderer;

import com.underworld.mod.entity.SkyEyeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class SkyEyeRenderer extends FlatWatcherRenderer<SkyEyeEntity> {
    public SkyEyeRenderer(EntityRendererProvider.Context context) {
        super(context, FlatWatcherRenderer.tex("sky_eye/sky_eye.png"), 0.35F);
    }

    @Override
    protected float[] quadSize(SkyEyeEntity entity) {
        return new float[] {1.9F, 1.9F};
    }
}
