package com.underworld.mod.client.desktop;

/**
 * What every scare is, in one table, so the wiki, the command and the director cannot disagree.
 *
 * <p>The ids match {@link com.underworld.mod.network.DesktopEventPacket}: 10-16 are the seven GDI
 * screen effects, 0-3 the four window events, in the order the wiki lists them.
 */
public final class ScareEntry {
    /** Id sent over the network and used by the command. */
    public final int id;
    /** Lang key suffix for the wiki entry. */
    public final String key;
    /** Ticks the event lasts on the client. */
    public final int ticks;
    /** True for a GDI screen effect, false for a window event. */
    public final boolean gdi;
    /** The tickable action, so the panel can fire it with no server involved. */
    private final Runnable action;

    private ScareEntry(int id, String key, int ticks, boolean gdi, Runnable action) {
        this.id = id;
        this.key = key;
        this.ticks = ticks;
        this.gdi = gdi;
        this.action = action;
    }

    /** Fires this scare locally, on this client, right now. */
    public void fire() {
        this.action.run();
    }

    /** The seven screen effects first, then the four windows - the order of the wiki tabs. */
    public static final ScareEntry[] ALL = {
            new ScareEntry(10, "gdi_tunnel", 100, true,
                    () -> DesktopEventClient.playLocally(10, com.underworld.mod.event.ScareIds.durationTicks(10), "")),
            new ScareEntry(11, "gdi_melt", 100, true,
                    () -> DesktopEventClient.playLocally(11, com.underworld.mod.event.ScareIds.durationTicks(11), "")),
            new ScareEntry(12, "gdi_invert", 100, true,
                    () -> DesktopEventClient.playLocally(12, com.underworld.mod.event.ScareIds.durationTicks(12), "")),
            new ScareEntry(13, "gdi_icons", 100, true,
                    () -> DesktopEventClient.playLocally(13, com.underworld.mod.event.ScareIds.durationTicks(13), "")),
            new ScareEntry(14, "gdi_rainbow", 100, true,
                    () -> DesktopEventClient.playLocally(14, com.underworld.mod.event.ScareIds.durationTicks(14), "")),
            new ScareEntry(15, "gdi_rotate", 100, true,
                    () -> DesktopEventClient.playLocally(15, com.underworld.mod.event.ScareIds.durationTicks(15), "")),
            new ScareEntry(16, "gdi_shatter", 100, true,
                    () -> DesktopEventClient.playLocally(16, com.underworld.mod.event.ScareIds.durationTicks(16), "")),
            new ScareEntry(0, "notepad", 260, false,
                    () -> DesktopEventClient.playLocally(0, com.underworld.mod.event.ScareIds.durationTicks(0), "")),
            new ScareEntry(1, "error_storm", 180, false,
                    () -> DesktopEventClient.playLocally(1, com.underworld.mod.event.ScareIds.durationTicks(1), "")),
            new ScareEntry(2, "go_away", 80, false,
                    () -> DesktopEventClient.playLocally(2, com.underworld.mod.event.ScareIds.durationTicks(2), "")),
            new ScareEntry(3, "hello", 80, false,
                    () -> DesktopEventClient.playLocally(3, com.underworld.mod.event.ScareIds.durationTicks(3), "")),
    };

    /** The entry for an id, or null. */
    public static ScareEntry byId(int id) {
        for (ScareEntry entry : ALL) {
            if (entry.id == id) {
                return entry;
            }
        }
        return null;
    }

}
