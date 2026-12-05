package com.underworld.mod.client.desktop;

import java.awt.GraphicsConfiguration;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

/**
 * Access to the real desktop, and the bypass of the JVM's headless mode.
 *
 * <p>Minecraft itself is a headless-ish application: it never needs AWT, and some launchers even
 * set {@code java.awt.headless=true}. A layered, non-focusable window is still perfectly possible
 * on a normal desktop session, so before touching any AWT class this must run:
 *
 * <ol>
 *   <li>{@link #bypassHeadless()} clears the {@code java.awt.headless} flag while the AWT classes
 *       are still unloaded - the flag is read once, at {@code GraphicsEnvironment} class init, so
 *       clearing it first is what makes the difference between "AWT is unavailable" and a working
 *       window on the whole monitor;</li>
 *   <li>{@link #available()} then proves the display is really there (screen devices, a
 *       {@code Robot} and one test capture), because forcing the flag on a machine with no display
 *       at all turns a {@code HeadlessException} into something less predictable.</li>
 * </ol>
 *
 * <p>Every failure is swallowed: if the desktop cannot be used, the caller does nothing instead of
 * crashing the game.
 */
public final class DesktopSurface {
    private static Boolean available;
    private static boolean captureWorks = true;
    private static Rectangle bounds;
    private static boolean bypassDone;

    private DesktopSurface() {}

    /**
     * Removes the headless flag before AWT decides it cannot work.
     *
     * <p>Only touches the property when the JVM was started without an explicit value; if the user
     * (or the launcher) explicitly asked for headless, that is respected.
     */
    public static synchronized void bypassHeadless() {
        if (bypassDone) {
            return;
        }
        bypassDone = true;
        try {
            String explicit = System.getProperty("under_world.headless", "");
            boolean forcedOn = "true".equalsIgnoreCase(explicit);
            if (!forcedOn && "true".equalsIgnoreCase(System.getProperty("java.awt.headless"))) {
                System.setProperty("java.awt.headless", "false");
                com.underworld.mod.UnderWorldMod.LOGGER.info(
                        "[under_world] java.awt.headless was set, cleared it so the desktop scares "
                                + "can paint on the monitor");
            }
        } catch (Throwable ignored) {
        }
    }

    /** Forgets the cached probe answer, so the panel can test again after a display change. */
    public static synchronized void invalidate() {
        available = null;
        bounds = null;
        bypassDone = false;
    }

    /** One line for the panel: what this machine can actually do. */
    public static String describe() {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("headless=").append(GraphicsEnvironment.isHeadless());
        } catch (Throwable t) {
            sb.append("headless=?");
        }
        sb.append("  awt=");
        try {
            sb.append(GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices().length)
                    .append(" screen(s)");
            Rectangle b = monitorBounds();
            sb.append(' ').append(b.width).append('x').append(b.height);
        } catch (Throwable t) {
            sb.append("none (").append(t.getClass().getSimpleName()).append(')');
        }
        sb.append("  usable=").append(available())
                .append("  capture=").append(captureWorks());
        String failure = com.underworld.mod.client.desktop.DesktopEventClient.lastFailure();
        if (!failure.isEmpty()) {
            sb.append("  last: ").append(failure);
        }
        return sb.toString();
    }

    /** Can this JVM paint on the monitor at all? Cached after the first answer. */
    public static synchronized boolean available() {
        if (available == null) {
            bypassHeadless();
            available = probe();
        }
        return available;
    }

    private static boolean probe() {
        try {
            if (GraphicsEnvironment.isHeadless()) {
                com.underworld.mod.UnderWorldMod.LOGGER.warn(
                        "[under_world] no desktop: AWT reports headless, desktop scares disabled");
                return false;
            }
            GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] devices = env.getScreenDevices();
            if (devices.length == 0) {
                return false;
            }
            GraphicsConfiguration config = devices[0].getDefaultConfiguration();
            if (config == null) {
                return false;
            }
            // The toolkit has to initialise - that is the one thing a window really needs. The
            // screen capture is only a bonus: it makes the effects show the actual desktop, and
            // on a Wayland session or a locked-down box it can be forbidden while windows are
            // still perfectly possible. Failing it must never disable the events.
            Toolkit.getDefaultToolkit();
            bounds = unionOf(devices);
            captureWorks = testCapture(devices[0], bounds);
            if (!captureWorks) {
                com.underworld.mod.UnderWorldMod.LOGGER.info(
                        "[under_world] screen capture refused; the effects will use a drawn "
                                + "backdrop instead of a screenshot");
            }
            return true;
        } catch (Throwable t) {
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] desktop scares unavailable: {}", t.toString());
            return false;
        }
    }

    /** Can we read the framebuffer? Try once, quietly. */
    private static boolean testCapture(GraphicsDevice device, Rectangle union) {
        try {
            Robot robot = new Robot(device);
            BufferedImage test = robot.createScreenCapture(new Rectangle(
                    union.x, union.y, Math.min(64, union.width), Math.min(64, union.height)));
            return test != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether the framebuffer can be read, so effects know if they get a real screenshot. */
    public static boolean captureWorks() {
        available();
        return captureWorks;
    }

    private static Rectangle unionOf(GraphicsDevice[] devices) {
        Rectangle union = null;
        for (GraphicsDevice device : devices) {
            Rectangle b = device.getDefaultConfiguration().getBounds();
            if (union == null) {
                union = new Rectangle(b);
            } else {
                union = union.union(b);
            }
        }
        return union == null ? new Rectangle(0, 0, 1920, 1080) : union;
    }

    /** Every monitor together, in desktop pixels. */
    public static Rectangle monitorBounds() {
        if (bounds == null) {
            try {
                bounds = unionOf(GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getScreenDevices());
            } catch (Throwable t) {
                bounds = new Rectangle(0, 0, 1920, 1080);
            }
        }
        return bounds;
    }

    /** A robot bound to the default screen device, or null when there is none. */
    public static Robot newRobot() {
        try {
            GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
            GraphicsDevice[] devices = env.getScreenDevices();
            return devices.length == 0 ? null : new Robot(devices[0]);
        } catch (Throwable t) {
            return null;
        }
    }
}
