package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.PipeMasterEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PipeMasterRenderer extends GeoEntityRenderer<PipeMasterEntity> {
    public PipeMasterRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<PipeMasterEntity>(UnderWorldMod.id("pipe_master_200"), true)
                .withAltTexture(UnderWorldMod.id("pipe_master_200/pipe_master_200")));
        this.shadowRadius = 0.55F;
    }
}
