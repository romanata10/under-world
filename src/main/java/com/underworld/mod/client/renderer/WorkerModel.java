package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.WorkerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

/**
 * worker — eleven CRT faces on one body.
 *
 * <p>The whole expression of the entity lives on the monitor, so instead of a bone
 * animation the tube swaps texture: calm cursor, "?", a sound waveform while he
 * searches, "!" while he runs you down, and the little smiley set that only shows up
 * once the secret taming option has been used. Every skin has a matching
 * {@code *_glowmask}, so on each of them exactly the screen (and nothing else) lights up.
 */
public class WorkerModel extends DefaultedEntityGeoModel<WorkerEntity> {
    private static final ResourceLocation[] SCREENS = {
            UnderWorldMod.id("textures/entity/worker/worker.png"),              // CALM
            UnderWorldMod.id("textures/entity/worker/worker_alert.png"),       // ALERT "?"
            UnderWorldMod.id("textures/entity/worker/worker_listen.png"),      // LISTEN waveform
            UnderWorldMod.id("textures/entity/worker/worker_bang.png"),        // BANG "!"
            UnderWorldMod.id("textures/entity/worker/worker_smile_d.png"),     // :D
            UnderWorldMod.id("textures/entity/worker/worker_smile_3.png"),     // :3
            UnderWorldMod.id("textures/entity/worker/worker_smile_p.png"),     // :P
            UnderWorldMod.id("textures/entity/worker/worker_smile_wink.png"),  // ;)
            UnderWorldMod.id("textures/entity/worker/worker_smile_owo.png"),   // OwO
            UnderWorldMod.id("textures/entity/worker/worker_smile_heart.png"), // <3
            UnderWorldMod.id("textures/entity/worker/worker_smile_eyes.png"),  // O O
    };

    public WorkerModel() {
        super(UnderWorldMod.id("worker"), true);
    }

    @Override
    public ResourceLocation getTextureResource(WorkerEntity animatable) {
        int face = animatable.getScreenFace();
        if (face < 0 || face >= SCREENS.length) {
            face = 0;
        }
        return SCREENS[face];
    }
}
