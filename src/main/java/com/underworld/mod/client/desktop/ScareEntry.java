package com.underworld.mod.client.desktop;

/**
 * What every scare is, in one table, so the wiki, the command and the director cannot disagree.
 *
 * <p>The ids, their names and their durations come from {@link com.underworld.mod.event.ScareIds},
 * which is also what the command and the director use. Nothing here invents an id: a scare that is
 * missing from that table is missing everywhere, which is the only way the three can never drift.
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

    /** Every scare, GDI first - the same order as {@link com.underworld.mod.event.ScareIds#ALL}. */
    public static final ScareEntry[] ALL = build();

    private static ScareEntry[] build() {
        int[] ids = com.underworld.mod.event.ScareIds.ALL;
        ScareEntry[] entries = new ScareEntry[ids.length];
        for (int i = 0; i < ids.length; i++) {
            final int id = ids[i];
            entries[i] = new ScareEntry(id, com.underworld.mod.event.ScareIds.commandName(id),
                    com.underworld.mod.event.ScareIds.durationTicks(id),
                    com.underworld.mod.event.ScareIds.isGdi(id),
                    () -> DesktopEventClient.fireLocal(id));
        }
        return entries;
    }

    /** How many of the entries are GDI screen effects: the split between the two wiki tabs. */
    public static final int GDI_COUNT = com.underworld.mod.event.ScareIds.GDI.length;
}
