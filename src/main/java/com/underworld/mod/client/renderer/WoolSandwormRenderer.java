package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.WoolSandwormEntity;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class WoolSandwormRenderer extends GeoEntityRenderer<WoolSandwormEntity> {
    public WoolSandwormRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<WoolSandwormEntity>(UnderWorldMod.id("wool_sandworm"), false)
                .withAltTexture(UnderWorldMod.id("wool_sandworm/wool_sandworm")));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 1.4F;
    }

    @Override
    public boolean shouldRender(WoolSandwormEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        if (entity.getWormState() == WoolSandwormEntity.STATE_BURROWED) {
            return false;
        }
        return super.shouldRender(entity, frustum, camX, camY, camZ);
    }
}
