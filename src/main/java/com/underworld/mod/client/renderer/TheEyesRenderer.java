package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheEyesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * "the eyes" - the enormous eye from the reference photograph, redrawn as pixel art.
 *
 * <p>The reference is one wide almond: pale, bloodshot pink sclera, a thin dark lid line, one
 * enormous black pupil with a single hard white highlight. The quad keeps those proportions
 * exactly (roughly two to one), and the blink is a squash of the same picture rather than a
 * second texture, so it never pops.
 */
public class TheEyesRenderer extends FlatWatcherRenderer<TheEyesEntity> {
    public TheEyesRenderer(EntityRendererProvider.Context context) {
        super(context,
                UnderWorldMod.id("textures/entity/the_eyes/the_eyes.png"),
                UnderWorldMod.id("textures/entity/the_eyes/the_eyes_glow.png"),
                0.0F);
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
