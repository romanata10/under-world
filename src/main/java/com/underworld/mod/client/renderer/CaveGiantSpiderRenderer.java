package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.CaveGiantSpiderEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class CaveGiantSpiderRenderer extends GeoEntityRenderer<CaveGiantSpiderEntity> {
    private final Map<Integer, LivingEntity> spiderDisguiseCache = new HashMap<>();
    private final Map<Integer, Integer> lastWalkTick = new HashMap<>();

    public CaveGiantSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<CaveGiantSpiderEntity>(UnderWorldMod.id("cave_giant_spider"), true)
                .withAltTexture(UnderWorldMod.id("cave_giant_spider/cave_giant_spider")));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.95F;
    }

    @Override
    public void render(CaveGiantSpiderEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        int disguiseId = entity.getDisguiseId();
        if (CaveGiantSpiderEntity.isOreDisguiseId(disguiseId)) {
            this.shadowRadius = 0.0F;
            BlockState oreState = entity.getOreDisguiseBlockState();
            BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
            poseStack.pushPose();
            poseStack.translate(-0.5D, 0.0D, -0.5D);
            blockRenderer.renderSingleBlock(oreState, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            return;
        }

        if (disguiseId == CaveGiantSpiderEntity.DISGUISE_CAVE_SPIDER
                || disguiseId == CaveGiantSpiderEntity.DISGUISE_SPIDER) {
            LivingEntity dummy = resolveSpiderDummy(entity, disguiseId);
            if (dummy != null) {
                syncDummyState(entity, dummy, disguiseId);
                this.shadowRadius = disguiseId == CaveGiantSpiderEntity.DISGUISE_CAVE_SPIDER ? 0.50F : 0.75F;
                EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
                renderSpiderDummy(dispatcher, dummy, entityYaw, partialTick, poseStack, bufferSource, packedLight);
                return;
            }
        }

        this.shadowRadius = 0.95F;
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Nullable
    private LivingEntity resolveSpiderDummy(CaveGiantSpiderEntity host, int disguiseId) {
        LivingEntity cached = this.spiderDisguiseCache.get(disguiseId);
        if (cached != null && cached.level() == host.level()) {
            return cached;
        }
        EntityType<? extends LivingEntity> type = disguiseId == CaveGiantSpiderEntity.DISGUISE_CAVE_SPIDER
                ? EntityType.CAVE_SPIDER
                : EntityType.SPIDER;
        LivingEntity created = type.create(host.level());
        if (created != null) {
            this.spiderDisguiseCache.put(disguiseId, created);
            this.lastWalkTick.remove(disguiseId);
        }
        return created;
    }

    private void syncDummyState(CaveGiantSpiderEntity host, LivingEntity dummy, int disguiseId) {
        dummy.setPosRaw(host.getX(), host.getY(), host.getZ());
        dummy.xo = host.xo;
        dummy.yo = host.yo;
        dummy.zo = host.zo;
        dummy.yBodyRot = host.yBodyRot;
        dummy.yBodyRotO = host.yBodyRotO;
        dummy.yHeadRot = host.yHeadRot;
        dummy.yHeadRotO = host.yHeadRotO;
        dummy.setYRot(host.getYRot());
        dummy.yRotO = host.yRotO;
        dummy.setXRot(host.getXRot());
        dummy.xRotO = host.xRotO;
        dummy.hurtTime = host.hurtTime;
        dummy.hurtDuration = host.hurtDuration;
        dummy.tickCount = host.tickCount;
        dummy.setOnGround(host.onGround());
        dummy.clearFire();

        Integer prevTick = this.lastWalkTick.get(disguiseId);
        if (prevTick == null || prevTick != host.tickCount) {
            this.lastWalkTick.put(disguiseId, host.tickCount);
            dummy.walkAnimation.update(host.walkAnimation.speed(), 1.0F);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends LivingEntity> void renderSpiderDummy(EntityRenderDispatcher dispatcher, T dummy,
                                                                   float entityYaw, float partialTick,
                                                                   PoseStack poseStack, MultiBufferSource bufferSource,
                                                                   int packedLight) {
        EntityRenderer<T> renderer = (EntityRenderer<T>) dispatcher.getRenderer(dummy);
        renderer.render(dummy, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
