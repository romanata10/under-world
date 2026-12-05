package com.underworld.mod.client.desktop;

import com.underworld.mod.client.desktop.GdiScreen.Effect;

import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

/**
 * The whole-monitor canvas.
 *
 * <p>A layered {@link JWindow} stretched over every monitor, with no decoration, no taskbar entry
 * and - crucially - {@code setFocusableWindowState(false)} plus {@code setAutoRequestFocus(false)},
 * so Minecraft keeps the keyboard and the mouse the entire time. It never appears in
 * {@code FocusLost}, never eats a click and never drops the game out of fullscreen.
 *
 * <p>The scare is painted over a live capture of the desktop (see {@link GdiScreen}), which is why
 * it covers the taskbar, other windows and the game at once: the tunnel really is the player's
 * screen bending, the shatter really is their screen breaking.
 */
final class DesktopOverlayWindow {
    private static final int FPS = 30;

    private JWindow window;
    private Panel panel;
    private Timer timer;
    private final long startNanos = System.nanoTime();
    private final int durationMillis;
    private final Rectangle bounds;
    private final Kind kind;
    private final Effect effect;
    private final String payload;
    private final Random random = new Random();
    private volatile boolean stopped;

    /** Captured desktop, taken once when the window opens. */
    private BufferedImage desktop;
    private List<Image> icons;

    enum Kind { GDI, NOTEPAD, ERROR_STORM, GO_AWAY, HELLO }

    private DesktopOverlayWindow(Kind kind, Effect effect, String payload, int durationMillis) {
        this.kind = kind;
        this.effect = effect;
        this.payload = payload == null ? "" : payload;
        this.durationMillis = durationMillis;
        this.bounds = DesktopSurface.monitorBounds();
        // The AWT objects are built in show(), on the event thread - see buildWindow().
    }

    /**
     * Creates the window and its timer. Must run on the AWT event thread.
     *
     * <p>Nothing here is focusable: {@code setFocusableWindowState(false)} and
     * {@code setAutoRequestFocus(false)} are what keep the game's keyboard, and
     * {@code setFocusable(false)} keeps the mouse from being grabbed by the panel.
     */
    /** The painter object does not need a window; the in-game fallback uses it directly. */
    private void ensurePanel() {
        if (this.panel == null) {
            this.panel = new Panel();
        }
    }

    private void buildWindow() {
        if (this.window != null) {
            return;
        }
        this.panel = new Panel();
        JWindow w = new JWindow();
        w.setContentPane(this.panel);
        w.setBounds(this.bounds);
        w.setAlwaysOnTop(true);
        w.setFocusableWindowState(false);
        w.setAutoRequestFocus(false);
        w.setFocusable(false);
        try {
            w.setBackground(new Color(0, 0, 0, 0));
        } catch (Throwable t) {
            w.setBackground(Color.BLACK);
        }
        this.window = w;
        this.timer = new Timer(1000 / FPS, e -> {
            if (!this.stopped && this.panel != null) {
                this.panel.repaint();
            }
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
        return new DesktopOverlayWindow(Kind.GO_AWAY, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow hello(int durationMillis) {
        return new DesktopOverlayWindow(Kind.HELLO, Effect.NONE, "hello", durationMillis);
    }

    /**
     * Opens the monitor window.
     *
     * @return true when a real window is on the screen, false when it could not be made - in which
     *         case the very same painter is used inside the game window instead of doing nothing
     */
    boolean show() {
        // The capture is taken here, on the calling thread, before the window covers the screen -
        // otherwise the effect would be filming itself. This is the only slow part and the probe
        // has already warmed AWT up, so it costs a few milliseconds.
        this.desktop = GdiScreen.captureScreen(this.bounds.width, this.bounds.height);
        if (this.effect == Effect.ICONS) {
            this.icons = GdiScreen.icons();
        }
        // Every AWT mutation goes to the event thread: showing a window from the render thread
        // works most of the time and deadlocks occasionally, which is exactly the sort of bug
        // that reads as "the update does nothing".
        try {
            if (java.awt.EventQueue.isDispatchThread()) {
                showNow();
            } else {
                java.awt.EventQueue.invokeAndWait(this::showNow);
            }
            return this.window != null && this.window.isVisible();
        } catch (Throwable t) {
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] no monitor window ({}); drawing the event inside the game",
                    t.toString());
            return false;
        }
    }

    private void showNow() {
        buildWindow();
        this.window.setVisible(true);
        this.window.toFront();
        this.timer.start();
    }

    void stop() {
        if (this.stopped) {
            return;
        }
        this.stopped = true;
        onEdt(() -> {
            try {
                if (this.timer != null) {
                    this.timer.stop();
                }
            } catch (Throwable ignored) {
            }
            try {
                if (this.window != null) {
                    this.window.setVisible(false);
                    this.window.dispose();
                    this.window = null;
                }
            } catch (Throwable ignored) {
            }
        });
    }

    /** Runs on the AWT event thread, immediately if we are already on it. */
    private static void onEdt(Runnable action) {
        try {
            if (java.awt.EventQueue.isDispatchThread()) {
                action.run();
            } else {
                java.awt.EventQueue.invokeLater(action);
            }
        } catch (Throwable t) {
            // no event queue at all: run it where we are and let the caller's try/catch decide
            try {
                action.run();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Paints the current frame into any canvas, so the same effect can be shown inside the game
     * window when no monitor window can be made.
     *
     * <p>This is the safety net: the events are supposed to leave Minecraft, but if AWT cannot
     * produce a window at all (a bare headless environment, a remote session that refuses one),
     * something has to happen or the player is left pressing a button that does nothing.
     */
    void paintInto(Graphics2D g, int w, int h) {
        ensurePanel();
        if (this.effect == Effect.ICONS && this.icons == null) {
            this.icons = GdiScreen.icons();
        }
        float t = progress();
        switch (this.kind) {
            case GDI -> GdiScreen.paint(g, w, h, this.desktop, this.effect, t,
                    this.icons == null ? List.of() : this.icons, this.random);
            case NOTEPAD -> this.panel.paintNotepad(g, w, h, t);
            case ERROR_STORM -> this.panel.paintErrorStorm(g, w, h, t);
            case GO_AWAY -> this.panel.paintGoAway(g, w, h, t);
            case HELLO -> this.panel.paintHello(g, w, h, t);
        }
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
            setOpaque(true);
            setBackground(Color.BLACK);
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                float t = progress();
                switch (kind) {
                    case GDI -> GdiScreen.paint(g, w, h, desktop, effect, t, icons == null
                            ? List.of() : icons, random);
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

        /** Black desktop with the photograph of the real Notepad window on it. */
        private void paintNotepad(Graphics2D g, int w, int h, float t) {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, w, h);
            if (desktop != null) {
                g.setColor(new Color(0, 0, 0, 90));
                g.drawImage(desktop, 0, 0, w, h, null);
                g.setColor(new Color(0, 0, 0, 140));
                g.fillRect(0, 0, w, h);
            }
            Image note = DesktopEventClient.notepadImage();
            int nw = (int) Math.min(w * 0.78D, 1150);
            int nh = note == null ? nw * 399 / 723 : nw * note.getHeight(null)
                    / note.getWidth(null);
            int nx = (w - nw) / 2;
            int ny = (h - nh) / 2;
            if (note == null) {
                return;
            }
            g.drawImage(note, nx, ny, nw, nh, null);

            // the piece of paper inside the photograph: where the typing happens
            double sx = nw / 723.0D;
            double sy = nh / 399.0D;
            int pageX = nx + (int) (32 * sx);
            int pageY = ny + (int) (128 * sy);
            int pageW = (int) (644 * sx);
            int baseline = pageY + (int) (18 * sy);

            int fontSize = Math.max(11, (int) (15 * sy));
            g.setFont(new Font("Consolas", Font.PLAIN, fontSize));
            FontMetrics fm = g.getFontMetrics();
            // one letter every 70 ms, exactly as if somebody were typing at the keyboard
            long elapsed = (System.nanoTime() - startNanos) / 1_000_000L;
            int chars = (int) Math.min(payload.length(), elapsed / 70L);
            String shown = payload.substring(0, Math.max(0, chars));
            g.setColor(new Color(16, 16, 20));
            int y = baseline;
            String last = "";
            for (String line : wrap(shown, pageW, fm)) {
                g.drawString(line, pageX, y);
                last = line;
                y += fm.getHeight();
            }
            if ((System.nanoTime() / 450_000_000L) % 2 == 0) {
                int caretX = pageX + (last.isEmpty() ? 0
                        : fm.stringWidth(last.substring(last.lastIndexOf(' ') + 1)));
                g.fillRect(caretX + 1, y - fm.getAscent(), Math.max(1, fontSize / 8),
                        fm.getAscent());
            }
        }

        private java.util.List<String> wrap(String text, int width, FontMetrics fm) {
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

        /**
         * The error storm: the same explorer.exe dialog from the photograph, stamped over the
         * desktop again and again for nine seconds, then all of them gone in one frame.
         */
        private void paintErrorStorm(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
            } else {
                g.setColor(new Color(12, 12, 16));
                g.fillRect(0, 0, w, h);
            }
            g.setColor(new Color(0, 0, 0, 165));
            g.fillRect(0, 0, w, h);
            Image dialog = DesktopEventClient.errorImage();
            if (dialog == null) {
                return;
            }
            int dw = (int) Math.min(w * 0.40D, 700);
            int dh = dw * 232 / 496;
            long elapsed = (System.nanoTime() - startNanos) / 1_000_000L;
            // a new dialog every 300 ms, up to a screen full of them
            int count = (int) Math.min(34, elapsed / 300L + 1);
            Random r = new Random(9001L);
            for (int i = 0; i < count; i++) {
                int x = r.nextInt(Math.max(1, w - dw));
                int y = r.nextInt(Math.max(1, h - dh));
                g.drawImage(dialog, x, y, dw, dh, null);
            }
            g.setColor(new Color(120, 0, 0, 50));
            g.fillRect(0, 0, w, h);
        }

        /** The desktop drained of colour, pushed into dark red, and GO AWAY multiplying. */
        private void paintGoAway(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
                // desaturate hard, then flood with red: the "saturation dropped" of the request
                g.setColor(new Color(90, 0, 0, 200));
                g.fillRect(0, 0, w, h);
                g.setColor(new Color(120, 10, 10, 110));
                g.fillRect(0, 0, w, h);
            } else {
                g.setColor(new Color(70, 0, 0));
                g.fillRect(0, 0, w, h);
            }
            // the drop: a black-red band sliding down over the picture
            int drop = (int) (Math.min(1.0F, t * 4.0F) * h * 0.18F);
            g.setColor(new Color(8, 0, 0, 190));
            g.fillRect(0, 0, w, drop);

            int copies = 1 + (int) (t * 40.0F);
            int fontSize = Math.max(30, h / 5);
            g.setFont(new Font("Times New Roman", Font.BOLD, fontSize));
            FontMetrics fm = g.getFontMetrics();
            String text = "GO AWAY";
            int tw = fm.stringWidth(text);
            Random r = new Random(666L);
            for (int i = 0; i < copies; i++) {
                int x = r.nextInt(Math.max(1, w - tw));
                int y = fm.getAscent() + r.nextInt(Math.max(1, h - fm.getHeight()));
                g.setColor(new Color(190 + r.nextInt(65), 0, 0, 70 + r.nextInt(150)));
                g.drawString(text, x, y);
            }
            g.setColor(new Color(255, 30, 20, 235));
            g.drawString(text, (w - tw) / 2, h / 2);
        }

        /** Only a small word in the corner - the noise is in the chat. */
        private void paintHello(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
            }
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(0, 0, w, h);
            int size = Math.max(14, h / 40);
            g.setFont(new Font("Segoe UI", Font.PLAIN, size));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(new Color(255, 255, 255, 190));
            g.drawString("hello", w - fm.stringWidth("hello") - w / 40, h - h / 30);
        }
    }
}
