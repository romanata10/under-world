package com.underworld.mod.client.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Matrix3f;

/**
 * The moon with an eye open in it.
 *
 * <p>Drawn after the vanilla sky, in the moon's own position: a pale disc, one enormous black
 * pupil, and a slow scan across the ground as if it were following somebody.
 */
public final class MoonEyeRenderer {
    private static boolean open = false;
    private static int openTicks = 0;

    private MoonEyeRenderer() {}

    public static void setOpen(boolean value) {
        if (value && !open) {
            openTicks = 0;
        }
        open = value;
    }

    public static void render(ClientLevel level, float partialTick, Matrix4f projectionMatrix,
                              com.mojang.blaze3d.vertex.PoseStack poseStack) {
        if (!open) {
            return;
        }
        openTicks++;
        long dayTime = level.getDayTime() % 24000L;
        if (dayTime < 13000L || dayTime > 23000L) {
            return;
        }
        // the moon's angle, roughly where vanilla puts it
        float skyAngle = level.getTimeOfDay(partialTick) * 360.0F;
        float moonAngle = skyAngle + 180.0F;
        if (moonAngle > 360.0F) {
            moonAngle -= 360.0F;
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(moonAngle));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        float distance = 100.0F;
        float size = 24.0F;

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();

        // the moon disc, faint and cold
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        quad(buffer, pose, normal, distance, -size, -size, size, size, 228, 232, 240, 205);
        tesselator.end();

        // the eyelid line and the pupil
        float scan = Mth.sin(openTicks * 0.004F) * size * 0.22F;
        float pupil = size * 0.62F;
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        quad(buffer, pose, normal, distance - 0.5F, -pupil + scan, -pupil * 0.86F,
                pupil + scan, pupil * 0.86F, 12, 10, 14, 255);
        // a highlight so it reads as glass, not as a hole
        quad(buffer, pose, normal, distance - 1.0F, -pupil * 0.30F + scan, -pupil * 0.42F,
                -pupil * 0.05F + scan, -pupil * 0.10F, 248, 250, 255, 255);
        tesselator.end();

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }

    private static void quad(BufferBuilder buffer, Matrix4f pose, Matrix3f normal, float z,
                             float x0, float y0, float x1, float y1,
                             int r, int g, int b, int a) {
        buffer.vertex(pose, x0, y0, -z).color(r, g, b, a)
                .normal(normal, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(pose, x1, y0, -z).color(r, g, b, a)
                .normal(normal, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(pose, x1, y1, -z).color(r, g, b, a)
                .normal(normal, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(pose, x0, y1, -z).color(r, g, b, a)
                .normal(normal, 0.0F, 0.0F, 1.0F).endVertex();
    }

    /** Reset state on dimension change so a stale moon does not follow you around. */
    public static void reset() {
        open = false;
        openTicks = 0;
    }
}
