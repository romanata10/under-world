package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * "the eyes": one enormous human eye hanging in the air, drawn from the uploaded photograph of
 * an eye - pale pink sclera with red veins, one huge black pupil, a single white highlight.
 *
 * <p>It is not symmetric and it is not a cartoon sprite: the quad is three times as wide as it
 * is tall, exactly the proportions of the reference, and the blink is a slow squash of that
 * same quad rather than a different picture.
 */
public class TheEyesRenderer extends FlatWatcherRenderer<TheEyesEntity> {
    public TheEyesRenderer(EntityRendererProvider.Context context) {
        super(context, UnderWorldMod.id("textures/entity/the_eyes/the_eyes.png"), 0.0F);
    }

    @Override
    protected float[] quadSize(TheEyesEntity entity) {
        return new float[]{7.2F, 3.8F};
    }

    @Override
    protected int blinkPeriodTicks() {
        return 260;
    }
}
