package com.underworld.mod.client.desktop;

import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Access to the real desktop, without ever asking for a Java window.
 *
 * <p>AWT is normally off the table inside Minecraft: the game runs on its own GLFW window with
 * {@code java.awt.headless} behaviour that makes {@code new Frame()} throw, and a second real
 * window would steal focus and drop the player out of fullscreen. But a <em>layered,
 * non-focusable, click-through</em> window needs none of that: it is created with
 * {@code setFocusableWindowState(false)}, never grabs input, never appears in the taskbar, and
 * {@code MouseExited}/{@code FocusLost} are never delivered to the game because the game keeps
 * focus the entire time.
 *
 * <p>Everything here is best-effort. If the environment genuinely cannot give us a window (a
 * headless server JVM, a Wayland session without XWayland, a locked-down graphics environment),
 * {@link #supported()} is false and the caller falls back to an in-game overlay so the event
 * still happens - it just stays inside Minecraft.
 */
public final class DesktopSurface {
    private static Boolean supported;
    private static Rectangle bounds;
    private static double scale = 1.0D;

    private DesktopSurface() {}

    /** Can this JVM paint on the monitor at all? Cached after the first answer. */
    public static synchronized boolean supported() {
        if (supported == null) {
            supported = probe();
        }
        return supported;
    }

    private static boolean probe() {
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return false;
            }
            GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] devices = env.getScreenDevices();
            if (devices.length == 0) {
                return false;
            }
            GraphicsDevice device = devices[0];
            GraphicsConfiguration config = device.getDefaultConfiguration();
            if (config == null) {
                return false;
            }
            // A one-pixel transparent-capable image is enough to prove that the toolkit is real
            // and that accelerated/translucent surfaces are available on this display.
            BufferedImage probe = config.createCompatibleImage(2, 2, java.awt.Transparency.TRANSLUCENT);
            Graphics2D g = probe.createGraphics();
            g.dispose();
            bounds = device.getDefaultConfiguration().getBounds();
            // The default transform of the screen tells us the DPI scale of the desktop, so the
            // effects can be drawn at native resolution instead of looking upscaled and blurry.
            try {
                java.awt.geom.AffineTransform t = device.getDefaultConfiguration()
                        .getDefaultTransform();
                scale = Math.max(1.0D, t.getScaleX());
            } catch (Throwable ignored) {
                scale = 1.0D;
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** The whole primary monitor, in desktop pixels. */
    public static Rectangle screenBounds() {
        if (bounds == null) {
            try {
                bounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
            } catch (Throwable t) {
                bounds = new Rectangle(0, 0, 1920, 1080);
            }
        }
        return bounds;
    }

    /** Desktop DPI scale, at least 1. */
    public static double dpiScale() {
        return scale;
    }
}
