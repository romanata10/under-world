package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.HandsEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class HandsRenderer extends GeoEntityRenderer<HandsEntity> {
    private final Map<Integer, LivingEntity> disguiseCache = new HashMap<>();
    private final Map<Integer, Integer> lastWalkTick = new HashMap<>();

    public HandsRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<HandsEntity>(UnderWorldMod.id("hands"), true)
                .withAltTexture(UnderWorldMod.id("hands/hands")));
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
        this.shadowRadius = 0.85F;
    }

    @Override
    public void render(HandsEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        int disguiseId = entity.getDisguiseId();
        if (disguiseId >= 0) {
            LivingEntity dummy = resolveDummy(entity, disguiseId);
            if (dummy != null) {
                syncDummyState(entity, dummy, disguiseId);
                this.shadowRadius = disguiseId == HandsEntity.DISGUISE_CHICKEN ? 0.30F : 0.45F;
                EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
                renderDisguise(dispatcher, dummy, entityYaw, partialTick, poseStack, bufferSource, packedLight);
                return;
            }
        }
        this.shadowRadius = 0.85F;
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Nullable
    private LivingEntity resolveDummy(HandsEntity host, int disguiseId) {
        LivingEntity cached = this.disguiseCache.get(disguiseId);
        if (cached != null && cached.level() == host.level()) {
            return cached;
        }
        EntityType<? extends LivingEntity> type = switch (disguiseId) {
            case HandsEntity.DISGUISE_COW -> EntityType.COW;
            case HandsEntity.DISGUISE_PIG -> EntityType.PIG;
            case HandsEntity.DISGUISE_SHEEP -> EntityType.SHEEP;
            case HandsEntity.DISGUISE_CHICKEN -> EntityType.CHICKEN;
            case HandsEntity.DISGUISE_CREEPER -> EntityType.CREEPER;
            case HandsEntity.DISGUISE_ZOMBIE -> EntityType.ZOMBIE;
            default -> null;
        };
        if (type == null) {
            return null;
        }
        LivingEntity created = type.create(host.level());
        if (created != null) {
            this.disguiseCache.put(disguiseId, created);
            this.lastWalkTick.remove(disguiseId);
        }
        return created;
    }

    private void syncDummyState(HandsEntity host, LivingEntity dummy, int disguiseId) {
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
    private static <T extends LivingEntity> void renderDisguise(EntityRenderDispatcher dispatcher, T dummy,
                                                                float entityYaw, float partialTick,
                                                                PoseStack poseStack, MultiBufferSource bufferSource,
                                                                int packedLight) {
        EntityRenderer<T> renderer = (EntityRenderer<T>) dispatcher.getRenderer(dummy);
        renderer.render(dummy, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
