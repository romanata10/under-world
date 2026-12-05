package com.underworld.mod.client.desktop;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.joml.Matrix4f;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/**
 * The guarantee: whatever happens with monitor windows, the effect is drawn on the game screen.
 *
 * <p>The events are meant to leave Minecraft and paint over the whole monitor, and that is still
 * what happens when the machine allows it - a layered JWindow over every screen. But there are
 * machines and sessions where that window never shows up, and until now those got a button that
 * did nothing at all, which is indistinguishable from the whole feature being broken.
 *
 * <p>So this draws the <em>same</em> Java2D painter - same effects, same screenshots, same timing -
 * into a texture every frame and stretches it over the game screen. It runs for every scare, not
 * only the ones without a window: when the monitor window is up it covers the game anyway, so the
 * cost is nil, and when it is not, this is what the player sees.
 */
public final class DesktopGameOverlay {
    /** ~12 fps at 560 px wide: enough for every effect, cheap enough to never stutter. */
    private static final long FRAME_MS = 80L;
    /** The painter resolution: small enough to stay cheap, big enough to read the text. */
    private static final int TARGET_WIDTH = 560;
    private static final ResourceLocation TEXTURE_ID =
            new ResourceLocation("under_world", "scare_live");

    private static DynamicTexture texture;
    private static BufferedImage canvas;
    private static int[] pixels;
    private static int width;
    private static int height;
    private static long lastFrame;
    private static boolean broken;

    private DesktopGameOverlay() {}

    /**
     * Also drawn on top of open screens.
     *
     * <p>The HUD overlay is painted before a screen, so a menu or the wiki would hide the effect.
     * This is the same frame, drawn after the screen, so an effect fired from the wiki is visible
     * whether the wiki stayed open or not.
     */
    public static void onScreenRender(net.minecraftforge.client.event.ScreenEvent.Render.Post event) {
        if (broken) {
            return;
        }
        DesktopOverlayWindow painter = DesktopEventClient.inGamePainter();
        if (painter == null) {
            return;
        }
        int w = event.getScreen().width;
        int h = event.getScreen().height;
        if (w <= 0 || h <= 0) {
            return;
        }
        try {
            // nothing may leak into the screen's own rendering state
            draw(painter, event.getGuiGraphics(), w, h);
        } catch (Throwable t) {
            broken = true;
            dispose();
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] in-game scare overlay disabled: {}", t.toString());
        }
    }

    /** Forge overlay hook, registered above everything else. */
    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        if (broken) {
            return;
        }
        DesktopOverlayWindow painter = DesktopEventClient.inGamePainter();
        if (painter == null || w <= 0 || h <= 0) {
            return;
        }
        try {
            draw(painter, g, w, h);
        } catch (Throwable t) {
            // a broken fallback must never break the game or the HUD: switch it off and say so
            broken = true;
            dispose();
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] in-game scare overlay disabled: {}", t.toString());
        }
    }

    private static void draw(DesktopOverlayWindow painter, GuiGraphics g, int w, int h)
            throws Exception {
        Minecraft mc = Minecraft.getInstance();
        int targetH = Math.max(1, (int) ((float) TARGET_WIDTH * h / (float) w));
        if (canvas == null || width != TARGET_WIDTH || height != targetH) {
            dispose();
            width = TARGET_WIDTH;
            height = targetH;
            canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            pixels = ((DataBufferInt) canvas.getRaster().getDataBuffer()).getData();
            texture = new DynamicTexture(width, height, false);
            TextureManager manager = mc.getTextureManager();
            manager.register(TEXTURE_ID, texture);
        }
        long now = System.currentTimeMillis();
        if (now - lastFrame >= FRAME_MS && canvas != null) {
            lastFrame = now;
            Graphics2D g2 = canvas.createGraphics();
            try {
                painter.paintInto(g2, width, height);
            } finally {
                g2.dispose();
            }
            upload();
        }
        if (texture == null || pixels == null) {
            return;
        }
        g.flush();
        g.pose().pushPose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, TEXTURE_ID);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        Matrix4f matrix = g.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(matrix, 0.0F, h, 0.0F).uv(0.0F, 1.0F).endVertex();
        buffer.vertex(matrix, w, h, 0.0F).uv(1.0F, 1.0F).endVertex();
        buffer.vertex(matrix, w, 0.0F, 0.0F).uv(1.0F, 0.0F).endVertex();
        buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).uv(0.0F, 0.0F).endVertex();
        BufferUploader.drawWithShader(buffer.end());
        g.pose().popPose();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    /** Copies the AWT pixels into the GL texture; NativeImage wants ABGR. */
    private static void upload() {
        if (texture == null || pixels == null) {
            return;
        }
        NativeImage image = texture.getPixels();
        if (image == null) {
            return;
        }
        int texW = image.getWidth();
        int texH = image.getHeight();
        for (int y = 0; y < texH; y++) {
            int row = y * width;
            for (int x = 0; x < texW; x++) {
                int px = pixels[row + x];
                int r = (px >> 16) & 0xFF;
                int gg = (px >> 8) & 0xFF;
                int b = px & 0xFF;
                image.setPixelRGBA(x, y, 0xFF000000 | (b << 16) | (gg << 8) | r);
            }
        }
        texture.upload();
    }

    /** Frees the texture when the event ends. */
    public static void dispose() {
        if (texture != null) {
            try {
                Minecraft.getInstance().getTextureManager().release(TEXTURE_ID);
            } catch (Throwable ignored) {
            }
            texture = null;
        }
        canvas = null;
        pixels = null;
        width = 0;
        height = 0;
        lastFrame = 0L;
    }

    /** Called when the video settings are reloaded: the texture is gone with the old context. */
    public static void reset() {
        broken = false;
        texture = null;
        dispose();
    }
}
