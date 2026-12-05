package com.underworld.mod.client.desktop;

import com.underworld.mod.client.desktop.GdiEffects.Effect;
import com.underworld.mod.network.DesktopEventPacket;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

import javax.annotation.Nullable;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * The client half of the desktop scares: receives the packet, decides whether the real monitor is
 * available, and keeps the timed sequence of each event going.
 *
 * <p>Threading note: the AWT window and the game both need a clock, but they must never touch each
 * other's objects. The window owns its own {@code javax.swing.Timer} on the AWT thread; the game
 * side only ever calls {@code start}/{@code stop} on it, which are safe from any thread. Nothing
 * here is read by the renderer without going through a volatile field first.
 */
public final class DesktopEventClient {
    /** A desktop scare that is currently running. */
    private static volatile Active active;

    private static final ResourceLocation[] ICON_IDS = new ResourceLocation[]{
            new ResourceLocation("under_world", "textures/gui/icon_creeper.png"),
            new ResourceLocation("under_world", "textures/gui/icon_grass.png"),
            new ResourceLocation("under_world", "textures/gui/icon_diamond.png"),
            new ResourceLocation("under_world", "textures/gui/icon_sword.png"),
            new ResourceLocation("under_world", "textures/gui/icon_heart.png"),
            new ResourceLocation("under_world", "textures/gui/icon_tnt.png"),
            new ResourceLocation("under_world", "textures/gui/icon_torch.png"),
            new ResourceLocation("under_world", "textures/gui/icon_apple.png"),
            new ResourceLocation("under_world", "textures/gui/icon_brick.png"),
            new ResourceLocation("under_world", "textures/gui/icon_cobble.png"),
            new ResourceLocation("under_world", "textures/gui/icon_gold.png"),
            new ResourceLocation("under_world", "textures/gui/icon_bed.png"),
            new ResourceLocation("under_world", "textures/gui/icon_water.png"),
            new ResourceLocation("under_world", "textures/gui/icon_emerald.png"),
            new ResourceLocation("under_world", "textures/gui/icon_ender_pearl.png"),
            new ResourceLocation("under_world", "textures/gui/icon_cake.png"),
    };

    private static BufferedImage notepadImage;
    private static BufferedImage errorImage;
    private static BufferedImage[] iconImages;

    private DesktopEventClient() {}

    // ------------------------------------------------------------------ resources

    public static ResourceLocation[] iconTextures() {
        return ICON_IDS;
    }

    /** The drawn Notepad window, loaded once. */
    @Nullable
    public static BufferedImage notepadImage() {
        if (notepadImage == null) {
            notepadImage = DesktopOverlayWindow.load("/assets/under_world/textures/gui/win7_notepad.png");
        }
        return notepadImage;
    }

    /** The drawn explorer.exe error box, loaded once. */
    @Nullable
    public static BufferedImage errorImage() {
        if (errorImage == null) {
            errorImage = DesktopOverlayWindow.load("/assets/under_world/textures/gui/win7_error.png");
        }
        return errorImage;
    }

    /** The icon set, decoded once for the AWT painter. */
    public static BufferedImage[] icons() {
        if (iconImages == null) {
            BufferedImage[] out = new BufferedImage[ICON_IDS.length];
            for (int i = 0; i < ICON_IDS.length; i++) {
                ResourceLocation id = ICON_IDS[i];
                out[i] = DesktopOverlayWindow.load("/assets/" + id.getNamespace()
                        + "/" + id.getPath());
            }
            iconImages = out;
        }
        return iconImages;
    }

    // ------------------------------------------------------------------ lifecycle

    private static final class Active {
        final int event;
        final int durationTicks;
        final String payload;
        final long startMillis = System.currentTimeMillis();
        final long seed;
        @Nullable
        DesktopOverlayWindow window;
        /** True when a real monitor window is up, so the in-game twin must stay hidden. */
        boolean windowUp;
        boolean soundDone;
        int ticksAlive;

        Active(int event, int durationTicks, String payload) {
            this.event = event;
            this.durationTicks = durationTicks;
            this.payload = payload;
            this.seed = this.startMillis;
        }
    }

    /** Called on the client thread from the packet handler. */
    public static void begin(int event, int durationTicks, String payload) {
        // When the player has turned desktop scares off, the event still fires - it just stays
        // inside the Minecraft window, so the ClientTick hook can drive the in-game version.
        boolean allowDesktop = com.underworld.mod.config.UnderWorldConfigHolder.isDesktopScaresEnabled();
        stop();
        Active next = new Active(event, durationTicks, payload);
        active = next;
        // The GDI effects always start their in-game twin. If the real monitor turns out to be
        // available, the twin hides itself and the AWT window takes over, so a window that fails
        // to open can never swallow the event.
        if (event >= 10) {
            Effect effect = gdiEffectFor(event);
            if (effect != Effect.NONE) {
                GdiEffects.start(effect, durationTicks, next.seed);
            }
        }
        if (allowDesktop) {
            openWindow(next);
        }
        playStartSound(next);
    }

    private static void openWindow(Active a) {
        if (!DesktopSurface.supported()) {
            return;
        }
        try {
            int millis = a.durationTicks * 50;
            switch (a.event) {
                case DesktopEventPacket.NOTEPAD ->
                        a.window = DesktopOverlayWindow.notepad("hello " + a.payload
                                + " this server is not for you please leave from this server", millis);
                case DesktopEventPacket.ERROR_STORM ->
                        a.window = DesktopOverlayWindow.errorStorm(millis);
                case DesktopEventPacket.GO_AWAY -> a.window = DesktopOverlayWindow.goAway(millis);
                case DesktopEventPacket.HELLO -> a.window = DesktopOverlayWindow.hello(millis);
                default -> {
                    Effect effect = gdiEffectFor(a.event);
                    if (effect == Effect.NONE) {
                        return;
                    }
                    a.window = DesktopOverlayWindow.gdi(effect, millis);
                    a.windowUp = true;
                }
            }
            a.window.show();
            a.windowUp = true;
        } catch (Throwable t) {
            // no window on this desktop: the in-game overlay below carries the event instead
            a.window = null;
        }
    }

    /** Maps the GDI event ids onto the effect enum. */
    public static Effect gdiEffectFor(int event) {
        return switch (event) {
            case 10 -> Effect.TUNNEL;
            case 11 -> Effect.MELT;
            case 12 -> Effect.INVERT;
            case 13 -> Effect.ICONS;
            case 14 -> Effect.RAINBOW;
            case 15 -> Effect.ROTATE;
            case 16 -> Effect.SHATTER;
            default -> Effect.NONE;
        };
    }

    private static void playStartSound(Active a) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || a.soundDone) {
            return;
        }
        a.soundDone = true;
        var sound = switch (a.event) {
            case DesktopEventPacket.NOTEPAD -> ModSounds.WIN7_NOTIFICATION.get();
            case DesktopEventPacket.ERROR_STORM -> ModSounds.WIN7_ERROR.get();
            case DesktopEventPacket.GO_AWAY -> ModSounds.WIN7_DING.get();
            case DesktopEventPacket.HELLO -> ModSounds.WIN7_TADA.get();
            default -> null;
        };
        if (sound != null) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), sound,
                    SoundSource.MASTER, 1.6F, 1.0F, false);
        }
    }

    /** Called once a client tick. */
    public static void tick() {
        GdiEffects.tick();
        Active a = active;
        if (a == null) {
            return;
        }
        a.ticksAlive++;
        if (a.event == DesktopEventPacket.GO_AWAY) {
            // the ding repeats for the whole four seconds, on top of itself
            if (a.ticksAlive % 8 == 0) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null && mc.player != null) {
                    mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                            ModSounds.WIN7_DING.get(), SoundSource.MASTER, 1.2F, 1.0F, false);
                }
            }
        }
        if (a.ticksAlive > a.durationTicks) {
            stop();
        }
    }

    public static void stop() {
        Active a = active;
        active = null;
        GdiEffects.stop();
        if (a != null && a.window != null) {
            try {
                a.window.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * A read-only view of the running scare, so the in-game overlay never touches the mutable
     * state (and never needs to know about the AWT window at all).
     */
    public record Snapshot(int event, String payload, int durationTicks, long elapsedMillis) {
        /** How far through the event we are, 0..1. */
        public float progress() {
            long total = this.durationTicks * 50L;
            return total <= 0L ? 1.0F : Math.min(1.0F, this.elapsedMillis / (float) total);
        }
    }

    /** The running scare, or null. Called from the render thread once per frame. */
    @Nullable
    public static Snapshot snapshot() {
        Active a = active;
        if (a == null) {
            return null;
        }
        return new Snapshot(a.event, a.payload, a.durationTicks,
                System.currentTimeMillis() - a.startMillis);
    }

    /** Id of the running event, or -1. */
    public static int runningEvent() {
        Active a = active;
        return a == null ? -1 : a.event;
    }

    /** Is a real window painting on the monitor right now? */
    public static boolean isWindowUp() {
        Active a = active;
        return a != null && a.windowUp;
    }

    /** True while any desktop scare is running, for the overlay to know it should draw. */
    public static boolean isRunning() {
        return active != null;
    }

    /** The message the Notepad note types out, used by the in-game fallback too. */
    public static String notepadText(String playerName) {
        return "hello " + playerName + " this server is not for you please leave from this server";
    }

    /** Randomised join names for the "hello" chat spam: 4-8 letters then 1-5 digits. */
    public static String randomPlayerName(Random random) {
        int letters = 4 + random.nextInt(5);
        int digits = 1 + random.nextInt(5);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < letters; i++) {
            sb.append((char) ('a' + random.nextInt(26)));
        }
        for (int i = 0; i < digits; i++) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }
}
