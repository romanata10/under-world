package com.underworld.mod.event;

import com.underworld.mod.network.DesktopEventPacket;

/**
 * The ids, names and durations of the eleven scares, in one place.
 *
 * <p>The command, the wiki, the director and the client all read from here, so a renamed effect or
 * a changed duration cannot drift between them - which is how a feature ends up half-wired and
 * looking broken.
 */
public final class ScareIds {
    /** Every scare, in the order the wiki lists them: the seven GDI effects first. */
    public static final int[] ALL = {10, 11, 12, 13, 14, 15, 16, 0, 1, 2, 3};

    public static final int GDI_TICKS = 20 * 5;
    public static final int NOTEPAD_TICKS = 20 * 13;
    public static final int ERROR_TICKS = 20 * 9;
    public static final int GO_AWAY_TICKS = 20 * 4;
    public static final int HELLO_TICKS = 20 * 4;

    private ScareIds() {}

    /** How long one scare lasts, in ticks. */
    public static int durationTicks(int event) {
        return switch (event) {
            case DesktopEventPacket.NOTEPAD -> NOTEPAD_TICKS;
            case DesktopEventPacket.ERROR_STORM -> ERROR_TICKS;
            case DesktopEventPacket.GO_AWAY -> GO_AWAY_TICKS;
            case DesktopEventPacket.HELLO -> HELLO_TICKS;
            default -> GDI_TICKS;
        };
    }

    /** The name used in {@code /scare <name>}. */
    public static String commandName(int event) {
        return switch (event) {
            case 10 -> "tunnel";
            case 11 -> "melt";
            case 12 -> "invert";
            case 13 -> "icons";
            case 14 -> "rainbow";
            case 15 -> "rotate";
            case 16 -> "shatter";
            case DesktopEventPacket.NOTEPAD -> "notepad";
            case DesktopEventPacket.ERROR_STORM -> "error_storm";
            case DesktopEventPacket.GO_AWAY -> "go_away";
            case DesktopEventPacket.HELLO -> "hello";
            default -> "none";
        };
    }

    /** What the effect actually does, for the command feedback. */
    public static String name(int event) {
        return switch (event) {
            case 10 -> "tunnel - the screen folds into itself";
            case 11 -> "melt - the screen runs down in strips";
            case 12 -> "invert - every colour reversed";
            case 13 -> "icons - Minecraft icons raining down";
            case 14 -> "rainbow - the screen turns psychedelic";
            case 15 -> "rotate - the screen spins";
            case 16 -> "shatter - the screen breaks";
            case DesktopEventPacket.NOTEPAD -> "notepad - types your name";
            case DesktopEventPacket.ERROR_STORM -> "error_storm - explorer.exe errors pile up";
            case DesktopEventPacket.GO_AWAY -> "go_away - dark red GO AWAY";
            case DesktopEventPacket.HELLO -> "hello - a word, then strangers join";
            default -> "unknown";
        };
    }
}
