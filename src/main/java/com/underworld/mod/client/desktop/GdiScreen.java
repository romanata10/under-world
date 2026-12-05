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
        NONE, TUNNEL, MELT, INVERT, ICONS, RAINBOW, ROTATE, SHATTER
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
        int column = Math.max(2, w / 220);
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

    /** Minecraft icons and block textures fall over the real desktop, tumbling. */
    private static void iconRain(Graphics2D g, int w, int h, BufferedImage captured, float t,
                                 List<Image> icons, Random rng) {
        g.drawImage(base(captured, w, h), 0, 0, w, h, null);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(0, 0, w, h);
        if (icons.isEmpty()) {
            return;
        }
        Random r = new Random(4242L);
        int count = 70;
        for (int i = 0; i < count; i++) {
            Image icon = icons.get(i % icons.size());
            float speed = 0.5F + r.nextFloat() * 1.7F;
            float startX = r.nextFloat() * w;
            float phase = r.nextFloat();
            float y = ((phase + t * speed) % 1.4F) * (h + 220) - 110;
            int size = Math.max(24, (int) (Math.min(w, h) * (0.05F + r.nextFloat() * 0.20F)));
            double spin = Math.toRadians(t * 540.0D + r.nextFloat() * 360.0D);
            Graphics2D gi = (Graphics2D) g.create();
            try {
                gi.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                gi.translate(startX, y);
                gi.rotate(spin);
                gi.drawImage(icon, -size / 2, -size / 2, size, size, null);
            } finally {
                gi.dispose();
            }
        }
        // a heavy wash at the end, so the rain reads as "the desktop is being buried"
        g.setColor(new Color(0, 0, 0, (int) (150 * t)));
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
        for (String path : ICON_PATHS) {
            Image img = DesktopEventClient.loadImage(path);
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

    /** Sixteen hand-drawn item icons plus a handful of real block textures. */
    private static final String[] ICON_PATHS = {
            "/assets/under_world/textures/gui/icon_creeper.png",
            "/assets/under_world/textures/gui/icon_grass.png",
            "/assets/under_world/textures/gui/icon_diamond.png",
            "/assets/under_world/textures/gui/icon_sword.png",
            "/assets/under_world/textures/gui/icon_heart.png",
            "/assets/under_world/textures/gui/icon_tnt.png",
            "/assets/under_world/textures/gui/icon_torch.png",
            "/assets/under_world/textures/gui/icon_apple.png",
            "/assets/under_world/textures/gui/icon_brick.png",
            "/assets/under_world/textures/gui/icon_cobble.png",
            "/assets/under_world/textures/gui/icon_gold.png",
            "/assets/under_world/textures/gui/icon_bed.png",
            "/assets/under_world/textures/gui/icon_water.png",
            "/assets/under_world/textures/gui/icon_emerald.png",
            "/assets/under_world/textures/gui/icon_ender_pearl.png",
            "/assets/under_world/textures/gui/icon_cake.png",
            "/assets/under_world/textures/block/sky_house_brick.png",
            "/assets/under_world/textures/block/sky_house_gold_carpet.png",
            "/assets/under_world/textures/block/sky_house_ceiling.png",
            "/assets/minecraft/textures/block/stone.png",
            "/assets/minecraft/textures/block/dirt.png",
            "/assets/minecraft/textures/block/oak_planks.png",
    };
}
