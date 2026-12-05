package com.underworld.mod.event;

import com.underworld.mod.network.DesktopEventPacket;

/**
 * The ids, names and durations of every scare, in one place.
 *
 * <p>The command, the wiki, the director and the client all read from here, so a renamed effect or
 * a changed duration cannot drift between them - which is how a feature ends up half-wired and
 * looking broken.
 */
public final class ScareIds {
    // ------------------------------------------------------------------ GDI screen effects
    public static final int TUNNEL = 10;
    public static final int MELT = 11;
    public static final int INVERT = 12;
    public static final int ICONS = 13;
    public static final int RAINBOW = 14;
    public static final int ROTATE = 15;
    public static final int SHATTER = 16;
    public static final int CHECKER = 17;
    public static final int SHAKE = 18;
    public static final int EXPLODE = 19;

    // ------------------------------------------------------------------ desktop events
    public static final int TASK_MANAGER = 4;
    public static final int MINIMIZE = 5;
    public static final int HEADER = 6;
    public static final int SHUTDOWN = 7;
    public static final int ERROR7 = 8;
    public static final int USB = 9;
    public static final int MOUSE = 20;
    public static final int CONTROL = 21;
    public static final int BROWSER = 22;
    public static final int WINDOW_SHAKE = 23;

    /** Every GDI screen effect. */
    public static final int[] GDI = {
            TUNNEL, MELT, INVERT, ICONS, RAINBOW, ROTATE, SHATTER, CHECKER, SHAKE, EXPLODE
    };

    /** Every desktop event (windows, sounds, the mouse and the keyboard). */
    public static final int[] DESKTOP = {
            DesktopEventPacket.NOTEPAD, DesktopEventPacket.ERROR_STORM,
            DesktopEventPacket.GO_AWAY, DesktopEventPacket.HELLO,
            TASK_MANAGER, MINIMIZE, HEADER, SHUTDOWN, ERROR7, USB, MOUSE, CONTROL, BROWSER,
            WINDOW_SHAKE
    };

    /** Everything, GDI first - the order the wiki tab lists them in. */
    public static final int[] ALL = concat(GDI, DESKTOP);

    public static final int GDI_TICKS = 20 * 5;
    public static final int NOTEPAD_TICKS = 20 * 13;
    public static final int ERROR_TICKS = 20 * 9;
    public static final int GO_AWAY_TICKS = 20 * 4;
    public static final int HELLO_TICKS = 20 * 4;
    public static final int TASK_MANAGER_TICKS = 20 * 9;
    public static final int MINIMIZE_TICKS = 20 * 4;
    public static final int HEADER_TICKS = 20 * 12;
    public static final int SHUTDOWN_TICKS = 20 * 7;
    public static final int ERROR7_TICKS = 20 * 9;
    public static final int USB_TICKS = 20 * 3;
    public static final int MOUSE_TICKS = 20 * 3;
    public static final int CONTROL_TICKS = 20 * 6;
    public static final int BROWSER_TICKS = 20 * 8;
    public static final int WINDOW_SHAKE_TICKS = 20 * 4;

    private ScareIds() {}

    private static int[] concat(int[] a, int[] b) {
        int[] out = new int[a.length + b.length];
        System.arraycopy(a, 0, out, 0, a.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    /** True when this id paints on the monitor rather than acting on the game. */
    public static boolean isGdi(int event) {
        for (int id : GDI) {
            if (id == event) {
                return true;
            }
        }
        return false;
    }

    /** How long one scare lasts, in ticks. */
    public static int durationTicks(int event) {
        return switch (event) {
            case DesktopEventPacket.NOTEPAD -> NOTEPAD_TICKS;
            case DesktopEventPacket.ERROR_STORM -> ERROR_TICKS;
            case DesktopEventPacket.GO_AWAY -> GO_AWAY_TICKS;
            case DesktopEventPacket.HELLO -> HELLO_TICKS;
            case TASK_MANAGER -> TASK_MANAGER_TICKS;
            case MINIMIZE -> MINIMIZE_TICKS;
            case HEADER -> HEADER_TICKS;
            case SHUTDOWN -> SHUTDOWN_TICKS;
            case ERROR7 -> ERROR7_TICKS;
            case USB -> USB_TICKS;
            case MOUSE -> MOUSE_TICKS;
            case CONTROL -> CONTROL_TICKS;
            case BROWSER -> BROWSER_TICKS;
            case WINDOW_SHAKE -> WINDOW_SHAKE_TICKS;
            default -> GDI_TICKS;
        };
    }

    /** The name used in {@code /scare <name>}. */
    public static String commandName(int event) {
        return switch (event) {
            case TUNNEL -> "tunnel";
            case MELT -> "melt";
            case INVERT -> "invert";
            case ICONS -> "icons";
            case RAINBOW -> "rainbow";
            case ROTATE -> "rotate";
            case SHATTER -> "shatter";
            case CHECKER -> "checker";
            case SHAKE -> "shake";
            case EXPLODE -> "explode";
            case DesktopEventPacket.NOTEPAD -> "notepad";
            case DesktopEventPacket.ERROR_STORM -> "error_storm";
            case DesktopEventPacket.GO_AWAY -> "go_away";
            case DesktopEventPacket.HELLO -> "hello";
            case TASK_MANAGER -> "task_manager";
            case MINIMIZE -> "minimize";
            case HEADER -> "header";
            case SHUTDOWN -> "shutdown";
            case ERROR7 -> "error7";
            case USB -> "usb";
            case MOUSE -> "mouse";
            case CONTROL -> "control";
            case BROWSER -> "browser";
            case WINDOW_SHAKE -> "window_shake";
            default -> "none";
        };
    }

    /** What the effect actually does, for the command feedback. */
    public static String name(int event) {
        return switch (event) {
            case TUNNEL -> "tunnel - the screen folds into itself";
            case MELT -> "melt - the screen runs down in strips";
            case INVERT -> "invert - every colour reversed";
            case ICONS -> "icons - Minecraft textures appear on the screen";
            case RAINBOW -> "rainbow - the screen turns psychedelic";
            case ROTATE -> "rotate - the screen spins";
            case SHATTER -> "shatter - the screen breaks";
            case CHECKER -> "checker - pink and black missing texture";
            case SHAKE -> "shake - the whole screen shakes";
            case EXPLODE -> "explode - the screen blows up";
            case DesktopEventPacket.NOTEPAD -> "notepad - types your name";
            case DesktopEventPacket.ERROR_STORM -> "error_storm - explorer.exe errors pile up";
            case DesktopEventPacket.GO_AWAY -> "go_away - dark red GO AWAY";
            case DesktopEventPacket.HELLO -> "hello - a word, then strangers join";
            case TASK_MANAGER -> "task_manager - an infected Task Manager";
            case MINIMIZE -> "minimize - the Minecraft window collapses";
            case HEADER -> "header - words appear in the window title";
            case SHUTDOWN -> "shutdown - fake computer shutdown";
            case ERROR7 -> "error7 - 'are you scared? <you>'";
            case USB -> "usb - the device unplugged sound";
            case MOUSE -> "mouse - the cursor moves by itself";
            case CONTROL -> "control - your player walks without you";
            case BROWSER -> "browser - opens the video in a browser";
            case WINDOW_SHAKE -> "window_shake - the game window itself rattles";
            default -> "unknown";
        };
    }

    /** The wiki lang key of one scare. */
    public static String wikiKey(int event) {
        return "scare." + commandName(event);
    }
}
