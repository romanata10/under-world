package com.underworld.mod.client.desktop;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Things done to the Minecraft <em>window itself</em>, rather than painted on top of it.
 *
 * <p>Three of the events are not pictures: the window can be minimised for real, its title bar can
 * be renamed, and the whole window can be shaken around the desktop. Doing that with GLFW instead
 * of drawing a fake is the difference between "an effect" and "the thing actually happened", which
 * is exactly what was asked for.
 *
 * <p>Every one of them restores what it changed - the window goes back to where it was, the title
 * goes back to what it was - and a backup timer restores it even if the game stops ticking (which
 * is the one thing that can happen when the window is minimised).
 */
final class WindowTakeover {
    enum Mode { TITLE, MINIMIZE, SHAKE }

    /** The three phrases the title bar cycles through, one per event, picked at random. */
    static final String[] TITLES = {"beta_test_ai_0458", "hello", "come with me"};

    private static final long TITLE_STEP_MS = 2200L;
    private static final long SHAKE_STEP_MS = 45L;

    private final Mode mode;
    private final long endMillis;
    private final java.util.Random random = new java.util.Random();

    private String originalTitle;
    private long nextTitle;
    private int titleIndex = -1;

    private int baseX;
    private int baseY;
    private boolean haveBase;
    private long nextShake;
    private boolean minimised;

    WindowTakeover(Mode mode, int durationMillis) {
        this.mode = mode;
        this.endMillis = System.currentTimeMillis() + Math.max(600L, durationMillis);
    }

    /** Starts the takeover: this is where the window is actually touched for the first time. */
    void begin() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        if (window == null) {
            return;
        }
        try {
            switch (this.mode) {
                case TITLE -> {
                    this.originalTitle = titleOf(window);
                    this.nextTitle = 0L;
                }
                case MINIMIZE -> {
                    if (window.isFullscreen()) {
                        // a fullscreen window cannot be minimised by GLFW; leave it alone rather
                        // than dropping the player out of fullscreen without asking
                        return;
                    }
                    this.minimised = true;
                    GLFW.glfwIconifyWindow(window.getWindow());
                    backupRestore(this.endMillis - System.currentTimeMillis() + 1500L);
                }
                case SHAKE -> {
                    if (window.isFullscreen()) {
                        return;
                    }
                    int[] x = new int[1];
                    int[] y = new int[1];
                    GLFW.glfwGetWindowPos(window.getWindow(), x, y);
                    this.baseX = x[0];
                    this.baseY = y[0];
                    this.haveBase = true;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** One client tick: cycles the title, shakes the window, or does nothing while minimised. */
    void tick() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        if (window == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now > this.endMillis) {
            release();
            return;
        }
        try {
            switch (this.mode) {
                case TITLE -> {
                    if (now < this.nextTitle) {
                        return;
                    }
                    this.nextTitle = now + TITLE_STEP_MS;
                    // never the same phrase twice in a row: a repeat reads as "nothing happened"
                    int next = this.random.nextInt(TITLES.length);
                    if (next == this.titleIndex) {
                        next = (next + 1) % TITLES.length;
                    }
                    this.titleIndex = next;
                    window.setTitle(TITLES[next]);
                }
                case SHAKE -> {
                    if (!this.haveBase || now < this.nextShake) {
                        return;
                    }
                    this.nextShake = now + SHAKE_STEP_MS;
                    int amplitude = 14;
                    int dx = this.random.nextInt(amplitude * 2 + 1) - amplitude;
                    int dy = this.random.nextInt(amplitude * 2 + 1) - amplitude;
                    GLFW.glfwSetWindowPos(window.getWindow(), this.baseX + dx, this.baseY + dy);
                }
                default -> {
                    // minimised: nothing to do until the timer restores it
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** The window title as GLFW has it right now, or a safe default on platforms without it. */
    private static String titleOf(Window window) {
        try {
            java.lang.reflect.Method m = GLFW.class.getMethod("glfwGetWindowTitle", long.class);
            Object title = m.invoke(null, window.getWindow());
            return title == null ? "Minecraft 1.20.1" : title.toString();
        } catch (Throwable t) {
            // LWJGL builds without glfwGetWindowTitle exist; the game's own default is fine
            return "Minecraft 1.20.1";
        }
    }

    /** Puts everything back: title, position, and a minimised window comes back up. */
    void release() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        if (window == null) {
            return;
        }
        try {
            switch (this.mode) {
                case TITLE -> {
                    if (this.originalTitle != null) {
                        window.setTitle(this.originalTitle);
                    }
                }
                case MINIMIZE -> {
                    if (this.minimised) {
                        this.minimised = false;
                        GLFW.glfwRestoreWindow(window.getWindow());
                        GLFW.glfwFocusWindow(window.getWindow());
                    }
                }
                case SHAKE -> {
                    if (this.haveBase) {
                        this.haveBase = false;
                        GLFW.glfwSetWindowPos(window.getWindow(), this.baseX, this.baseY);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Restores the window from a background timer.
     *
     * <p>A minimised window still ticks, but nothing guarantees that: if the loop is throttled or
     * paused, the player would be left with a game stuck in the taskbar. This makes sure they come
     * back either way.
     */
    private void backupRestore(long delayMillis) {
        java.util.concurrent.CompletableFuture
                .delayedExecutor(Math.max(500L, delayMillis),
                        java.util.concurrent.TimeUnit.MILLISECONDS)
                .execute(() -> Minecraft.getInstance().execute(this::release));
    }
}
