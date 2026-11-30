package com.underworld.mod.client.renderer;

import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.LoverGamesEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LoverGamesRenderer extends GeoEntityRenderer<LoverGamesEntity> {
    public LoverGamesRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<LoverGamesEntity>(UnderWorldMod.id("lover_games_1337"), true)
                .withAltTexture(UnderWorldMod.id("lover_games_1337/lover_games_1337")));
        this.shadowRadius = 0.50F;
    }
}
