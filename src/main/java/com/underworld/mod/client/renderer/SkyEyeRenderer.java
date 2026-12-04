package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.SkyEyeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/**
 * "sky eye" - the resident of the Sky House, and the same drawing as "the eyes", only cut to a
 * circle: dark rim, bloodshot sclera, crimson iris ring, huge pupil.
 */
public class SkyEyeRenderer extends FlatWatcherRenderer<SkyEyeEntity> {
    public SkyEyeRenderer(EntityRendererProvider.Context context) {
        super(context,
                UnderWorldMod.id("textures/entity/sky_eye/sky_eye.png"),
                UnderWorldMod.id("textures/entity/sky_eye/sky_eye_glow.png"),
                0.35F);
    }

    @Override
    protected float[] quadSize(SkyEyeEntity entity) {
        return new float[]{1.7F, 1.7F};
    }

    /** It lives indoors, so it wanders in a small circle instead of hanging still. */
    @Override
    protected float[] drift(SkyEyeEntity entity, float partialTick) {
        float t = (entity.tickCount + partialTick) * 0.014F;
        return new float[]{Mth.cos(t) * 0.55F, Mth.sin(t * 1.3F) * 0.55F};
    }

    @Override
    protected int blinkPeriodTicks() {
        return 150;
    }
}
