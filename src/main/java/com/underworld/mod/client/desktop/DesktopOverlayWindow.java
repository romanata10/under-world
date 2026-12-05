package com.underworld.mod.client.desktop;

import com.underworld.mod.client.desktop.GdiEffects.Effect;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;

/**
 * One layered, focus-less, click-through window covering the whole monitor.
 *
 * <p>This is how the mod gets out of Minecraft without fighting it: the window is created with
 * {@code setFocusableWindowState(false)} and {@code setAutoRequestFocus(false)}, so the GLFW
 * window keeps the keyboard and the mouse, the game never loses focus, and nothing is delivered
 * to the player's cursor. There is no taskbar entry, no title bar and no decoration of any kind -
 * it is a picture painted directly on the desktop.
 *
 * <p>Everything is on the AWT event thread and torn down the moment {@link #stop()} is called, so
 * a crash inside one of the effects cannot leave a stray window behind.
 */
final class DesktopOverlayWindow {
    private static final int FPS = 50;

    private final JWindow window;
    private final Panel panel;
    private final Timer timer;
    private final long startNanos = System.nanoTime();
    private final int durationMillis;
    private final Random random = new Random();
    private volatile boolean stopped;

    /** Which scare this window is showing. */
    enum Kind { GDI, NOTEPAD, ERROR_STORM, GO_AWAY, HELLO }

    private final Kind kind;
    private final Effect effect;
    private final String payload;
    private final String fullText;
    private final long typeStart;

    private DesktopOverlayWindow(Kind kind, Effect effect, String payload, int durationMillis) {
        this.kind = kind;
        this.effect = effect;
        this.payload = payload;
        this.durationMillis = durationMillis;
        this.fullText = payload;
        this.typeStart = System.nanoTime();

        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();
        Rectangle bounds = device.getDefaultConfiguration().getBounds();
        this.window = new JWindow();
        this.panel = new Panel();
        this.window.setContentPane(this.panel);
        this.window.setBounds(bounds);
        this.window.setAlwaysOnTop(true);
        // the three lines that make this invisible to the game and to the player's mouse
        this.window.setFocusableWindowState(false);
        this.window.setAutoRequestFocus(false);
        this.window.setFocusable(false);
        if (device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)) {
            this.window.setBackground(new Color(0, 0, 0, 0));
        } else {
            // no compositing on this desktop: paint an opaque window instead. Still covers the
            // monitor, still takes no focus, only the transparency is gone.
            this.window.setBackground(Color.BLACK);
        }
        this.timer = new Timer(1000 / FPS, e -> {
            if (stopped) {
                return;
            }
            this.panel.repaint();
        });
        this.timer.setCoalesce(true);
    }

    static DesktopOverlayWindow gdi(Effect effect, int durationMillis) {
        return new DesktopOverlayWindow(Kind.GDI, effect, "", durationMillis);
    }

    static DesktopOverlayWindow notepad(String text, int durationMillis) {
        return new DesktopOverlayWindow(Kind.NOTEPAD, Effect.NONE, text, durationMillis);
    }

    static DesktopOverlayWindow errorStorm(int durationMillis) {
        return new DesktopOverlayWindow(Kind.ERROR_STORM, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow goAway(int durationMillis) {
        return new DesktopOverlayWindow(Kind.GO_AWAY, Effect.NONE, "GO AWAY", durationMillis);
    }

    static DesktopOverlayWindow hello(int durationMillis) {
        return new DesktopOverlayWindow(Kind.HELLO, Effect.NONE, "hello", durationMillis);
    }

    void show() {
        this.window.setVisible(true);
        this.window.toFront();
        this.timer.start();
    }

    void stop() {
        if (this.stopped) {
            return;
        }
        this.stopped = true;
        try {
            this.timer.stop();
        } catch (Throwable ignored) {
        }
        try {
            this.window.setVisible(false);
            this.window.dispose();
        } catch (Throwable ignored) {
        }
    }

    boolean isStopped() {
        return this.stopped;
    }

    private float progress() {
        if (this.durationMillis <= 0) {
            return 1.0F;
        }
        long elapsed = (System.nanoTime() - this.startNanos) / 1_000_000L;
        return Math.max(0.0F, Math.min(1.0F, elapsed / (float) this.durationMillis));
    }

    // ------------------------------------------------------------------ painting

    private final class Panel extends JPanel {
        private static final long serialVersionUID = 1L;

        Panel() {
            setOpaque(false);
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                float t = progress();
                switch (kind) {
                    case GDI -> paintGdi(g, w, h, t);
                    case NOTEPAD -> paintNotepad(g, w, h, t);
                    case ERROR_STORM -> paintErrorStorm(g, w, h, t);
                    case GO_AWAY -> paintGoAway(g, w, h, t);
                    case HELLO -> paintHello(g, w, h, t);
                }
            } catch (Throwable ignored) {
                // a broken frame must never take the game down with it
            } finally {
                g.dispose();
            }
        }

        // --- 1. the tunnel ----------------------------------------------------------------
        private void paintGdi(Graphics2D g, int w, int h, float t) {
            switch (effect) {
                case TUNNEL -> {
                    g.setColor(new Color(0, 0, 0, 210));
                    g.fillRect(0, 0, w, h);
                    int frames = 22;
                    for (int i = frames - 1; i >= 0; i--) {
                        float k = (i + (t * frames) % 1.0F) / frames;
                        int ix = (int) (w * 0.5F * k);
                        int iy = (int) (h * 0.5F * k);
                        int grey = (int) (30 + 120 * k);
                        g.setColor(new Color(grey, grey, grey, 235));
                        g.setStroke(new BasicStroke(1.0F + 3.0F * (1.0F - k)));
                        g.drawRect(ix, iy, w - 2 * ix, h - 2 * iy);
                    }
                    // the swirl: dark wedges rotating around the centre
                    double base = t * Math.PI * 6.0D;
                    for (int i = 0; i < 12; i++) {
                        double a = base + i * Math.PI / 6.0D;
                        int cx = w / 2 + (int) (Math.cos(a) * w * 0.44D);
                        int cy = h / 2 + (int) (Math.sin(a) * h * 0.44D);
                        int r = (int) (Math.min(w, h) * (0.05D + 0.04D * Math.sin(t * 8 + i)));
                        g.setColor(new Color(0, 0, 0, 140));
                        g.fillOval(cx - r, cy - r, r * 2, r * 2);
                    }
                }
                case MELT -> {
                    int strips = 48;
                    int stripH = Math.max(2, h / strips);
                    for (int i = 0; i < strips; i++) {
                        int y = i * stripH;
                        double phase = Math.sin(i * 0.55D + t * 9.0D);
                        int shift = (int) (phase * w * 0.2D * t);
                        int thick = (int) (stripH * (1.0D + 1.2D * Math.abs(phase) * t));
                        int hue = (i * 7) % 255;
                        g.setColor(new Color(255 - hue, hue, 60, (int) (140 + 110 * Math.abs(phase))));
                        g.fillRect(shift, y, w - Math.abs(shift), thick);
                    }
                }
                case INVERT -> {
                    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.86F));
                    g.setColor(Color.WHITE);
                    g.fillRect(0, 0, w, h);
                    g.setComposite(AlphaComposite.SrcOver);
                    for (int i = 0; i < 10; i++) {
                        int y = (int) ((System.currentTimeMillis() / 6L + i * 131) % h);
                        g.setColor(new Color(255, 0, 255, 70));
                        g.fillRect(0, y, w, 3);
                        g.setColor(new Color(0, 255, 140, 70));
                        g.fillRect(0, (y + h / 2) % h, w, 3);
                    }
                }
                case ICONS -> paintIconRain(g, w, h, t);
                case RAINBOW -> {
                    int bands = 40;
                    int bandH = Math.max(2, h / bands);
                    for (int i = 0; i < bands; i++) {
                        float hue = ((i / (float) bands) + t * 2.5F) % 1.0F;
                        g.setColor(Color.getHSBColor(hue, 0.88F, 1.0F));
                        g.fillRect(0, i * bandH, w, bandH + 1);
                    }
                    for (int i = 0; i < 5; i++) {
                        int cx = (int) ((0.5D + 0.42D * Math.sin(t * 3.4D + i * 1.9D)) * w);
                        int cy = (int) ((0.5D + 0.42D * Math.cos(t * 2.7D + i * 1.3D)) * h);
                        int r = (int) (Math.min(w, h) * 0.25D);
                        g.setColor(new Color(Color.HSBtoRGB((t * 2.0F + i * 0.2F) % 1.0F, 1.0F, 1.0F)
                                | 0xFF000000));
                        g.fillOval(cx - r, cy - r, r * 2, r * 2);
                    }
                }
                case ROTATE -> {
                    g.setColor(new Color(0, 0, 0, 200));
                    g.fillRect(0, 0, w, h);
                    g.translate(w / 2.0D, h / 2.0D);
                    g.rotate(Math.toRadians(t * 1080.0D));
                    g.setColor(new Color(255, 40, 30, 90));
                    for (int i = -12; i <= 12; i++) {
                        g.fillRect(i * (w / 12), -h, 6, h * 2);
                        g.fillRect(-w, i * (h / 8), w * 2, 5);
                    }
                    g.setColor(new Color(255, 255, 255, 40));
                    g.fillOval(-w / 3, -h / 3, (w * 2) / 3, (h * 2) / 3);
                }
                case SHATTER -> {
                    int shards = 160;
                    Random rng = new Random(77L);
                    for (int i = 0; i < shards; i++) {
                        float ox = rng.nextFloat();
                        float oy = rng.nextFloat();
                        float dx = (ox - 0.5F) * 2.0F;
                        float dy = (oy - 0.5F) * 2.0F;
                        int size = 16 + rng.nextInt(90);
                        int x = (int) (ox * w + dx * t * t * w * 0.7F);
                        int y = (int) (oy * h + dy * t * t * h * 0.7F + t * t * 200.0D);
                        int shade = 20 + rng.nextInt(120);
                        g.setColor(new Color(shade, shade, shade + 10, 235));
                        java.awt.Polygon p = new java.awt.Polygon();
                        p.addPoint(x, y);
                        p.addPoint(x + size, y + size / 3);
                        p.addPoint(x + size / 2, y + size);
                        g.fillPolygon(p);
                    }
                    g.setColor(new Color(0, 0, 0, (int) (220 * t)));
                    g.fillRect(0, 0, w, h);
                }
                default -> { }
            }
        }

        private void paintIconRain(Graphics2D g, int w, int h, float t) {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(0, 0, w, h);
            BufferedImage[] icons = DesktopEventClient.icons();
            if (icons.length == 0) {
                return;
            }
            Random rng = new Random(4242L);
            for (int i = 0; i < 70; i++) {
                BufferedImage icon = icons[i % icons.length];
                float speed = 0.5F + rng.nextFloat() * 2.2F;
                float x = rng.nextInt(Math.max(1, w));
                float phase = rng.nextFloat();
                float y = ((phase + t * speed) % 1.3F) * (h + 100) - 50;
                int size = 24 + rng.nextInt(64);
                double spin = Math.toRadians(t * 540.0D + rng.nextFloat() * 360.0D);
                Graphics2D gi = (Graphics2D) g.create();
                gi.translate(x, y);
                gi.rotate(spin);
                gi.drawImage(icon, -size / 2, -size / 2, size, size, null);
                gi.dispose();
            }
        }

        // --- 2. Notepad, typed out letter by letter ----------------------------------------
        private void paintNotepad(Graphics2D g, int w, int h, float t) {
            // a darkened desktop behind the window, then the window itself in the middle
            g.setColor(new Color(0, 0, 0, 130));
            g.fillRect(0, 0, w, h);
            BufferedImage note = DesktopEventClient.notepadImage();
            int nw = (int) Math.min(w * 0.72D, 980);
            int nh = note == null ? nw * 132 / 240 : nw * note.getHeight() / note.getWidth();
            int nx = (w - nw) / 2;
            int ny = (int) (h * 0.34D) - (int) (Math.sin(t * Math.PI) * 8);
            // a soft drop shadow, like a real window
            g.setColor(new Color(0, 0, 0, 110));
            g.fillRoundRect(nx + 10, ny + 12, nw, nh, 10, 10);
            if (note != null) {
                g.drawImage(note, nx, ny, nw, nh, null);
            } else {
                g.setColor(new Color(248, 249, 252));
                g.fillRoundRect(nx, ny, nw, nh, 8, 8);
            }

            // the title, drawn in the glass bar, and the menus under it
            double scale = nw / 240.0D;
            g.setFont(new Font("Segoe UI", Font.PLAIN, (int) Math.max(9, 10 * scale)));
            g.setColor(new Color(28, 32, 40));
            g.drawString("Untitled - Notepad", nx + (int) (24 * scale), ny + (int) (17 * scale));
            int menuX = nx + (int) (8 * scale);
            for (String menu : new String[]{"File", "Edit", "Format", "View", "Help"}) {
                g.drawString(menu, menuX, ny + (int) (31 * scale));
                menuX += g.getFontMetrics().stringWidth(menu) + (int) (14 * scale);
            }

            // the typed text: one character every ~70 ms, exactly as if somebody typed it
            long elapsed = (System.nanoTime() - typeStart) / 1_000_000L;
            int chars = (int) Math.min(fullText.length(), elapsed / 70L);
            String shown = fullText.substring(0, Math.max(0, chars));
            g.setFont(new Font("Consolas", Font.PLAIN, (int) Math.max(11, 13 * scale)));
            g.setColor(new Color(20, 20, 24));
            int textX = nx + (int) (6 * scale);
            int textY = ny + (int) (44 * scale);
            int lineHeight = g.getFontMetrics().getHeight();
            for (String line : wrap(shown, nw - (int) (34 * scale), g.getFontMetrics())) {
                g.drawString(line, textX, textY);
                textY += lineHeight;
            }
            // the caret
            if ((System.nanoTime() / 400_000_000L) % 2 == 0) {
                int caretX = textX + g.getFontMetrics().stringWidth(lastLine(shown));
                g.fillRect(caretX + 1, textY - lineHeight + 3, 2, lineHeight - 5);
            }
        }

        private java.util.List<String> wrap(String text, int width, java.awt.FontMetrics fm) {
            java.util.List<String> lines = new java.util.ArrayList<>();
            StringBuilder current = new StringBuilder();
            for (String word : text.split(" ")) {
                String probe = current.length() == 0 ? word : current + " " + word;
                if (fm.stringWidth(probe) > width && current.length() > 0) {
                    lines.add(current.toString());
                    current = new StringBuilder(word);
                } else {
                    current = new StringBuilder(probe);
                }
            }
            lines.add(current.toString());
            return lines;
        }

        private String lastLine(String text) {
            int idx = text.lastIndexOf(' ');
            if (idx < 0) {
                return text;
            }
            String[] parts = text.split(" ");
            return parts.length == 0 ? "" : parts[parts.length - 1];
        }

        // --- 3. the error storm -------------------------------------------------------------
        private void paintErrorStorm(Graphics2D g, int w, int h, float t) {
            g.setColor(new Color(10, 10, 12, 200));
            g.fillRect(0, 0, w, h);
            BufferedImage dialog = DesktopEventClient.errorImage();
            int dw = (int) Math.min(w * 0.34D, 460);
            int dh = dialog == null ? dw * 116 / 240 : dw * dialog.getHeight() / dialog.getWidth();

            g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(10, dw / 22)));
            java.awt.FontMetrics fm = g.getFontMetrics();

            // A pile of overlapping dialogs whose number grows every 900 ms, then they all
            // disappear at once - the reference error box, stamped over and over.
            long elapsed = (System.nanoTime() - startNanos) / 1_000_000L;
            int wanted = (int) Math.min(26, elapsed / 450L + 1);
            Random rng = new Random(9001L);
            for (int i = 0; i < wanted; i++) {
                int x = rng.nextInt(Math.max(1, w - dw));
                int y = rng.nextInt(Math.max(1, h - dh));
                if (dialog != null) {
                    g.drawImage(dialog, x, y, dw, dh, null);
                } else {
                    g.setColor(new Color(243, 245, 247));
                    g.fillRect(x, y, dw, dh);
                    g.setColor(new Color(60, 68, 78));
                    g.drawRect(x, y, dw, dh);
                }
                double scale = dw / 240.0D;
                g.setColor(new Color(28, 32, 40));
                g.drawString("explorer.exe", x + (int) (22 * scale), y + (int) (15 * scale));
                g.drawString("Send Feedback", x + dw - (int) (96 * scale), y + (int) (15 * scale));
                g.setColor(new Color(60, 68, 78));
                g.drawString("System call failed.", x + (int) (64 * scale), y + (int) (52 * scale));
                g.setColor(new Color(40, 48, 58));
                g.drawString("OK", x + dw - (int) (56 * scale), y + dh - (int) (18 * scale));
            }
            // a red vignette so it feels wrong rather than merely cluttered
            g.setColor(new Color(120, 0, 0, 60));
            g.fillRect(0, 0, w, h);
        }

        // --- 4. GO AWAY ---------------------------------------------------------------------
        private void paintGoAway(Graphics2D g, int w, int h, float t) {
            g.setColor(new Color(60, 0, 0, 240));
            g.fillRect(0, 0, w, h);
            // the screen "drops" - the red band slides down and the text follows it
            int drop = (int) (Math.min(1.0D, t * 6.0D) * h * 0.12D);
            g.setColor(new Color(20, 0, 0, 200));
            g.fillRect(0, 0, w, drop);

            int copies = 1 + (int) (t * 26.0D);
            g.setFont(new Font("Times New Roman", Font.BOLD, Math.max(28, h / 6)));
            java.awt.FontMetrics fm = g.getFontMetrics();
            String text = "GO AWAY";
            int tw = fm.stringWidth(text);
            Random rng = new Random(666L);
            for (int i = 0; i < copies; i++) {
                int x = rng.nextInt(Math.max(1, w - tw));
                int y = (int) (h * 0.25D) + rng.nextInt(Math.max(1, h / 2));
                g.setColor(new Color(255, 0, 0, 90 + rng.nextInt(120)));
                g.drawString(text, x, y);
            }
            g.setColor(new Color(255, 255, 255, 200));
            g.drawString(text, (w - tw) / 2, h / 2);
        }

        // --- 5. hello -----------------------------------------------------------------------
        private void paintHello(Graphics2D g, int w, int h, float t) {
            // only a small corner note, exactly as asked - the noise happens in the chat
            g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, h / 46)));
            g.setColor(new Color(255, 255, 255, 210));
            g.drawString("hello", w - 90, h - 24);
        }
    }

    static BufferedImage load(String path) {
        try (InputStream in = DesktopOverlayWindow.class.getResourceAsStream(path)) {
            return in == null ? null : ImageIO.read(in);
        } catch (Throwable t) {
            return null;
        }
    }
}
