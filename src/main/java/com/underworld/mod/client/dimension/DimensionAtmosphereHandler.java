package com.underworld.mod.client.dimension;

import com.underworld.mod.registry.ModDimensions;
import com.underworld.mod.world.dimension.BrowserChunkGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class DimensionAtmosphereHandler {
    private DimensionAtmosphereHandler() {}

    @SubscribeEvent
    public static void onComputeFogColor(final ViewportEvent.ComputeFogColor event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (ModDimensions.isFunWorld(level)) {
            float night = FunWorldDimensionEffects.getNightFactor(level, (float) event.getPartialTick());
            event.setRed(Mth.lerp(night, 0.92F, 0.020F));
            event.setGreen(Mth.lerp(night, 0.96F, 0.018F));
            event.setBlue(Mth.lerp(night, 1.00F, 0.032F));
        } else if (ModDimensions.isMaze(level)) {
            event.setRed(0.015F);
            event.setGreen(0.012F);
            event.setBlue(0.020F);
        } else if (ModDimensions.isError(level)) {
            event.setRed(0.75F);
            event.setGreen(0.85F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isTime(level)) {
            event.setRed(0.67F);
            event.setGreen(0.77F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isPlains(level)) {
            float night = level.isNight() ? 1.0F : 0.0F;
            event.setRed(Mth.lerp(night, 0.76F, 0.02F));
            event.setGreen(Mth.lerp(night, 0.80F, 0.02F));
            event.setBlue(Mth.lerp(night, 0.83F, 0.035F));
        } else if (ModDimensions.isWindOcean(level)) {
            event.setRed(0.73F);
            event.setGreen(0.77F);
            event.setBlue(0.81F);
        } else if (ModDimensions.isXp(level)) {
            event.setRed(0.56F);
            event.setGreen(0.78F);
            event.setBlue(0.98F);
        } else if (ModDimensions.isBrowser(level)) {
            var player = Minecraft.getInstance().player;
            boolean corrupt = player != null && "minecraft_free_download".equals(
                    BrowserChunkGenerator.getSiteId(player.getBlockX(), player.getBlockZ()));
            if (corrupt) {
                event.setRed(0.02F);
                event.setGreen(0.02F);
                event.setBlue(0.03F);
            } else {
                event.setRed(0.94F);
                event.setGreen(0.95F);
                event.setBlue(0.98F);
            }
        } else if (ModDimensions.isSkyCity(level)) {
            event.setRed(0.68F);
            event.setGreen(0.85F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isOldCity(level)) {
            event.setRed(0.84F);
            event.setGreen(0.87F);
            event.setBlue(0.90F);
        } else if (ModDimensions.isUnderVoid(level)) {
            event.setRed(0.73F);
            event.setGreen(0.75F);
            event.setBlue(0.78F);
        } else if (ModDimensions.isFreedom(level)) {
            event.setRed(0.84F);
            event.setGreen(0.86F);
            event.setBlue(0.89F);
        } else if (ModDimensions.isPipesDreams(level)) {
            event.setRed(0.01F);
            event.setGreen(0.01F);
            event.setBlue(0.015F);
        } else if (ModDimensions.isHall(level)) {
            event.setRed(0.92F);
            event.setGreen(0.96F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isBetaAi(level)) {
            event.setRed(0.24F);
            event.setGreen(0.48F);
            event.setBlue(0.92F);
        } else if (ModDimensions.isTheVoid(level)) {
            event.setRed(0.005F);
            event.setGreen(0.005F);
            event.setBlue(0.010F);
        } else if (ModDimensions.isOtherBrickWorld(level)) {
            event.setRed(0.76F);
            event.setGreen(0.88F);
            event.setBlue(0.99F);
        } else if (ModDimensions.isCoralReef(level)) {
            float night = CoralReefDimensionEffects.getNightFactor(level, (float) event.getPartialTick());
            event.setRed(Mth.lerp(night, 0.34F, 0.015F));
            event.setGreen(Mth.lerp(night, 0.78F, 0.045F));
            event.setBlue(Mth.lerp(night, 0.90F, 0.11F));
        } else if (ModDimensions.isInfiniteCaves(level)) {
            event.setRed(0.018F);
            event.setGreen(0.018F);
            event.setBlue(0.022F);
        } else if (ModDimensions.isVoidcraft(level)) {
            event.setRed(0.0F);
            event.setGreen(0.0F);
            event.setBlue(0.0F);
        } else if (ModDimensions.isThePlayground(level)) {
            if (event.getCamera().getFluidInCamera() == FogType.NONE) {
                event.setRed(0.76F);
                event.setGreen(0.86F);
                event.setBlue(0.96F);
            }
        } else if (ModDimensions.isTheHouse(level)) {
            event.setRed(0.020F);
            event.setGreen(0.018F);
            event.setBlue(0.016F);
        } else if (ModDimensions.isTheOffice(level)) {
            event.setRed(0.80F);
            event.setGreen(0.87F);
            event.setBlue(0.95F);
        } else if (ModDimensions.isHouseInPlains(level)) {
            event.setRed(0.78F);
            event.setGreen(0.90F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isSkyHouse(level)) {
            event.setRed(0.83F);
            event.setGreen(0.92F);
            event.setBlue(1.00F);
        } else if (ModDimensions.isEndlessMountains(level)) {
            event.setRed(0.76F);
            event.setGreen(0.83F);
            event.setBlue(0.94F);
        } else if (ModDimensions.isTeleporter(level)) {
            event.setRed(0.72F);
            event.setGreen(0.87F);
            event.setBlue(1.00F);
        }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(final net.minecraftforge.client.event.RenderLevelStageEvent event) {
        if (event.getStage() != net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        MoonEyeRenderer.render(level, event.getPartialTick(), event.getProjectionMatrix(), event.getPoseStack());
    }

    @SubscribeEvent
    public static void onRenderFog(final ViewportEvent.RenderFog event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (event.getCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }
        if (ModDimensions.isMaze(level)) {
            event.setNearPlaneDistance(2.0F);
            event.setFarPlaneDistance(24.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isTime(level)) {
            event.setNearPlaneDistance(48.0F);
            event.setFarPlaneDistance(160.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isFunWorld(level)) {
            float night = FunWorldDimensionEffects.getNightFactor(level, (float) event.getPartialTick());
            if (night > 0.2F) {
                event.setNearPlaneDistance(Mth.lerp(night, 20.0F, 4.0F));
                event.setFarPlaneDistance(Mth.lerp(night, 128.0F, 36.0F));
                event.setCanceled(true);
            }
        } else if (ModDimensions.isPlains(level)) {
            if (level.isNight()) {
                event.setNearPlaneDistance(4.0F);
                event.setFarPlaneDistance(46.0F);
            } else {
                event.setNearPlaneDistance(32.0F);
                event.setFarPlaneDistance(112.0F);
            }
            event.setCanceled(true);
        } else if (ModDimensions.isWindOcean(level)) {
            event.setNearPlaneDistance(16.0F);
            event.setFarPlaneDistance(72.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isBrowser(level)) {
            var player = Minecraft.getInstance().player;
            if (player != null && "minecraft_free_download".equals(
                    BrowserChunkGenerator.getSiteId(player.getBlockX(), player.getBlockZ()))) {
                event.setNearPlaneDistance(4.0F);
                event.setFarPlaneDistance(36.0F);
                event.setCanceled(true);
            }
        } else if (ModDimensions.isSkyCity(level)) {
            event.setNearPlaneDistance(48.0F);
            event.setFarPlaneDistance(160.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isOldCity(level)) {
            event.setNearPlaneDistance(36.0F);
            event.setFarPlaneDistance(128.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isUnderVoid(level)) {
            event.setNearPlaneDistance(2.0F);
            event.setFarPlaneDistance(32.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isFreedom(level)) {
            event.setNearPlaneDistance(14.0F);
            event.setFarPlaneDistance(92.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isPipesDreams(level)) {
            event.setNearPlaneDistance(28.0F);
            event.setFarPlaneDistance(128.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isHall(level)) {
            event.setNearPlaneDistance(36.0F);
            event.setFarPlaneDistance(136.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isBetaAi(level)) {
            event.setNearPlaneDistance(64.0F);
            event.setFarPlaneDistance(192.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isTheVoid(level)) {
            event.setNearPlaneDistance(48.0F);
            event.setFarPlaneDistance(176.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isOtherBrickWorld(level)) {
            event.setNearPlaneDistance(52.0F);
            event.setFarPlaneDistance(196.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isCoralReef(level)) {
            float night = CoralReefDimensionEffects.getNightFactor(level, (float) event.getPartialTick());
            event.setNearPlaneDistance(Mth.lerp(night, 24.0F, 4.0F));
            event.setFarPlaneDistance(Mth.lerp(night, 120.0F, 42.0F));
            event.setCanceled(true);
        } else if (ModDimensions.isInfiniteCaves(level)) {
            event.setNearPlaneDistance(4.0F);
            event.setFarPlaneDistance(44.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isVoidcraft(level)) {
            event.setNearPlaneDistance(1.2F);
            event.setFarPlaneDistance(16.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isThePlayground(level)) {
            event.setNearPlaneDistance(22.0F);
            event.setFarPlaneDistance(96.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isTheHouse(level)) {
            event.setNearPlaneDistance(1.5F);
            event.setFarPlaneDistance(18.0F);
            event.setCanceled(true);
        } else if (ModDimensions.isTheOffice(level)) {
            event.setNearPlaneDistance(20.0F);
            event.setFarPlaneDistance(88.0F);
            event.setCanceled(true);
        }
    }
}
