package com.underworld.mod.client.desktop;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;

/**
 * The last resort: the same scare, drawn inside the Minecraft window.
 *
 * <p>The whole point of these events is that they leave the game and cover the monitor, and that is
 * what normally happens - a layered JWindow over every screen. But a window needs a desktop, and a
 * machine that refuses one (a truly headless JVM, a remote session, a locked-down compositor) used
 * to get nothing at all: the button was pressed and the screen did not change, which is
 * indistinguishable from the feature not existing.
 *
 * <p>So when no window can be made, the identical Java2D painter is rendered into a texture and
 * stretched over the game screen. It is the same effect, the same screenshots, the same timing -
 * only the canvas is smaller. The wiki says which one is happening in its status line.
 */
public final class DesktopGameOverlay {
    /** Re-drawn at most this often; the effects are 30 fps on the desktop and 20 in game. */
    private static final long FRAME_MS = 50L;

    private static DynamicTexture texture;
    private static ResourceLocation textureId;
    private static BufferedImage canvas;
    private static int width;
    private static int height;
    private static long lastFrame;

    private DesktopGameOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        DesktopOverlayWindow painter = DesktopEventClient.inGamePainter();
        if (painter == null || w <= 0 || h <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        // the effect is drawn at a fixed, modest resolution and stretched: a full screen Java2D
        // paint every frame would cost more than the effect is worth
        int targetW = Math.min(w, 854);
        int targetH = Math.max(1, (int) ((float) targetW * h / Math.max(1, w)));
        if (texture == null || width != targetW || height != targetH) {
            dispose();
            canvas = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            width = targetW;
            height = targetH;
            textureId = new ResourceLocation("under_world", "scare_live");
            texture = new DynamicTexture(targetW, targetH, false);
            mc.getTextureManager().register(textureId, texture);
        }
        long now = System.currentTimeMillis();
        if (now - lastFrame >= FRAME_MS) {
            lastFrame = now;
            try {
                Graphics2D g2 = canvas.createGraphics();
                try {
                    g2.setColor(java.awt.Color.BLACK);
                    g2.fillRect(0, 0, targetW, targetH);
                    painter.paintInto(g2, targetW, targetH);
                } finally {
                    g2.dispose();
                }
                upload(canvas, texture);
                texture.upload();
            } catch (Throwable ignored) {
                // never let the fallback break the game
            }
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);
        g.blit(textureId, 0, 0, 0, 0, w, h, w, h);
        g.pose().popPose();
    }

    /** Copies the AWT pixels into the GL texture. */
    private static void upload(BufferedImage image, DynamicTexture target) {
        NativeImage pixels = target.getPixels();
        if (pixels == null) {
            return;
        }
        int[] argb = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        int texW = pixels.getWidth();
        int texH = pixels.getHeight();
        for (int y = 0; y < Math.min(texH, image.getHeight()); y++) {
            for (int x = 0; x < Math.min(texW, image.getWidth()); x++) {
                int px = argb[y * image.getWidth() + x];
                int a = (px >>> 24) & 0xFF;
                int r = (px >> 16) & 0xFF;
                int gg = (px >> 8) & 0xFF;
                int b = px & 0xFF;
                // NativeImage wants ABGR in the int, so alpha stays where it is and red/blue swap
                pixels.setPixelRGBA(x, y, (a << 24) | (b << 16) | (gg << 8) | r);
            }
        }
    }

    /** Frees the texture when the event ends. */
    public static void dispose() {
        if (texture != null) {
            try {
                Minecraft.getInstance().getTextureManager().release(textureId);
            } catch (Throwable ignored) {
            }
            texture = null;
            textureId = null;
        }
        canvas = null;
        lastFrame = 0L;
    }
}
