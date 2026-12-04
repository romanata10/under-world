package com.underworld.mod.client.renderer;

import com.underworld.mod.entity.TheEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class TheEyesRenderer extends FlatWatcherRenderer<TheEyesEntity> {
    public TheEyesRenderer(EntityRendererProvider.Context context) {
        super(context, FlatWatcherRenderer.tex("the_eyes/the_eyes.png"), 0.0F);
    }

    @Override
    protected float[] quadSize(TheEyesEntity entity) {
        return new float[]{6.4F, 3.2F};
    }
}
