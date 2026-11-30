package com.underworld.mod.fluid;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.underworld.mod.UnderWorldMod;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class PlasticBallsFluidType extends FluidType {
    private static final ResourceLocation STILL_TEX = UnderWorldMod.id("block/plastic_balls_still");
    private static final ResourceLocation FLOWING_TEX = UnderWorldMod.id("block/plastic_balls_flow");
    private static final ResourceLocation SCREEN_OVERLAY_TEX = UnderWorldMod.id("textures/misc/plastic_balls_overlay.png");

    public PlasticBallsFluidType(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return STILL_TEX;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return FLOWING_TEX;
            }

            @Override
            public @Nullable ResourceLocation getOverlayTexture() {
                return STILL_TEX;
            }

            @Override
            public @Nullable ResourceLocation getRenderOverlayTexture(Minecraft mc) {
                return SCREEN_OVERLAY_TEX;
            }

            @Override
            public int getTintColor() {
                return 0xFFFFFFFF;
            }

            @Override
            public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                           int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return new Vector3f(0.14F, 0.20F, 0.34F);
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                                        float partialTick, float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(0.15F);
                RenderSystem.setShaderFogEnd(3.5F);
            }
        });
    }
}
