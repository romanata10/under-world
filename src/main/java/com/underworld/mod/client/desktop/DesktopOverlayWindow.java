package com.underworld.mod.client.desktop;

import com.underworld.mod.client.desktop.GdiScreen.Effect;

import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;
import java.awt.BasicStroke;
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

    enum Kind { GDI, NOTEPAD, ERROR_STORM, GO_AWAY, HELLO, TASK_MANAGER, MINIMIZE, HEADER, SHUTDOWN, ERROR7 }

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

    static DesktopOverlayWindow taskManager(int durationMillis) {
        return new DesktopOverlayWindow(Kind.TASK_MANAGER, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow minimize(int durationMillis) {
        return new DesktopOverlayWindow(Kind.MINIMIZE, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow header(int durationMillis) {
        return new DesktopOverlayWindow(Kind.HEADER, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow shutdown(int durationMillis) {
        return new DesktopOverlayWindow(Kind.SHUTDOWN, Effect.NONE, "", durationMillis);
    }

    static DesktopOverlayWindow error7(String user, int durationMillis) {
        return new DesktopOverlayWindow(Kind.ERROR7, Effect.NONE, user, durationMillis);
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
            case TASK_MANAGER -> this.panel.paintTaskManager(g, w, h, t);
            case MINIMIZE -> this.panel.paintMinimize(g, w, h, t);
            case HEADER -> this.panel.paintHeader(g, w, h, t);
            case SHUTDOWN -> this.panel.paintShutdown(g, w, h, t);
            case ERROR7 -> this.panel.paintError7(g, w, h, t);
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
                    case TASK_MANAGER -> paintTaskManager(g, w, h, t);
                    case MINIMIZE -> paintMinimize(g, w, h, t);
                    case HEADER -> paintHeader(g, w, h, t);
                    case SHUTDOWN -> paintShutdown(g, w, h, t);
                    case ERROR7 -> paintError7(g, w, h, t);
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
            if (note == null) {
                return;
            }
            // The photo is a window, so it keeps its proportions and is sized like a real Notepad
            // window: about 60% of the screen width, never taller than 70% of the screen.
            int nw = (int) Math.min(w * 0.60D, 900);
            int nh = (int) (nw * (double) note.getHeight(null) / Math.max(1, note.getWidth(null)));
            if (nh > h * 0.70D) {
                nh = (int) (h * 0.70D);
                nw = (int) (nh * (double) note.getWidth(null) / Math.max(1, note.getHeight(null)));
            }
            int nx = (w - nw) / 2;
            int ny = (h - nh) / 2;
            g.drawImage(note, nx, ny, nw, nh, null);

            // the white page inside the photographed window, in fractions of the image
            double sx = nw / (double) note.getWidth(null);
            double sy = nh / (double) note.getHeight(null);
            int pageX = (int) (nx + 23 * sx);
            int pageY = (int) (ny + 118 * sy);
            int pageW = (int) (634 * sx);
            int pageH = (int) (260 * sy);
            // the page is already white in the photo; redrawing it keeps the typed text off the
            // window chrome when the image is scaled to a different size
            g.setColor(Color.WHITE);
            g.fillRect(pageX, pageY, pageW, pageH);

            int fontSize = Math.max(10, (int) (15 * sy));
            g.setFont(new Font("Consolas", Font.PLAIN, fontSize));
            FontMetrics fm = g.getFontMetrics();
            long elapsed = (System.nanoTime() - startNanos) / 1_000_000L;
            int chars = (int) Math.min(payload.length(), elapsed / 70L);
            String shown = payload.substring(0, Math.max(0, chars));
            g.setColor(new Color(16, 16, 20));
            int y = pageY + fm.getAscent() + (int) (6 * sy);
            String last = "";
            for (String line : wrap(shown, pageW - (int) (8 * sx), fm)) {
                if (y > pageY + pageH) {
                    break;
                }
                g.drawString(line, pageX + (int) (4 * sx), y);
                last = line;
                y += fm.getHeight();
            }
            if ((System.nanoTime() / 450_000_000L) % 2 == 0) {
                int caretX = pageX + (int) (4 * sx) + (last.isEmpty() ? 0
                        : fm.stringWidth(last.substring(last.lastIndexOf(' ') + 1)));
                g.fillRect(caretX + 1, y - fm.getAscent(), Math.max(1, fontSize / 8),
                        fm.getAscent());
            }
        }

        /**
         * The infected Windows 7 Task Manager: a real-looking window, its list eaten by black
         * growth, vines hanging out of it, and Minecraft sitting in the list glowing red with the
         * line that should not be there.
         */
        private void paintTaskManager(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
            }
            g.setColor(new Color(0, 0, 0, (int) (215 * Math.min(1.0F, t * 6.0F))));
            g.fillRect(0, 0, w, h);

            int ww = (int) Math.min(w * 0.68D, 980);
            int wh = (int) (ww * 0.62D);
            int wx = (w - ww) / 2;
            int wy = (h - wh) / 2;
            // a small "boot" animation: the window opens from the middle of the screen
            float boot = Math.min(1.0F, t * 5.0F);
            ww = (int) (ww * (0.6F + 0.4F * boot));
            wh = (int) (wh * (0.6F + 0.4F * boot));
            wx = (w - ww) / 2;
            wy = (h - wh) / 2;

            // the dark window frame, Windows 7 basic style
            g.setColor(new Color(58, 58, 62));
            g.fillRect(wx, wy, ww, wh);
            g.setColor(new Color(30, 30, 34));
            g.fillRect(wx + 3, wy + 3, ww - 6, wh - 6);
            // title bar
            g.setColor(new Color(72, 88, 108));
            g.fillRect(wx + 3, wy + 3, ww - 6, Math.max(18, wh / 14));
            g.setColor(new Color(235, 240, 248));
            g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(11, ww / 62)));
            int barH = Math.max(18, wh / 14);
            g.drawString("Windows Task Manager", wx + 10, wy + 3 + barH - barH / 3);
            g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(10, ww / 78)));
            g.drawString("File   Options   View   Help", wx + 10, wy + 3 + barH + Math.max(14, wh / 26));

            // the list of processes
            int listTop = wy + 3 + barH + Math.max(22, wh / 16);
            int rowH = Math.max(12, wh / 16);
            String[] names = {"system", "smss.exe", "csrss.exe", "explorer.exe", "dwm.exe",
                    "svchost.exe", "taskmgr.exe", "javaw.exe", "MinecraftLauncher.exe"};
            int rows = Math.min(names.length, Math.max(1, (wy + wh - listTop - rowH) / rowH));
            Random r = new Random(4242L);
            for (int i = 0; i < rows; i++) {
                int y = listTop + i * rowH;
                boolean minecraft = names[i].startsWith("Minecraft") || names[i].equals("javaw.exe");
                g.setColor(minecraft
                        ? new Color(150, 0, 0, 210)
                        : new Color(200, 205, 212, 45));
                g.fillRect(wx + 8, y - rowH + rowH / 4, ww - 16, rowH);
                g.setColor(minecraft ? new Color(255, 60, 60) : new Color(205, 210, 218));
                g.drawString(names[i], wx + 14, y);
                g.setColor(new Color(150, 150, 158));
                g.drawString(String.valueOf(1200 + r.nextInt(9000)), wx + (int) (ww * 0.55D), y);
                g.drawString(r.nextInt(9) + " %", wx + (int) (ww * 0.68D), y);
            }

            // Minecraft, glowing red, with the line that does not belong in a task manager
            int mineY = listTop + (rows - 1) * rowH;
            g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, ww / 52)));
            g.setColor(new Color(255, 40, 30, 235));
            String line = "Minecraft - DO NOT CLOSE - IT IS RUNNING YOU";
            g.drawString(line, wx + 14, Math.min(wy + wh - 10, mineY + rowH * 2));
            g.setColor(new Color(255, 90, 60, 160));
            g.drawString("status: alive   pid: " + (600 + r.nextInt(300)), wx + 14,
                    Math.min(wy + wh - 8, mineY + rowH * 3));

            // the infection: black growth eating the window from its edges and its corners
            Random inf = new Random(777L);
            for (int i = 0; i < 220; i++) {
                double a = inf.nextDouble() * Math.PI * 2.0D;
                double rad = inf.nextDouble();
                int px = (int) (wx + ww / 2.0D + Math.cos(a) * rad * ww * (0.35D + 0.25D * t));
                int py = (int) (wy + wh / 2.0D + Math.sin(a) * rad * wh * (0.35D + 0.25D * t));
                int size = 6 + inf.nextInt(Math.max(7, ww / 40));
                g.setColor(new Color(0, 0, 0, 170 + inf.nextInt(85)));
                g.fillOval(px, py, size, size * (1 + inf.nextInt(2)));
                g.setColor(new Color(40, 0, 0, 90));
                g.fillOval(px + size / 3, py + size / 3, Math.max(2, size / 2),
                        Math.max(2, size / 2));
            }
            // the black drips running out of the bottom edge
            g.setColor(new Color(4, 0, 0, 235));
            for (int i = 0; i < 14; i++) {
                int dx = wx + i * ww / 14 + inf.nextInt(Math.max(1, ww / 30));
                int dropLen = (int) (wh * (0.04F + inf.nextFloat() * 0.22F)
                        * (0.4F + 0.6F * Math.min(1.0F, t * 2.0F)));
                g.fillRoundRect(dx, wy + wh - 8, 10 + inf.nextInt(14), dropLen, 8, 8);
            }

            // vines: green-black strands hanging from the top of the window and out of the bottom
            Random vines = new Random(31337L);
            for (int i = 0; i < 22; i++) {
                int vx = wx + vines.nextInt(Math.max(1, ww));
                int len = (int) (wh * (0.15F + vines.nextFloat() * 0.75F)
                        * Math.min(1.0F, 0.25F + t));
                boolean bottom = vines.nextBoolean();
                int vy0 = bottom ? wy + wh - 4 : wy + 4;
                int vy1 = bottom ? vy0 + len : vy0 - len;
                g.setColor(new Color(18, 46 + vines.nextInt(30), 16, 190));
                g.setStroke(new BasicStroke(1.5F + vines.nextInt(2)));
                int steps = 6;
                int prevX = vx;
                int prevY = vy0;
                for (int sIdx = 1; sIdx <= steps; sIdx++) {
                    int nx = vx + (int) (Math.sin((sIdx + i) * 1.7D) * 8);
                    int ny = vy0 + (vy1 - vy0) * sIdx / steps;
                    g.drawLine(prevX, prevY, nx, ny);
                    // a leaf every couple of segments
                    if (sIdx % 2 == 0) {
                        g.setColor(new Color(34, 70 + vines.nextInt(26), 28, 160));
                        g.fillOval(nx - 3, ny - 3, 6, 4);
                        g.setColor(new Color(18, 46 + vines.nextInt(30), 16, 190));
                    }
                    prevX = nx;
                    prevY = ny;
                }
            }
            // a red vignette so the whole thing feels wrong
            int alphaRed = (int) (70 * Math.min(1.0F, t * 3.0F));
            g.setColor(new Color(120, 0, 0, alphaRed));
            g.fillRect(0, 0, w, h);
        }

        /**
         * The Minecraft window collapses like a real window being minimised: it shrinks towards the
         * taskbar in a swaying motion, then everything is the desktop again.
         */
        private void paintMinimize(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
            } else {
                g.setColor(new Color(18, 22, 30));
                g.fillRect(0, 0, w, h);
            }
            float k = Math.min(1.0F, t / 0.55F);
            float ease = k * k * (3.0F - 2.0F * k);
            int cw = (int) (w * (1.0F - 0.94F * ease));
            int ch = (int) (h * (1.0F - 0.94F * ease));
            int cx = (int) ((w - cw) / 2 + Math.sin(ease * 8.0D) * w * 0.03D * ease);
            int cy = (int) ((h - ch) / 2 + (h * 0.44D) * ease);
            // a plain dark "window" standing in for the game, with the title bar it really has
            g.setColor(new Color(20, 24, 30));
            g.fillRect(cx, cy, Math.max(2, cw), Math.max(2, ch));
            g.setColor(new Color(56, 64, 78));
            g.fillRect(cx, cy, Math.max(2, cw), Math.max(2, ch / 16));
            if (cw > 120) {
                g.setColor(new Color(220, 226, 236));
                g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(9, cw / 40)));
                g.drawString("Minecraft 1.20.1", cx + 8, cy + Math.max(9, ch / 16) - 3);
            }
            // the taskbar button it lands on, which blinks as it gets there
            int barW = Math.max(120, w / 6);
            int barH = Math.max(22, h / 26);
            int bx = w / 2 - barW / 2;
            int by = h - barH;
            g.setColor(new Color(16, 18, 22, 235));
            g.fillRect(0, by, w, barH);
            g.setColor(new Color(60, 72, 92));
            g.fillRect(bx, by + 3, barW, barH - 6);
            if (k >= 1.0F && ((System.nanoTime() / 250_000_000L) % 2 == 0)) {
                g.setColor(new Color(255, 190, 60, 200));
                g.fillRect(bx, by + 3, barW, barH - 6);
            }
            // after it lands there is nothing left but the desktop
            if (t > 0.62F) {
                g.setColor(new Color(0, 0, 0, (int) (255 * Math.min(1.0F, (t - 0.62F) / 0.2F))));
                g.fillRect(0, 0, w, h);
            }
        }

        /**
         * Words quietly appear in the window title bar - unrelated fragments, the kind that make a
         * person look twice - and then change.
         */
        private void paintHeader(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
            }
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, w, h);
            int barH = Math.max(28, h / 18);
            g.setColor(new Color(38, 44, 54));
            g.fillRect(0, 0, w, barH);
            g.setColor(new Color(70, 80, 96));
            g.fillRect(0, barH - 2, w, 2);
            // the word that is showing right now
            String[] words = {"beta_test_ai_0458", "hello", "come with me", "under_world",
                    "the computer boy", "is anybody there", "you are not alone"};
            int slot = (int) (t * 4.0F);
            if (slot >= words.length) {
                slot = words.length - 1;
            }
            String word = words[slot];
            // it types itself in
            float within = (t * 4.0F) - slot;
            int chars = Math.min(word.length(), (int) (within / 0.35F * word.length()));
            String shown = word.substring(0, Math.max(0, chars));
            g.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(12, barH / 2)));
            g.setColor(new Color(226, 232, 240));
            g.drawString(shown, 12, barH / 2 + Math.max(5, barH / 6));
            if (((System.nanoTime() / 350_000_000L) % 2 == 0) && chars < word.length()) {
                int tw = g.getFontMetrics().stringWidth(shown);
                g.fillRect(14 + tw, barH / 2 - Math.max(4, barH / 5), 2, Math.max(8, barH / 2));
            }
            // a few fake window buttons on the right, so it reads as a real title bar
            int bw = Math.max(14, barH / 2);
            for (int i = 0; i < 3; i++) {
                int bx = w - 14 - (i + 1) * (bw + 6);
                g.setColor(new Color(196, 202, 212, 180));
                if (i == 0) {
                    g.drawLine(bx, barH / 2 - 4, bx + bw, barH / 2 - 4);
                } else if (i == 1) {
                    g.drawRect(bx, barH / 2 - 4, bw, bw / 2);
                } else {
                    g.drawLine(bx, barH / 2 - 4, bx + bw, barH / 2 + 4);
                    g.drawLine(bx + bw, barH / 2 - 4, bx, barH / 2 + 4);
                }
            }
        }

        /**
         * The fake shutdown. It is drawn to look like the player's own Windows: Windows 10 spins
         * its dots and shows "Shutting down", Windows 11 dissolves its dots on a slightly cooler
         * background, and the real version is read from the OS at start-up.
         */
        private void paintShutdown(Graphics2D g, int w, int h, float t) {
            boolean eleven = com.underworld.mod.client.desktop.DesktopSurface.isWindows11();
            Color bg = eleven ? new Color(24, 26, 32) : new Color(0, 90, 158);
            g.setColor(bg);
            g.fillRect(0, 0, w, h);
            int size = Math.max(20, h / 24);
            String label = "Shutting down";
            g.setFont(new Font("Segoe UI", Font.PLAIN, size + 6));
            FontMetrics fm = g.getFontMetrics();
            int textW = fm.stringWidth(label);
            int cx = w / 2;
            int cy = h / 2;
            g.setColor(new Color(232, 236, 244));
            g.drawString(label, cx - textW / 2, cy - size);

            int dots = 5;
            int dot = Math.max(6, size / 2);
            int gap = dot * 2;
            int startX = cx - (dots * gap) / 2;
            int baseY = cy + size;
            for (int i = 0; i < dots; i++) {
                // Windows 10: dots ride a circle. Windows 11: dots orbiting, slightly wider.
                double phase = t * Math.PI * 6.0D + i * (Math.PI * 2.0D / dots);
                int dy = (int) (Math.sin(phase) * dot * (eleven ? 1.4D : 1.0D));
                int alpha = eleven ? 150 + (int) (90 * (0.5D + 0.5D * Math.cos(phase)))
                        : 255;
                g.setColor(new Color(232, 236, 244, Math.min(255, alpha)));
                g.fillOval(startX + i * gap, baseY + dy, dot, dot);
            }
            if (t > 0.9F) {
                // the screen goes fully black right at the end: the machine "is off"
                g.setColor(new Color(0, 0, 0,
                        (int) (255 * Math.min(1.0F, (t - 0.9F) / 0.1F))));
                g.fillRect(0, 0, w, h);
            }
        }

        /**
         * The Windows 7 error box, with the error sound, saying the player's own Windows account
         * name back at them.
         */
        private void paintError7(Graphics2D g, int w, int h, float t) {
            if (desktop != null) {
                g.drawImage(desktop, 0, 0, w, h, null);
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(0, 0, w, h);
            }
            Image dialog = DesktopEventClient.errorImage();
            int dw = (int) Math.min(w * 0.42D, 620);
            int dh = dialog == null ? dw * 232 / 496 : dw * dialog.getHeight(null)
                    / Math.max(1, dialog.getWidth(null));
            int dx = (w - dw) / 2;
            int dy = (h - dh) / 2;
            float pop = Math.min(1.0F, t * 8.0F);
            dw = (int) (dw * (0.85F + 0.15F * pop));
            dh = (int) (dh * (0.85F + 0.15F * pop));
            dx = (w - dw) / 2;
            dy = (h - dh) / 2;
            if (dialog != null && t < 0.72F) {
                g.drawImage(dialog, dx, dy, dw, dh, null);
            }
            // the text over the box: the question, with the account name in it
            if (t < 0.72F) {
                String user = DesktopSurface.windowsUser();
                String line = "are you scared? " + user;
                int fs = Math.max(11, (int) (dw / 30));
                g.setFont(new Font("Segoe UI", Font.PLAIN, fs));
                g.setColor(new Color(16, 16, 20));
                g.drawString("are you scared?", dx + (int) (dw * 0.12D), dy + (int) (dh * 0.35D));
                g.setColor(new Color(140, 0, 0));
                g.drawString(user, dx + (int) (dw * 0.12D), dy + (int) (dh * 0.35D) + fs + 4);
            }
            // then the box disappears and leaves a black screen with the name, twice
            if (t >= 0.72F) {
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, w, h);
                g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(18, h / 16)));
                g.setColor(new Color(200, 0, 0));
                String user = DesktopSurface.windowsUser();
                String txt = "are you scared? " + user;
                FontMetrics fm = g.getFontMetrics();
                g.drawString(txt, (w - fm.stringWidth(txt)) / 2, h / 2);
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
