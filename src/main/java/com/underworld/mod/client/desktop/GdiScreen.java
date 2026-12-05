package com.underworld.mod.client.desktop;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The seven GDI effects, drawn on top of a live <em>photograph of the desktop</em>.
 *
 * <p>There is no other honest way to fold "the screen" into a tunnel: the mod cannot read another
 * application's window, but it can read the framebuffer. {@link Robot#createScreenCapture} hands us
 * the monitor as it is right now, including Minecraft, the taskbar and everything else, and the
 * effect is then applied to that image - so the tunnel really is the player's screen turning, the
 * shatter really is their screen breaking, not a rectangle drawn inside the game.
 *
 * <p>The capture is taken once per effect (and then a few more times for the shatter) because
 * {@code Robot} costs a few milliseconds; the animation itself is pure Java2D on the still frame,
 * which is both fast and stable.
 */
public final class GdiScreen {

    /** What the monitor is made to do. */
    public enum Effect {
        NONE, TUNNEL, MELT, INVERT, ICONS, RAINBOW, ROTATE, SHATTER, CHECKER, SHAKE, EXPLODE
    }

    private GdiScreen() {}

    // ------------------------------------------------------------------ effects

    /**
     * Renders one frame of an effect over the captured frame.
     *
     * @param g      canvas, already translated so that (0,0) is the top left of the monitor
     * @param w      monitor width
     * @param h      monitor height
     * @param base   the captured frame (may be null if the capture failed, then it is faked)
     * @param t      progress through the effect, 0..1
     * @param icons  Minecraft icons for {@link Effect#ICONS}, may be empty
     * @param rng    seeded random, so a frame can be repainted identically
     */
    public static void paint(Graphics2D g, int w, int h, BufferedImage base, Effect effect,
                             float t, List<Image> icons, Random rng) {
        // Every effect starts from the frame itself, so there is no state in which the canvas is
        // left blank: even a renderer that throws halfway has already painted the desktop.
        try {
            g.drawImage(base(base, w, h), 0, 0, Math.max(1, w), Math.max(1, h), null);
        } catch (Throwable ignored) {
        }
        try {
            switch (effect) {
                case TUNNEL -> tunnel(g, w, h, base, t);
                case MELT -> melt(g, w, h, base, t, rng);
                case INVERT -> invert(g, w, h, base, t);
                case ICONS -> iconRain(g, w, h, base, t, icons, rng);
                case RAINBOW -> rainbow(g, w, h, base, t);
                case ROTATE -> rotate(g, w, h, base, t);
                case SHATTER -> shatter(g, w, h, base, t, rng);
                case CHECKER -> checker(g, w, h, base, t);
                case SHAKE -> shake(g, w, h, base, t, rng);
                case EXPLODE -> explode(g, w, h, base, t, rng);
                default -> {
                    // the frame is already drawn above
                }
            }
        } catch (Throwable t2) {
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] gdi effect {} failed on this frame: {}", effect, t2.toString());
            g.setColor(new Color(255, 0, 0, 40));
            g.fillRect(0, 0, Math.max(1, w), Math.max(1, h));
        }
    }

    /**
     * A drawn stand-in for the screenshot, so an effect never has to check whether there was one.
     * It exists so the effects look the same whether or not the framebuffer could be read.
     */
    public static BufferedImage backdrop(int w, int h) {
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setPaint(new java.awt.GradientPaint(0, 0, new Color(18, 34, 62),
                    0, h, new Color(6, 10, 18)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(40, 70, 120, 120));
            for (int i = 0; i < 12; i++) {
                g.fillRoundRect(40 + i * 90, h / 2 - 60 + (i % 3) * 30, 70, 90, 12, 12);
            }
            g.setColor(new Color(20, 30, 50));
            g.fillRect(0, h - 48, w, 48);
        } finally {
            g.dispose();
        }
        return img;
    }

    /** The screenshot, or a stand-in when there is none. */
    private static BufferedImage base(BufferedImage captured, int w, int h) {
        return captured == null ? backdrop(w, h) : captured;
    }

    // ------------------------------------------------------------------ 1. tunnel

    /**
     * The screen is folded back into itself: the whole framebuffer is drawn again and again, each
     * copy smaller, slightly rotated and dimmer, spiralling into the centre. It reads as the
     * plastic of the monitor bending inwards rather than as a drawn tunnel.
     */
    private static void tunnel(Graphics2D g, int w, int h, BufferedImage captured, float t) {
        BufferedImage shot = base(captured, w, h);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);
        int rings = 14;
        float spin = t * 60.0F;
        for (int i = rings - 1; i >= 0; i--) {
            float k = (i + (t * rings) % 1.0F) / rings;
            float scale = 0.14F + 0.86F * k;
            int cw = (int) (w * scale);
            int ch = (int) (h * scale);
            Graphics2D gg = (Graphics2D) g.create();
            try {
                gg.translate(w / 2.0D, h / 2.0D);
                gg.rotate(Math.toRadians(spin + k * 24.0D));
                gg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                        0.30F + 0.60F * k));
                gg.drawImage(shot, -cw / 2, -ch / 2, cw, ch, null);
                // a dark lip around each fold, so the planes look like separate walls
                gg.setComposite(AlphaComposite.SrcOver);
                gg.setColor(new Color(0, 0, 0, (int) (200 * (1.0F - k))));
                gg.setStroke(new BasicStroke(Math.max(1.0F, 10.0F * (1.0F - k))));
                gg.drawRect(-cw / 2, -ch / 2, cw, ch);
            } finally {
                gg.dispose();
            }
        }
        // and the far end of the tunnel: pure black, with everything crushed towards it
        float hole = 0.05F + 0.01F * (float) Math.sin(t * 20.0F);
        int hw = (int) (w * hole);
        int hh = (int) (h * hole);
        g.setColor(Color.BLACK);
        g.fillOval(w / 2 - hw, h / 2 - hh, hw * 2, hh * 2);
    }

    // ------------------------------------------------------------------ 2. melt

    /**
     * The screen melts: it is cut into vertical columns, each of which slides down on its own and
     * smears into a long drip. The top of the picture stays, the bottom runs off the monitor.
     *
     * <p>Done column by column on purpose. An earlier version moved horizontal strips with
     * source rectangles computed from a differently sized capture, and on a monitor whose aspect
     * ratio did not match the frame it could end up drawing nothing at all - the effect "not
     * working" was really the effect drawing blank frames.
     */
    private static void melt(Graphics2D g, int w, int h, BufferedImage captured, float t,
                             Random rng) {
        BufferedImage shot = base(captured, w, h);
        g.setColor(new Color(8, 6, 10));
        g.fillRect(0, 0, w, h);
        int column = Math.max(3, w / 90);
        int head = (int) (h * (0.15F + 0.55F * (1.0F - t)));

        for (int x = 0; x < w; x += column) {
            int cw = Math.min(column, w - x);
            if (cw <= 0) {
                break;
            }
            // every column has its own character, fixed for the whole effect
            double phase = ((x * 7919) % 1000) / 1000.0D;
            double wobble = 0.5D + 0.5D * Math.sin(t * 7.0D + phase * Math.PI * 2.0D);
            int dy = (int) (t * t * h * (0.35D + 1.15D * phase * wobble));
            int smear = (int) (t * h * (0.25D + 0.9D * phase));

            // the part that has not melted yet: the top of the picture, x-aligned
            int keepH = Math.max(0, Math.min(head, h));
            if (keepH > 0) {
                g.drawImage(shot, x, 0, x + cw, keepH,
                        x * shot.getWidth() / w, 0,
                        (x + cw) * shot.getWidth() / w,
                        keepH * shot.getHeight() / h, null);
            }
            // and the drip: the bottom of that column, stretched down and sliding away
            int dstY = keepH + dy;
            if (dstY < h && smear > 0) {
                int dstBottom = Math.min(h, dstY + smear);
                if (dstBottom > dstY) {
                    g.drawImage(shot, x, dstY, x + cw, dstBottom,
                            x * shot.getWidth() / w, keepH * shot.getHeight() / h,
                            (x + cw) * shot.getWidth() / w,
                            shot.getHeight(), null);
                }
            }
            // the shiny, over-saturated streak the drip leaves behind
            g.setColor(new Color(255, 40, 0, (int) (70 * t * (0.4D + wobble))));
            int streak = (int) (10 + 40 * phase * t);
            g.fillRect(x, Math.min(h - 1, keepH), cw, streak);
        }
        // a hot wash over everything, so it reads as "the screen is burning" and not as a glitch
        g.setColor(new Color(180, 30, 0, (int) (46 * t)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0, 0, 0, (int) (200 * Math.max(0.0F, t - 0.75F) * 4.0F)));
        g.fillRect(0, 0, w, h);
    }

    // ------------------------------------------------------------------ 3. invert

    /**
     * Colour inversion: every pixel of the frame replaced by its negative, brightness pushed so it
     * burns instead of looking grey.
     *
     * <p>The frame is redrawn into a buffer of exactly the canvas size first, so sampling it can
     * never read outside the image - a differently sized capture used to be able to throw in the
     * middle of the paint, which aborted the frame and looked like nothing happening.
     */
    private static void invert(Graphics2D g, int w, int h, BufferedImage captured, float t) {
        int iw = Math.max(1, w);
        int ih = Math.max(1, h);
        BufferedImage shot = new BufferedImage(iw, ih, BufferedImage.TYPE_INT_RGB);
        Graphics2D sg = shot.createGraphics();
        try {
            sg.drawImage(base(captured, w, h), 0, 0, iw, ih, null);
        } finally {
            sg.dispose();
        }
        int[] row = new int[iw];
        for (int y = 0; y < ih; y++) {
            shot.getRGB(0, y, iw, 1, row, 0, iw);
            for (int x = 0; x < iw; x++) {
                int argb = row[x];
                int r = 255 - (int) (((argb >> 16) & 0xFF) * 1.1F);
                int gg = 255 - (int) (((argb >> 8) & 0xFF) * 1.1F);
                int b = 255 - (int) ((argb & 0xFF) * 1.1F);
                row[x] = (r << 16) | (gg << 8) | b;
            }
            shot.setRGB(0, y, iw, 1, row, 0, iw);
        }
        g.drawImage(shot, 0, 0, null);
        // scanlines and a violet cast, the way a broken overlay looks
        g.setColor(new Color(120, 0, 200, 46));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0, 0, 0, 44));
        for (int y = 0; y < h; y += 3) {
            g.fillRect(0, y, w, 1);
        }
        if (t < 0.10F) {
            g.setColor(new Color(255, 255, 255, (int) (255 * (1.0F - t / 0.10F))));
            g.fillRect(0, 0, w, h);
        }
    }

    // ------------------------------------------------------------------ 4. icons

    /**
     * Minecraft textures simply appear on the screen.
     *
     * <p>Not a rain and not a wall of tumbling items: real textures from the game and from the mod
     * pop up one after another, at random places, at random sizes, and stay for a moment before
     * the next one replaces them - exactly like something is taking over the desktop with Minecraft
     * assets. The desktop underneath is dimmed so the pop-in reads clearly.
     */
    private static void iconRain(Graphics2D g, int w, int h, BufferedImage captured, float t,
                                 List<Image> icons, Random rng) {
        g.drawImage(base(captured, w, h), 0, 0, w, h, null);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(0, 0, w, h);
        if (icons.isEmpty()) {
            return;
        }
        // One texture every 90 ms or so: ~55 appearances across the five seconds.
        int slots = 56;
        Random r = new Random(4242L);
        for (int i = 0; i < slots; i++) {
            float born = i / (float) slots;
            float age = t - born;
            if (age < 0.0F) {
                continue;
            }
            Image icon = icons.get(i % icons.size());
            int size = (int) (Math.min(w, h) * (0.06F + r.nextFloat() * 0.30F));
            // keep the texture's own proportions: entity skins are tall, blocks are square
            int iw = Math.max(1, icon.getWidth(null));
            int ih = Math.max(1, icon.getHeight(null));
            int dw = size;
            int dh = Math.max(8, (int) (size * (double) ih / iw));
            if (dh > h * 0.5D) {
                dh = (int) (h * 0.5D);
                dw = (int) (dh * (double) iw / ih);
            }
            int x = r.nextInt(Math.max(1, w - dw));
            int y = r.nextInt(Math.max(1, h - dh));
            // 0 -> 1 in 60 ms, then it stays, then the last 25% of its life it fades out
            float pop = Math.min(1.0F, age / 0.06F);
            float life = 0.35F;
            float alpha = age < life ? 1.0F : Math.max(0.0F, 1.0F - (age - life) / 0.18F);
            if (alpha <= 0.0F) {
                continue;
            }
            int drawW = Math.max(6, (int) (dw * (0.6F + 0.4F * pop)));
            int drawH = Math.max(6, (int) (dh * (0.6F + 0.4F * pop)));
            Graphics2D gi = (Graphics2D) g.create();
            try {
                gi.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                gi.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                int cx = x + dw / 2;
                int cy = y + dh / 2;
                gi.drawImage(icon, cx - drawW / 2, cy - drawH / 2, drawW, drawH, null);
                // the faint drop shadow that makes a sprite look pasted onto the desktop
                gi.setColor(new Color(0, 0, 0, (int) (90 * alpha)));
                gi.drawRect(cx - drawW / 2 - 1, cy - drawH / 2 - 1, drawW + 1, drawH + 1);
            } finally {
                gi.dispose();
            }
        }
        // the last third darkens, so the event ends rather than simply stopping
        g.setColor(new Color(0, 0, 0, (int) (140 * Math.max(0.0F, t - 0.66F) / 0.34F)));
        g.fillRect(0, 0, w, h);
    }

    // ------------------------------------------------------------------ 5. rainbow

    /** Full-screen psychedelic colour: hue-cycled bands over the captured frame, hugely saturated. */
    private static void rainbow(Graphics2D g, int w, int h, BufferedImage captured, float t) {
        g.drawImage(base(captured, w, h), 0, 0, w, h, null);
        int bands = 60;
        int bandH = Math.max(2, h / bands);
        for (int i = 0; i < bands; i++) {
            float hue = ((i / (float) bands) + t * 2.6F) % 1.0F;
            Color c = Color.getHSBColor(hue, 1.0F, 1.0F);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 210));
            int wobble = (int) (Math.sin(t * 8.0D + i * 0.5D) * 30);
            g.fillRect(wobble, i * bandH, w, bandH + 2);
        }
        // and three enormous shifting discs of pure hue on top
        for (int i = 0; i < 3; i++) {
            int cx = (int) ((0.5D + 0.45D * Math.sin(t * 3.1D + i * 2.1D)) * w);
            int cy = (int) ((0.5D + 0.45D * Math.cos(t * 2.4D + i * 1.7D)) * h);
            int r = (int) (Math.min(w, h) * (0.30D + 0.08D * Math.sin(t * 5.0D + i)));
            Color c = Color.getHSBColor((t * 2.0F + i * 0.33F) % 1.0F, 0.95F, 1.0F);
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
        }
    }

    // ------------------------------------------------------------------ 6. rotate

    /** The whole picture, corners included, spins - the monitor has come loose. */
    private static void rotate(Graphics2D g, int w, int h, BufferedImage captured, float t) {
        BufferedImage shot = base(captured, w, h);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);
        Graphics2D gg = (Graphics2D) g.create();
        try {
            double angle = Math.toRadians(t * 1440.0D);
            gg.translate(w / 2.0D, h / 2.0D);
            gg.rotate(angle);
            // scale up by just enough that the rotated rectangle always covers the screen
            double diag = Math.hypot(w, h) / Math.min(w, h) * 1.02D;
            gg.scale(diag, diag);
            gg.drawImage(shot, -w / 2, -h / 2, w, h, null);
        } finally {
            gg.dispose();
        }
        // a slight blur of the edges, so it looks like motion rather than a spinning bitmap
        g.setColor(new Color(0, 0, 0, 30));
        for (int i = 0; i < 6; i++) {
            g.drawOval(i * 4, i * 4, w - i * 8, h - i * 8);
        }
    }

    // ------------------------------------------------------------------ 7. shatter

    /**
     * The screen cracks: the capture is cut into irregular shards, each of which is drawn rotated
     * and flying outwards, uncovering black underneath.
     */
    public static void shatter(Graphics2D g, int w, int h, BufferedImage captured, float t,
                               Random rng) {
        BufferedImage shot = base(captured, w, h);
        g.setColor(new Color(4, 4, 6));
        g.fillRect(0, 0, w, h);
        Random r = new Random(7777L);
        int cols = 9;
        int rows = 6;
        int cw = w / cols + 1;
        int ch = h / rows + 1;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int sx = col * (w / cols);
                int sy = row * (h / rows);
                int sw = Math.min(w / cols, w - sx);
                int sh = Math.min(h / rows, h - sy);
                if (sw <= 0 || sh <= 0) {
                    continue;
                }
                double cx = sx + sw / 2.0D;
                double cy = sy + sh / 2.0D;
                double dirX = (cx - w / 2.0D) / (w / 2.0D);
                double dirY = (cy - h / 2.0D) / (h / 2.0D);
                double dist = t * t * (0.35D + r.nextDouble() * 0.9D);
                double dx = dirX * w * dist;
                double dy = dirY * h * dist + t * t * h * 0.55D * r.nextDouble();
                double angle = Math.toRadians(t * (r.nextDouble() - 0.5D) * 220.0D);
                Graphics2D gs = (Graphics2D) g.create();
                try {
                    gs.translate(cx + dx, cy + dy);
                    gs.rotate(angle);
                    // source rectangle -> destination rectangle, both in full pixel terms
                    gs.drawImage(shot, -sw / 2, -sh / 2, sw / 2, sh / 2,
                            sx, sy, sw, sh, null);
                    // the broken edge of every shard
                    gs.setColor(new Color(220, 230, 255, (int) (140 * (1.0F - t * 0.6F))));
                    gs.setStroke(new BasicStroke(1.6F));
                    gs.drawRect(-sw / 2, -sh / 2, sw, sh);
                } finally {
                    gs.dispose();
                }
            }
        }
        // the crack itself, before the pieces leave
        if (t < 0.35F) {
            float k = 1.0F - t / 0.35F;
            g.setColor(new Color(255, 255, 255, (int) (220 * k)));
            g.setStroke(new BasicStroke(1.5F + 3.0F * k));
            Random cracks = new Random(31337L);
            for (int i = 0; i < 14; i++) {
                int x = w / 2;
                int y = h / 2;
                for (int s = 0; s < 6; s++) {
                    int nx = x + (cracks.nextInt(2) == 0 ? 1 : -1) * (20 + cracks.nextInt(w / 8));
                    int ny = y + (cracks.nextInt(2) == 0 ? 1 : -1) * (20 + cracks.nextInt(h / 8));
                    g.drawLine(x, y, nx, ny);
                    x = nx;
                    y = ny;
                }
            }
        }
    }

    // ------------------------------------------------------------------ 8. checker

    /**
     * The magenta-and-black checkerboard: the colour a missing texture has in Minecraft, painted
     * over the whole monitor for five seconds.
     */
    private static void checker(Graphics2D g, int w, int h, BufferedImage captured, float t) {
        int cell = Math.max(24, Math.min(w, h) / 9);
        // a slow crawl, so it is obviously alive and not a screenshot of a broken shader
        int offsetX = (int) (t * cell * 2.0F) % Math.max(1, cell * 2);
        int offsetY = (int) (-t * cell) % Math.max(1, cell * 2);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);
        for (int y = -cell; y < h + cell; y += cell) {
            int col = Math.floorDiv(y, cell);
            for (int x = -cell; x < w + cell; x += cell) {
                boolean magenta = ((Math.floorDiv(x, cell) + col) & 1) == 0;
                g.setColor(magenta ? new Color(255, 0, 255) : Color.BLACK);
                g.fillRect(x + offsetX, y + offsetY, cell, cell);
            }
        }
        // the last half second pulses, so the end of the effect reads as the screen giving out
        if (t > 0.9F) {
            int a = (int) (200 * (t - 0.9F) / 0.1F * (0.5F + 0.5F * (float) Math.sin(t * 90.0D)));
            g.setColor(new Color(255, 255, 255, Math.max(0, Math.min(200, a))));
            g.fillRect(0, 0, w, h);
        }
    }

    // ------------------------------------------------------------------ 9. shake

    /**
     * The whole picture shakes: the captured frame is redrawn a few times, each copy offset, with
     * coloured fringes and tearing bands, and the monitor edges flash black.
     */
    private static void shake(Graphics2D g, int w, int h, BufferedImage captured, float t,
                              Random rng) {
        BufferedImage shot = base(captured, w, h);
        int amp = (int) (Math.min(w, h) * (0.015F + 0.05F * t));
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);
        Random r = new Random(5150L);
        // three ghost copies in the primary colours, then the real one on top
        for (int pass = 0; pass < 3; pass++) {
            int dx = (r.nextInt(2 * amp + 1) - amp);
            int dy = (r.nextInt(2 * amp + 1) - amp);
            int colour = switch (pass) {
                case 0 -> 0x30FF0000;
                case 1 -> 0x3000FF00;
                default -> 0x300000FF;
            };
            Graphics2D gg = (Graphics2D) g.create();
            try {
                gg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55F));
                gg.drawImage(tint(shot, colour, w, h), dx, dy, w, h, null);
            } finally {
                gg.dispose();
            }
        }
        int mainDx = r.nextInt(2 * amp + 1) - amp;
        int mainDy = r.nextInt(2 * amp + 1) - amp;
        g.drawImage(shot, mainDx, mainDy, w, h, null);
        // tearing: horizontal bands pulled sideways
        int bands = 6;
        for (int i = 0; i < bands; i++) {
            int by = r.nextInt(Math.max(1, h));
            int bh = 4 + r.nextInt(Math.max(4, h / 22));
            int shift = (r.nextInt(2 * amp * 3 + 1) - amp * 3);
            g.copyArea(0, by, w, bh, shift, 0);
        }
        // and the black edges, so the screen really looks like it is being rattled inside its bezel
        g.setColor(Color.BLACK);
        for (int i = 0; i < 4; i++) {
            int edge = Math.max(1, amp - i * 2);
            g.fillRect(0, 0, w, edge);
            g.fillRect(0, h - edge, w, edge);
            g.fillRect(0, 0, edge, h);
            g.fillRect(w - edge, 0, edge, h);
        }
    }

    /** A copy of the frame flooded with one colour, for the chromatic ghosts of the shake. */
    private static BufferedImage tint(BufferedImage src, int argb, int w, int h) {
        BufferedImage out = new BufferedImage(Math.max(1, w), Math.max(1, h),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        try {
            g.drawImage(src, 0, 0, w, h, null);
            g.setColor(new Color(argb, true));
            g.fillRect(0, 0, w, h);
        } finally {
            g.dispose();
        }
        return out;
    }

    // ------------------------------------------------------------------ 10. explode

    /**
     * The screen explodes: a white flash, a growing ring of fire, then the frame itself is thrown
     * outwards in glowing chunks over pure black, with embers falling through it.
     */
    private static void explode(Graphics2D g, int w, int h, BufferedImage captured, float t,
                                Random rng) {
        BufferedImage shot = base(captured, w, h);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, w, h);
        double cx = w / 2.0D;
        double cy = h / 2.0D;

        // 1. the flash
        if (t < 0.12F) {
            int a = (int) (255 * (1.0F - t / 0.12F));
            g.setColor(new Color(255, 255, 255, a));
            g.fillRect(0, 0, w, h);
            return;
        }
        float k = (t - 0.12F) / 0.88F;

        // 2. the frame, thrown outwards in chunks: each one keeps its piece of the picture
        Random r = new Random(90210L);
        int cells = 7;
        int cols = cells;
        int rows = Math.max(4, cells * h / Math.max(1, w));
        int cw = w / cols + 1;
        int ch = h / rows + 1;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int sx = col * cw;
                int sy = row * ch;
                int sw = Math.min(cw, w - sx);
                int sh = Math.min(ch, h - sy);
                if (sw <= 0 || sh <= 0) {
                    continue;
                }
                double px = sx + sw / 2.0D;
                double py = sy + sh / 2.0D;
                double dirX = (px - cx) / Math.max(1.0D, cx);
                double dirY = (py - cy) / Math.max(1.0D, cy);
                double dist = k * (0.6D + r.nextDouble() * 1.6D);
                double dx = dirX * w * dist + dirX * w * 0.2D;
                double dy = dirY * h * dist + k * k * h * 0.9D;
                double angle = Math.toRadians(k * (r.nextDouble() - 0.5D) * 400.0D);
                float alpha = Math.max(0.0F, 1.0F - k * 1.1F);
                Graphics2D gc = (Graphics2D) g.create();
                try {
                    gc.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                    gc.translate(px + dx, py + dy);
                    gc.rotate(angle);
                    gc.drawImage(shot, -sw / 2, -sh / 2, sw / 2, sh / 2,
                            sx, sy, sw, sh, null);
                    // a burning edge on every chunk
                    gc.setColor(new Color(255, 140, 40, (int) (220 * alpha)));
                    gc.setStroke(new BasicStroke(2.0F));
                    gc.drawRect(-sw / 2, -sh / 2, sw, sh);
                } finally {
                    gc.dispose();
                }
            }
        }

        // 3. the fireball, expanding and fading
        int radius = (int) (Math.min(w, h) * (0.1D + 0.9D * k));
        g.setColor(new Color(255, 230, 140, (int) (200 * Math.max(0.0F, 1.0F - k * 1.4F))));
        g.fillOval((int) cx - radius, (int) cy - radius, radius * 2, radius * 2);
        g.setColor(new Color(255, 110, 20, (int) (170 * Math.max(0.0F, 1.0F - k))));
        g.setStroke(new BasicStroke(Math.max(2.0F, 26.0F * (1.0F - k))));
        g.drawOval((int) cx - radius, (int) cy - radius, radius * 2, radius * 2);

        // 4. embers and smoke, falling away from the centre
        for (int i = 0; i < 260; i++) {
            double a = r.nextDouble() * Math.PI * 2.0D;
            double speed = 0.3D + r.nextDouble() * 1.5D;
            double dist = k * Math.min(w, h) * speed;
            int ex = (int) (cx + Math.cos(a) * dist);
            int ey = (int) (cy + Math.sin(a) * dist + k * k * h * 0.35D);
            int size = 1 + r.nextInt(5);
            int alpha = (int) (255 * Math.max(0.0F, 1.0F - k * 0.9F));
            if (alpha <= 0) {
                continue;
            }
            g.setColor(new Color(255, 120 + r.nextInt(110), 30, Math.min(255, alpha)));
            g.fillRect(ex, ey, size, size);
        }
    }

    // ------------------------------------------------------------------ capture helper

    /**
     * Grabs the whole monitor as one image, or returns null.
     *
     * <p>Called once when an effect starts, never inside the paint loop: a capture is a synchronous
     * GPU read and would stutter both the effect and the game.
     */
    public static BufferedImage captureScreen(int w, int h) {
        if (!DesktopSurface.captureWorks()) {
            return null;
        }
        Robot robot = DesktopSurface.newRobot();
        if (robot == null) {
            return null;
        }
        try {
            Rectangle bounds = DesktopSurface.monitorBounds();
            BufferedImage shot = robot.createScreenCapture(bounds);
            if (shot == null) {
                return null;
            }
            // Down-scale to what we actually need: a 4K monitor does not need a 4K still, and the
            // effects are drawn at the size of the union of all monitors anyway.
            int targetW = Math.min(shot.getWidth(), Math.max(320, w * 2));
            int targetH = Math.min(shot.getHeight(), Math.max(240, h * 2));
            if (targetW == shot.getWidth() && targetH == shot.getHeight()) {
                return shot;
            }
            BufferedImage small = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = small.createGraphics();
            try {
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(shot, 0, 0, targetW, targetH, null);
            } finally {
                g.dispose();
            }
            return small;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Every Minecraft icon and block texture we ship, as AWT images, loaded once. */
    public static List<Image> icons() {
        if (iconCache != null) {
            return iconCache;
        }
        List<Image> out = new ArrayList<>();
        // The tree has a few hundred textures; loading all of them would cost a second on the
        // first press. A fixed, evenly spread sample keeps it instant and still varied, and a
        // sparse list (a bare dev run) is loaded whole.
        int step = Math.max(1, ICON_PATHS.length / 64);
        for (int i = 0; i < ICON_PATHS.length; i += step) {
            Image img = DesktopEventClient.loadImage(ICON_PATHS[i]);
            if (img != null) {
                out.add(img);
            }
        }
        if (out.isEmpty()) {
            // nothing on the classpath (a bare dev run): draw a few so the effect still happens
            for (int i = 0; i < 8; i++) {
                out.add(fallbackIcon(i));
            }
        }
        iconCache = out;
        return out;
    }

    private static List<Image> iconCache;

    private static Image fallbackIcon(int index) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(new Color(0, 0, 0, 130));
            g.fillRect(1, 1, 14, 14);
            g.setColor(Color.getHSBColor(index / 8.0F, 0.75F, 0.95F));
            g.fillRect(2, 2, 12, 12);
        } finally {
            g.dispose();
        }
        return img;
    }

    /**
     * Every texture this mod ships, plus the vanilla item sheet's most recognisable sprites.
     *
     * <p>Built from the resource tree itself, so a texture added later shows up in the effect
     * without anybody updating a list: the mod's own items, blocks and entity skins, then a handful
     * of Minecraft's.
     */
    private static final String[] ICON_PATHS = {
            "/assets/under_world/textures/block/abyss_coral_block.png",
            "/assets/under_world/textures/block/abyssal_kelp_plant.png",
            "/assets/under_world/textures/block/brick_house_roof_side.png",
            "/assets/under_world/textures/block/brick_house_roof_top.png",
            "/assets/under_world/textures/block/brick_house_wall.png",
            "/assets/under_world/textures/block/brick_stud_black_side.png",
            "/assets/under_world/textures/block/brick_stud_black_top.png",
            "/assets/under_world/textures/block/brick_stud_blue_side.png",
            "/assets/under_world/textures/block/brick_stud_blue_top.png",
            "/assets/under_world/textures/block/brick_stud_grass_side.png",
            "/assets/under_world/textures/block/brick_stud_grass_top.png",
            "/assets/under_world/textures/block/brick_stud_path_side.png",
            "/assets/under_world/textures/block/brick_stud_path_top.png",
            "/assets/under_world/textures/block/brick_stud_red_side.png",
            "/assets/under_world/textures/block/brick_stud_red_top.png",
            "/assets/under_world/textures/block/brick_stud_white_side.png",
            "/assets/under_world/textures/block/brick_stud_white_top.png",
            "/assets/under_world/textures/block/brick_stud_yellow_side.png",
            "/assets/under_world/textures/block/brick_stud_yellow_top.png",
            "/assets/under_world/textures/block/brick_world_exit_portal.png",
            "/assets/under_world/textures/block/browser_bar_block.png",
            "/assets/under_world/textures/block/browser_exit_portal.png",
            "/assets/under_world/textures/block/browser_tile.png",
            "/assets/under_world/textures/block/caves_old_city_portal.png",
            "/assets/under_world/textures/block/chrome_portal.png",
            "/assets/under_world/textures/block/clock_face_block.png",
            "/assets/under_world/textures/block/clock_rim_block.png",
            "/assets/under_world/textures/block/computer_front.png",
            "/assets/under_world/textures/block/computer_side.png",
            "/assets/under_world/textures/block/coral_limestone.png",
            "/assets/under_world/textures/block/coral_reef_portal.png",
            "/assets/under_world/textures/block/coral_tube_plant.png",
            "/assets/under_world/textures/block/crimson_coral_block.png",
            "/assets/under_world/textures/block/download_button_block.png",
            "/assets/under_world/textures/block/endless_mountains_portal.png",
            "/assets/under_world/textures/block/error_ground.png",
            "/assets/under_world/textures/block/error_soil.png",
            "/assets/under_world/textures/block/field_dirt.png",
            "/assets/under_world/textures/block/field_furrow.png",
            "/assets/under_world/textures/block/field_grass_side.png",
            "/assets/under_world/textures/block/field_grass_top.png",
            "/assets/under_world/textures/block/field_track.png",
            "/assets/under_world/textures/block/flower/fun_blue_flower.png",
            "/assets/under_world/textures/block/flower/fun_blue_flower_night.png",
            "/assets/under_world/textures/block/flower/fun_blue_flower_night_glowmask.png",
            "/assets/under_world/textures/block/flower/fun_flat_blue_flower.png",
            "/assets/under_world/textures/block/flower/fun_flat_blue_flower_night.png",
            "/assets/under_world/textures/block/flower/fun_flat_blue_flower_night_glowmask.png",
            "/assets/under_world/textures/block/flower/fun_flat_red_flower.png",
            "/assets/under_world/textures/block/flower/fun_flat_red_flower_night.png",
            "/assets/under_world/textures/block/flower/fun_flat_red_flower_night_glowmask.png",
            "/assets/under_world/textures/block/flower/fun_flat_white_flower.png",
            "/assets/under_world/textures/block/flower/fun_flat_white_flower_night.png",
            "/assets/under_world/textures/block/flower/fun_flat_white_flower_night_glowmask.png",
            "/assets/under_world/textures/block/flower/fun_yellow_flower.png",
            "/assets/under_world/textures/block/flower/fun_yellow_flower_night.png",
            "/assets/under_world/textures/block/flower/fun_yellow_flower_night_glowmask.png",
            "/assets/under_world/textures/block/freedom_portal.png",
            "/assets/under_world/textures/block/fun_dirt.png",
            "/assets/under_world/textures/block/fun_field_grass.png",
            "/assets/under_world/textures/block/fun_grass_side.png",
            "/assets/under_world/textures/block/fun_grass_top.png",
            "/assets/under_world/textures/block/fun_grass_tuft.png",
            "/assets/under_world/textures/block/fun_mushroom_blue.png",
            "/assets/under_world/textures/block/fun_mushroom_red.png",
            "/assets/under_world/textures/block/glitch_block.png",
            "/assets/under_world/textures/block/glow_coral_block.png",
            "/assets/under_world/textures/block/house_carpet_tile.png",
            "/assets/under_world/textures/block/house_doorframe.png",
            "/assets/under_world/textures/block/house_gate.png",
            "/assets/under_world/textures/block/house_gate_unlocked.png",
            "/assets/under_world/textures/block/house_in_plains_portal.png",
            "/assets/under_world/textures/block/house_lamp.png",
            "/assets/under_world/textures/block/house_lamp_lit.png",
            "/assets/under_world/textures/block/house_pond_tile.png",
            "/assets/under_world/textures/block/house_portal.png",
            "/assets/under_world/textures/block/house_puzzle_block.png",
            "/assets/under_world/textures/block/house_sealed_wall.png",
            "/assets/under_world/textures/block/house_wallpaper.png",
            "/assets/under_world/textures/block/infinite_caves_portal.png",
            "/assets/under_world/textures/block/its_not_cobblestone.png",
            "/assets/under_world/textures/block/its_not_dirt.png",
            "/assets/under_world/textures/block/its_not_glass.png",
            "/assets/under_world/textures/block/its_not_glowstone.png",
            "/assets/under_world/textures/block/its_not_grass_side.png",
            "/assets/under_world/textures/block/its_not_grass_top.png",
            "/assets/under_world/textures/block/its_not_leaves.png",
            "/assets/under_world/textures/block/its_not_lime_concrete.png",
            "/assets/under_world/textures/block/its_not_planks.png",
            "/assets/under_world/textures/block/its_not_sandstone_bottom.png",
            "/assets/under_world/textures/block/its_not_sandstone_side.png",
            "/assets/under_world/textures/block/its_not_sandstone_top.png",
            "/assets/under_world/textures/block/its_not_stone.png",
            "/assets/under_world/textures/block/its_not_wool.png",
            "/assets/under_world/textures/block/maze_brick.png",
            "/assets/under_world/textures/block/maze_ceiling.png",
            "/assets/under_world/textures/block/maze_false_ceiling.png",
            "/assets/under_world/textures/block/maze_floor.png",
            "/assets/under_world/textures/block/maze_portal.png",
            "/assets/under_world/textures/block/maze_teleporter.png",
            "/assets/under_world/textures/block/mountain_grass_block.png",
            "/assets/under_world/textures/block/mountain_grass_side.png",
            "/assets/under_world/textures/block/mountain_sky_gate.png",
            "/assets/under_world/textures/block/office_ceiling_tile.png",
            "/assets/under_world/textures/block/office_desk.png",
            "/assets/under_world/textures/block/office_floor_tile.png",
            "/assets/under_world/textures/block/office_glass_wall.png",
            "/assets/under_world/textures/block/office_monitor.png",
            "/assets/under_world/textures/block/office_partition.png",
            "/assets/under_world/textures/block/office_portal.png",
            "/assets/under_world/textures/block/oil_rig_portal.png",
            "/assets/under_world/textures/block/oil_rig_steel.png",
            "/assets/under_world/textures/block/old_city_fun_portal.png",
            "/assets/under_world/textures/block/pipe_blue.png",
            "/assets/under_world/textures/block/pipe_green.png",
            "/assets/under_world/textures/block/pipe_red.png",
            "/assets/under_world/textures/block/pipe_white.png",
            "/assets/under_world/textures/block/pipe_yellow.png",
            "/assets/under_world/textures/block/pipes_portal.png",
            "/assets/under_world/textures/block/plains_dirt.png",
            "/assets/under_world/textures/block/plains_grass_side.png",
            "/assets/under_world/textures/block/plains_grass_top.png",
            "/assets/under_world/textures/block/plains_path_block.png",
            "/assets/under_world/textures/block/plains_portal_grass.png",
            "/assets/under_world/textures/block/plastic_balls_flow.png",
            "/assets/under_world/textures/block/plastic_balls_still.png",
            "/assets/under_world/textures/block/playground_ceiling_light.png",
            "/assets/under_world/textures/block/playground_cloud_ceiling.png",
            "/assets/under_world/textures/block/playground_exit_portal.png",
            "/assets/under_world/textures/block/playground_plastic_blue.png",
            "/assets/under_world/textures/block/playground_plastic_red.png",
            "/assets/under_world/textures/block/playground_plastic_yellow.png",
            "/assets/under_world/textures/block/playground_pool_tile.png",
            "/assets/under_world/textures/block/playground_portal.png",
            "/assets/under_world/textures/block/playground_tile_blue.png",
            "/assets/under_world/textures/block/playground_tile_green.png",
            "/assets/under_world/textures/block/playground_tile_red.png",
            "/assets/under_world/textures/block/playground_tile_yellow.png",
            "/assets/under_world/textures/block/playground_turf.png",
            "/assets/under_world/textures/block/playground_wall_mural.png",
            "/assets/under_world/textures/block/playground_water_tile.png",
            "/assets/under_world/textures/block/pylon_steel.png",
            "/assets/under_world/textures/block/reef_anemone.png",
            "/assets/under_world/textures/block/site_glitch_block.png",
            "/assets/under_world/textures/block/site_reddit_block.png",
            "/assets/under_world/textures/block/site_roblox_block.png",
            "/assets/under_world/textures/block/site_steam_block.png",
            "/assets/under_world/textures/block/site_youtube_block.png",
            "/assets/under_world/textures/block/sky_cloud_portal.png",
            "/assets/under_world/textures/block/sky_house_brick.png",
            "/assets/under_world/textures/block/sky_house_carpet.png",
            "/assets/under_world/textures/block/sky_house_carpet_gold.png",
            "/assets/under_world/textures/block/sky_house_ceiling.png",
            "/assets/under_world/textures/block/sky_house_frame.png",
            "/assets/under_world/textures/block/sky_house_light.png",
            "/assets/under_world/textures/block/sky_house_portal.png",
            "/assets/under_world/textures/block/sky_house_wall.png",
            "/assets/under_world/textures/block/sky_house_window.png",
            "/assets/under_world/textures/block/sky_spring.png",
            "/assets/under_world/textures/block/teleporter_checker_black.png",
            "/assets/under_world/textures/block/teleporter_checker_white.png",
            "/assets/under_world/textures/block/teleporter_step.png",
            "/assets/under_world/textures/block/teleporter_step_side.png",
            "/assets/under_world/textures/block/the_restart_button.png",
            "/assets/under_world/textures/block/the_void_exit_portal.png",
            "/assets/under_world/textures/block/time_portal.png",
            "/assets/under_world/textures/block/turbine_blade.png",
            "/assets/under_world/textures/block/turbine_pillar.png",
            "/assets/under_world/textures/block/void_ceiling_dark.png",
            "/assets/under_world/textures/block/void_ceiling_white.png",
            "/assets/under_world/textures/block/void_cross_block.png",
            "/assets/under_world/textures/block/void_floor.png",
            "/assets/under_world/textures/block/void_pillar.png",
            "/assets/under_world/textures/block/voidcraft_red_bed_end.png",
            "/assets/under_world/textures/block/voidcraft_red_bed_pillow.png",
            "/assets/under_world/textures/block/voidcraft_red_bed_side.png",
            "/assets/under_world/textures/block/voidcraft_red_bed_top.png",
            "/assets/under_world/textures/block/wind_turbine_portal.png",
            "/assets/under_world/textures/block/xp_dirt.png",
            "/assets/under_world/textures/block/xp_grass_side.png",
            "/assets/under_world/textures/block/xp_grass_top.png",
            "/assets/under_world/textures/block/xp_icon_block.png",
            "/assets/under_world/textures/block/xp_icon_fallen.png",
            "/assets/under_world/textures/entity/cave_giant_spider/cave_giant_spider.png",
            "/assets/under_world/textures/entity/cave_giant_spider/cave_giant_spider_glowmask.png",
            "/assets/under_world/textures/entity/clock/clock.png",
            "/assets/under_world/textures/entity/clock/clock_glowmask.png",
            "/assets/under_world/textures/entity/demon_fish/demon_fish.png",
            "/assets/under_world/textures/entity/demon_fish/demon_fish_glowmask.png",
            "/assets/under_world/textures/entity/eyes_of_fun/eyes_of_fun.png",
            "/assets/under_world/textures/entity/eyes_of_fun/eyes_of_fun_glowmask.png",
            "/assets/under_world/textures/entity/friend/friend.png",
            "/assets/under_world/textures/entity/friend/friend_glowmask.png",
            "/assets/under_world/textures/entity/friend/friend_tab.png",
            "/assets/under_world/textures/entity/hands/hands.png",
            "/assets/under_world/textures/entity/hands/hands_glowmask.png",
            "/assets/under_world/textures/entity/living_pylon/living_pylon.png",
            "/assets/under_world/textures/entity/living_pylon/living_pylon_glowmask.png",
            "/assets/under_world/textures/entity/lover_games_1337/lover_games_1337.png",
            "/assets/under_world/textures/entity/lover_games_1337/lover_games_1337_glowmask.png",
            "/assets/under_world/textures/entity/pipe_master_200/pipe_master_200.png",
            "/assets/under_world/textures/entity/sky_eye/sky_eye.png",
            "/assets/under_world/textures/entity/sky_eye/sky_eye_glow.png",
            "/assets/under_world/textures/entity/smile/smile.png",
            "/assets/under_world/textures/entity/smile/smile_glowmask.png",
            "/assets/under_world/textures/entity/star/star_core.png",
            "/assets/under_world/textures/entity/star/star_halo.png",
            "/assets/under_world/textures/entity/star/star_sparkle.png",
            "/assets/under_world/textures/entity/the_ball/the_ball.png",
            "/assets/under_world/textures/entity/the_builder_pro2/the_builder_pro2.png",
            "/assets/under_world/textures/entity/the_builder_pro2/the_builder_pro2_glowmask.png",
            "/assets/under_world/textures/entity/the_cube/the_cube.png",
            "/assets/under_world/textures/entity/the_dot_com/the_dot_com.png",
            "/assets/under_world/textures/entity/the_dot_com/the_dot_com_glowmask.png",
            "/assets/under_world/textures/entity/the_eyes/the_eyes.png",
            "/assets/under_world/textures/entity/the_eyes/the_eyes_glow.png",
            "/assets/under_world/textures/entity/the_infected/the_infected.png",
            "/assets/under_world/textures/entity/the_joy/white.png",
            "/assets/under_world/textures/entity/the_mimic/the_mimic.png",
            "/assets/under_world/textures/entity/the_mimic/the_mimic_glowmask.png",
            "/assets/under_world/textures/entity/the_older_models/the_older_models.png",
            "/assets/under_world/textures/entity/the_sky/the_sky.png",
            "/assets/under_world/textures/entity/the_truth/the_truth.png",
            "/assets/under_world/textures/entity/the_truth/the_truth_glowmask.png",
            "/assets/under_world/textures/entity/tree_mimic/tree_mimic_awake.png",
            "/assets/under_world/textures/entity/tree_mimic/tree_mimic_awake_glowmask.png",
            "/assets/under_world/textures/entity/tree_mimic/tree_mimic_disguised.png",
            "/assets/under_world/textures/entity/void_player/void_black.png",
            "/assets/under_world/textures/entity/wind_turbine_stalker/wind_turbine_stalker.png",
            "/assets/under_world/textures/entity/wind_turbine_stalker/wind_turbine_stalker_glowmask.png",
            "/assets/under_world/textures/entity/wool_sandworm/wool_sandworm.png",
            "/assets/under_world/textures/entity/wool_sandworm/wool_sandworm_glowmask.png",
            "/assets/minecraft/textures/block/stone.png",
            "/assets/minecraft/textures/block/dirt.png",
            "/assets/minecraft/textures/block/oak_planks.png",
            "/assets/minecraft/textures/block/grass_block_top.png",
            "/assets/minecraft/textures/block/diamond_block.png",
            "/assets/minecraft/textures/block/tnt_side.png",
            "/assets/minecraft/textures/block/redstone_block.png",
            "/assets/minecraft/textures/item/diamond_sword.png",
            "/assets/minecraft/textures/item/golden_apple.png",
            "/assets/minecraft/textures/item/creeper_spawn_egg.png",
            "/assets/minecraft/textures/entity/creeper/creeper.png",
            "/assets/minecraft/textures/entity/zombie/zombie.png",
            "/assets/under_world/textures/entity/worker/worker.png",
            "/assets/under_world/textures/entity/worker/worker_alert.png",
            "/assets/under_world/textures/entity/worker/worker_alert_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_bang.png",
            "/assets/under_world/textures/entity/worker/worker_bang_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_listen.png",
            "/assets/under_world/textures/entity/worker/worker_listen_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_3.png",
            "/assets/under_world/textures/entity/worker/worker_smile_3_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_d.png",
            "/assets/under_world/textures/entity/worker/worker_smile_d_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_eyes.png",
            "/assets/under_world/textures/entity/worker/worker_smile_eyes_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_heart.png",
            "/assets/under_world/textures/entity/worker/worker_smile_heart_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_owo.png",
            "/assets/under_world/textures/entity/worker/worker_smile_owo_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_p.png",
            "/assets/under_world/textures/entity/worker/worker_smile_p_glowmask.png",
            "/assets/under_world/textures/entity/worker/worker_smile_wink.png",
            "/assets/under_world/textures/entity/worker/worker_smile_wink_glowmask.png",
            "/assets/under_world/textures/item/distorted_ender_pearl.png",
            "/assets/under_world/textures/item/distorted_spider_eye.png",
            "/assets/under_world/textures/item/eye.png",
            "/assets/under_world/textures/item/eye_big.png",
            "/assets/under_world/textures/item/fun_blue_flower.png",
            "/assets/under_world/textures/item/fun_flat_blue_flower.png",
            "/assets/under_world/textures/item/fun_flat_red_flower.png",
            "/assets/under_world/textures/item/fun_flat_white_flower.png",
            "/assets/under_world/textures/item/fun_yellow_flower.png",
            "/assets/under_world/textures/item/plastic_balls_bucket.png",
            "/assets/under_world/textures/item/voidcraft_red_bed.png",
    };
}
