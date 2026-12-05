package com.underworld.mod.client.desktop;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/**
 * The in-game half of every desktop scare.
 *
 * <p>This is the safety net: if the real layered AWT window cannot be created - a headless JVM,
 * a locked-down display, a Linux session without a compositor - the exact same effects are drawn
 * over the Minecraft screen instead. Both paths share the same nine GDI effects, so the event
 * always happens; only the size of the canvas changes.
 */
public final class GdiEffects {
    /** What the overlay is doing right now. */
    public enum Effect {
        NONE, TUNNEL, MELT, INVERT, ICONS, RAINBOW, ROTATE, SHATTER
    }

    private static Effect effect = Effect.NONE;
    private static int total;
    private static int elapsed;
    private static long seed = 1L;

    private GdiEffects() {}

    public static void start(Effect what, int durationTicks, long randomSeed) {
        effect = what;
        total = Math.max(1, durationTicks);
        elapsed = 0;
        seed = randomSeed;
    }

    public static void stop() {
        effect = Effect.NONE;
    }

    public static boolean isActive() {
        return effect != Effect.NONE;
    }

    public static Effect active() {
        return effect;
    }

    public static void tick() {
        if (effect == Effect.NONE) {
            return;
        }
        elapsed++;
        if (elapsed >= total) {
            effect = Effect.NONE;
        }
    }

    /** How far through the effect we are, 0..1. */
    public static float progress() {
        return total <= 0 ? 1.0F : Math.min(1.0F, elapsed / (float) total);
    }

    public static long seed() {
        return seed;
    }

    // ------------------------------------------------------------------ in-game drawing

    /**
     * Draws the active effect over the whole game screen.
     *
     * <p>Deliberately built from {@code GuiGraphics} primitives only: filled rectangles, a rotated
     * pose and textured blits. That means no custom GL, no shaders to reload and nothing to break
     * when the game changes its blit pipeline.
     */
    public static void renderOverlay(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        // the real monitor window is already showing it; drawing twice would double the brightness
        if (effect == Effect.NONE || DesktopEventClient.isWindowUp()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        float t = progress();
        switch (effect) {
            case TUNNEL -> renderTunnel(g, width, height, t);
            case MELT -> renderMelt(g, width, height, t);
            case INVERT -> renderInvert(g, width, height);
            case ICONS -> renderIcons(g, width, height, t);
            case RAINBOW -> renderRainbow(g, width, height, t);
            case ROTATE -> renderRotate(g, width, height, t, partialTick);
            case SHATTER -> renderShatter(g, width, height, t);
            default -> { }
        }
    }

    /** Frames spiralling inward: each rectangle is thinner and darker than the last. */
    private static void renderTunnel(GuiGraphics g, int w, int h, float t) {
        int frames = 14;
        float spin = t * 220.0F;
        for (int i = frames - 1; i >= 0; i--) {
            float k = (i + (t * frames) % 1.0F) / frames;
            int insetX = (int) (w * 0.5F * k);
            int insetY = (int) (h * 0.5F * k);
            int alpha = (int) (26 + 150 * (1.0F - k));
            int grey = 10 + (int) (60 * k);
            int colour = (Math.min(255, alpha) << 24) | (grey << 16) | (grey << 8) | grey;
            g.fill(insetX, insetY, w - insetX, insetY + 3, colour);
            g.fill(insetX, h - insetY - 3, w - insetX, h - insetY, colour);
            g.fill(insetX, insetY, insetX + 3, h - insetY, colour);
            g.fill(w - insetX - 3, insetY, w - insetX, h - insetY, colour);
        }
        // and a slow swirl of dark bands, so it reads as a tunnel rather than nested boxes
        int bands = 9;
        for (int i = 0; i < bands; i++) {
            double angle = t * Math.PI * 2.0D + i * (Math.PI * 2.0D / bands);
            int cx = w / 2 + (int) (Math.cos(angle) * w * 0.42D);
            int cy = h / 2 + (int) (Math.sin(angle) * h * 0.42D);
            int r = (int) (Math.min(w, h) * (0.06D + 0.05D * Math.sin(t * 6.0D + i)));
            g.fill(cx - r, cy - r / 2, cx + r, cy + r / 2, 0x66000000);
        }
    }

    /** The screen dissolves into horizontal strips that slide and stretch. */
    private static void renderMelt(GuiGraphics g, int w, int h, float t) {
        int strips = 36;
        int stripH = Math.max(1, h / strips);
        for (int i = 0; i < strips; i++) {
            int y = i * stripH;
            double phase = Math.sin((i * 0.7D) + t * 9.0D);
            int shift = (int) (phase * w * 0.18D * t);
            int thick = (int) (stripH * (1.0D + 0.9D * Math.abs(phase) * t));
            int alpha = (int) (120 + 130 * Math.abs(phase));
            int band = (i * 37) % 255;
            int colour = (Math.min(255, alpha) << 24) | (band << 16) | ((255 - band) << 8) | 40;
            g.fill(0, y + shift / 3, w, y + Math.max(1, thick), colour);
        }
        g.fill(0, 0, w, h, 0x22000000);
    }

    /** Colour inversion, done as a full-screen negative wash plus the classic magenta/green bands. */
    private static void renderInvert(GuiGraphics g, int w, int h) {
        g.fill(0, 0, w, h, 0xAAFFFFFF);
        for (int i = 0; i < 6; i++) {
            int y = (int) ((System.nanoTime() / 3_000_000L + i * 97) % h);
            g.fill(0, y, w, y + 2, 0x55FF00FF);
            g.fill(0, (y + h / 2) % h, w, ((y + h / 2) % h) + 2, 0x5500FF88);
        }
    }

    /** Minecraft items and blocks raining over everything. */
    private static void renderIcons(GuiGraphics g, int w, int h, float t) {
        ResourceLocation[] icons = DesktopEventClient.iconTextures();
        if (icons.length == 0) {
            return;
        }
        java.util.Random rng = new java.util.Random(seed);
        int count = 46;
        for (int i = 0; i < count; i++) {
            ResourceLocation icon = icons[i % icons.length];
            float speed = 0.6F + rng.nextFloat() * 1.9F;
            float x = rng.nextInt(Math.max(1, w));
            float phase = rng.nextFloat();
            float y = ((phase + t * speed) % 1.25F) * (h + 64) - 32;
            int size = 16 + rng.nextInt(24);
            float spin = (t * 380.0F + rng.nextFloat() * 360.0F);
            com.mojang.blaze3d.vertex.PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0);
            pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(spin));
            pose.scale(size / 16.0F, size / 16.0F, 1.0F);
            g.blit(icon, -8, -8, 0, 0, 16, 16, 16, 16);
            pose.popPose();
        }
        g.fill(0, 0, w, h, 0x33000000);
    }

    /** Full-screen colour wash that cycles through the spectrum. */
    private static void renderRainbow(GuiGraphics g, int w, int h, float t) {
        int bands = 24;
        int bandH = Math.max(1, h / bands);
        for (int i = 0; i < bands; i++) {
            float hue = ((i / (float) bands) + t * 2.0F) % 1.0F;
            int rgb = java.awt.Color.HSBtoRGB(hue, 0.85F, 1.0F);
            int y = i * bandH;
            g.fill(0, y, w, y + bandH + 1, 0xCC000000 | (rgb & 0xFFFFFF));
        }
        // a couple of huge sliding discs, so it is not just stripes
        for (int i = 0; i < 3; i++) {
            int cx = (int) ((0.5D + 0.4D * Math.sin(t * 4.0D + i * 2.1D)) * w);
            int cy = (int) ((0.5D + 0.4D * Math.cos(t * 3.3D + i * 1.7D)) * h);
            int r = (int) (Math.min(w, h) * 0.22D);
            int rgb = java.awt.Color.HSBtoRGB((t * 2.0F + i * 0.33F) % 1.0F, 0.9F, 1.0F);
            for (int ring = 0; ring < 4; ring++) {
                int rr = r - ring * (r / 6);
                g.fill(cx - rr, cy - rr / 3, cx + rr, cy, (0x55 << 24) | (rgb & 0xFFFFFF));
            }
        }
    }

    /** The whole picture spins, and keeps spinning. */
    private static void renderRotate(GuiGraphics g, int w, int h, float t, float partialTick) {
        float angle = t * 720.0F + partialTick * 2.0F;
        int cx = w / 2;
        int cy = h / 2;
        com.mojang.blaze3d.vertex.PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(angle));
        pose.translate(-cx, -cy, 0);
        int alpha = (int) (60 + 90 * Math.abs(Math.sin(t * Math.PI)));
        g.fill(-w, -h, w * 2, h * 2, (Math.min(200, alpha) << 24) | 0x110000);
        // a heavy black vignette that turns with the frame, so the rotation is unmistakable
        for (int i = 0; i < 4; i++) {
            g.fill(-w, -h + i * (h / 3), w * 2, -h + i * (h / 3) + 2, 0x88FF3020);
            g.fill(-w + i * (w / 3), -h, -w + i * (w / 3) + 2, h * 2, 0x88FF3020);
        }
        pose.popPose();
        // and the corners out of the rotated frame are filled, so there is no empty band
        g.fill(0, 0, w, 6, 0xCC000000);
        g.fill(0, h - 6, w, h, 0xCC000000);
        g.fill(0, 0, 6, h, 0xCC000000);
        g.fill(w - 6, 0, w, h, 0xCC000000);
    }

    /** The screen splits into shards that fly outward. */
    private static void renderShatter(GuiGraphics g, int w, int h, float t) {
        java.util.Random rng = new java.util.Random(seed * 31L + 7L);
        int shards = 60;
        for (int i = 0; i < shards; i++) {
            float ox = rng.nextFloat();
            float oy = rng.nextFloat();
            float dirX = (ox - 0.5F) * 2.0F;
            float dirY = (oy - 0.5F) * 2.0F;
            int size = 10 + rng.nextInt(40);
            int x = (int) (ox * w + dirX * t * t * w * 0.55F);
            int y = (int) (oy * h + dirY * t * t * h * 0.55F + t * t * 120.0F);
            int shade = 20 + rng.nextInt(90);
            int colour = (0xE0 << 24) | (shade << 16) | (shade << 8) | (shade + 10);
            int half = size / 2;
            g.fill(x - half, y - half, x + half, y - half + 2, colour);
            g.fill(x + half - 2, y - half, x + half, y + half, colour);
            g.fill(x - half, y + half - 2, x + half, y + half, colour);
            g.fill(x - half, y - half, x - half + 2, y + half, colour);
        }
        g.fill(0, 0, w, h, (int) (200 * t) << 24);
    }
}
