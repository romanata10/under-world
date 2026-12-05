package com.underworld.mod.client.desktop;

import com.underworld.mod.event.HelloChatSpam;
import com.underworld.mod.network.DesktopEventPacket;
import com.underworld.mod.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import javax.annotation.Nullable;
import java.awt.Image;
import java.util.Random;

/**
 * The client half of the desktop scares: receives the packet, opens the window that covers the
 * monitor, and keeps the timed sequence of each event going.
 *
 * <p>The events are meant to leave Minecraft and paint over the whole monitor. If AWT cannot give
 * us a window at all - a truly headless JVM, a remote session that refuses layered windows - the
 * same painter is drawn inside the game window instead, and the wiki says so. Doing nothing at all
 * would look exactly like the update being broken.
 */
public final class DesktopEventClient {
    /** A desktop scare that is currently running. */
    private static volatile Active active;
    /** Why the last attempt did nothing, shown in the panel. */
    private static volatile String lastFailure = "";

    private static Image notepadImage;
    private static Image errorImage;
    private static Boolean imagesTried;

    private DesktopEventClient() {}

    // ------------------------------------------------------------------ resources

    /** The Notepad screenshot, inserted as it is. */
    @Nullable
    public static Image notepadImage() {
        if (notepadImage == null && !Boolean.TRUE.equals(imagesTried)) {
            notepadImage = loadImage("/assets/under_world/textures/gui/scare/notepad.png");
        }
        return notepadImage;
    }

    /** The explorer.exe error screenshot, inserted as it is. */
    @Nullable
    public static Image errorImage() {
        if (errorImage == null && !Boolean.TRUE.equals(imagesTried)) {
            errorImage = loadImage("/assets/under_world/textures/gui/scare/error.png");
        }
        imagesTried = Boolean.TRUE;
        return errorImage;
    }

    /** Loads any bundled PNG as an AWT image (never null-safe for the caller, hence the check). */
    @Nullable
    static Image loadImage(String path) {
        try (java.io.InputStream in = DesktopEventClient.class.getResourceAsStream(path)) {
            return in == null ? null : javax.imageio.ImageIO.read(in);
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------ lifecycle

    private static final class Active {
        final int event;
        final int durationTicks;
        final String payload;
        final long startMillis = System.currentTimeMillis();
        @Nullable
        DesktopOverlayWindow window;
        boolean windowUp;
        /** True when the event runs inside the game window because no monitor was available. */
        boolean inGameOnly;
        int ticksAlive;

        Active(int event, int durationTicks, String payload) {
            this.event = event;
            this.durationTicks = durationTicks;
            this.payload = payload;
        }
    }

    /**
     * Fires a scare from this client only - no packet, no permission, no server.
     *
     * <p>This is what the wiki play button uses. It exists because the server
     * path needs a server that has the mod and a player with permission level 2: in a fresh single
     * player world with cheats off, {@code /underworld trigger} does not even exist. The panel is
     * for the person who wants to see what the mod does.
     */
    public static void playLocally(int event, int durationTicks, String payload) {
        Minecraft mc = Minecraft.getInstance();
        String name = mc.player == null ? "player" : mc.player.getGameProfile().getName();
        beginLocal(event, durationTicks, payload == null || payload.isEmpty() ? name : payload);
    }

    /** Fires a scare from this client, with an explicit player name for the Notepad. */
    public static void beginLocal(int event, int durationTicks, String payload) {
        begin(event, durationTicks, payload);
    }

    /**
     * Fires a scare from this client on the game thread, with the duration the director would use.
     *
     * <p>This is what {@code /scare} uses in single player: the command runs on the server thread,
     * and opening an AWT window from there is asking for a deadlock.
     */
    public static void fireLocal(int event) {
        Minecraft mc = Minecraft.getInstance();
        String name = mc.player == null ? "" : mc.player.getGameProfile().getName();
        int ticks = com.underworld.mod.event.ScareIds.durationTicks(event);
        mc.execute(() -> beginLocal(event, ticks, name));
    }

    /** Called on the client thread from the packet handler and from the wiki. */
    public static void begin(int event, int durationTicks, String payload) {
        stop();
        if (!com.underworld.mod.config.UnderWorldConfigHolder.isDesktopScaresEnabled()) {
            com.underworld.mod.UnderWorldMod.LOGGER.info(
                    "[under_world] desktop scares are switched off in under_world-client.toml; "
                            + "ignoring scare {}", event);
            lastFailure = "desktop scares are off in under_world-client.toml";
            return;
        }
        Active next = new Active(event, durationTicks, payload == null ? "" : payload);
        if (!openWindow(next)) {
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] desktop scare {} dropped: {}", event, lastFailure);
            if (lastFailure.isEmpty()) {
                lastFailure = "no usable display";
            }
            return;
        }
        lastFailure = "";
        active = next;
        playStartSound(next);
        if (event == DesktopEventPacket.HELLO) {
            HelloChatSpam.beginLocal();
        }
    }

    private static boolean openWindow(Active a) {
        // the headless bypass has to happen before AWT classes are touched
        DesktopSurface.bypassHeadless();
        boolean monitor = DesktopSurface.available();
        try {
            int millis = a.durationTicks * 50;
            switch (a.event) {
                case DesktopEventPacket.NOTEPAD -> a.window = DesktopOverlayWindow.notepad(
                        notepadText(a.payload), millis);
                case DesktopEventPacket.ERROR_STORM ->
                        a.window = DesktopOverlayWindow.errorStorm(millis);
                case DesktopEventPacket.GO_AWAY -> a.window = DesktopOverlayWindow.goAway(millis);
                case DesktopEventPacket.HELLO -> a.window = DesktopOverlayWindow.hello(millis);
                default -> {
                    GdiScreen.Effect effect = gdiEffectFor(a.event);
                    if (effect == GdiScreen.Effect.NONE) {
                        return false;
                    }
                    a.window = DesktopOverlayWindow.gdi(effect, millis);
                }
            }
            if (!monitor) {
                // no AWT window at all: the in-game overlay draws this same painter
                a.windowUp = false;
                a.inGameOnly = true;
                lastFailure = "no monitor (" + DesktopSurface.describe() + ") - drawn in game";
                com.underworld.mod.UnderWorldMod.LOGGER.warn(
                        "[under_world] scare {} has no monitor, drawing it inside the game",
                        a.event);
                return true;
            }
            boolean up = a.window.show();
            a.windowUp = up;
            a.inGameOnly = !up;
            if (!up) {
                lastFailure = "the monitor window was refused - drawn in game";
            }
            return true;
        } catch (Throwable t) {
            com.underworld.mod.UnderWorldMod.LOGGER.warn(
                    "[under_world] desktop scare window failed: {}", t.toString());
            lastFailure = t.getClass().getSimpleName() + ": " + t.getMessage();
            a.window = null;
            a.windowUp = false;
            return false;
        }
    }

    /** Maps the GDI event ids onto the effect enum. */
    public static GdiScreen.Effect gdiEffectFor(int event) {
        return switch (event) {
            case 10 -> GdiScreen.Effect.TUNNEL;
            case 11 -> GdiScreen.Effect.MELT;
            case 12 -> GdiScreen.Effect.INVERT;
            case 13 -> GdiScreen.Effect.ICONS;
            case 14 -> GdiScreen.Effect.RAINBOW;
            case 15 -> GdiScreen.Effect.ROTATE;
            case 16 -> GdiScreen.Effect.SHATTER;
            default -> GdiScreen.Effect.NONE;
        };
    }

    private static void playStartSound(Active a) {
        Minecraft mc = Minecraft.getInstance();
        var sound = switch (a.event) {
            case DesktopEventPacket.NOTEPAD -> ModSounds.SCARE_NOTEPAD.get();
            case DesktopEventPacket.ERROR_STORM -> ModSounds.SCARE_ERRORS.get();
            case DesktopEventPacket.GO_AWAY -> ModSounds.SCARE_GO_AWAY.get();
            case DesktopEventPacket.HELLO -> ModSounds.SCARE_HELLO.get();
            default -> null;
        };
        if (sound != null) {
            play(mc, sound, 1.6F);
        }
    }

    private static void play(Minecraft mc, net.minecraft.sounds.SoundEvent sound, float volume) {
        if (sound == null) {
            return;
        }
        try {
            if (mc.level != null && mc.player != null) {
                mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        sound, SoundSource.MASTER, volume, 1.0F, false);
            } else if (mc.getSoundManager() != null) {
                // no world (the wiki can be open from the main menu): play it straight at the
                // listener, with no position at all
                mc.getSoundManager().play(
                        net.minecraft.client.resources.sounds.SimpleSoundInstance
                                .forUI(sound, 1.0F));
            }
        } catch (Throwable ignored) {
            // a sound must never take the event down
        }
    }

    /** Called once a client tick. */
    public static void tick() {
        Active a = active;
        if (a == null) {
            return;
        }
        a.ticksAlive++;
        if (a.event == DesktopEventPacket.GO_AWAY && a.ticksAlive % 7 == 0) {
            // the ding keeps repeating over itself for the whole four seconds
            play(Minecraft.getInstance(), ModSounds.SCARE_GO_AWAY.get(), 1.1F);
        }
        if (a.ticksAlive > a.durationTicks) {
            stop();
        }
    }

    public static void stop() {
        Active a = active;
        com.underworld.mod.event.ClientChatBurst.stop();
        active = null;
        DesktopGameOverlay.dispose();
        if (a != null && a.window != null) {
            try {
                a.window.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /** The message the Notepad types: the player's own name in the middle of it. */
    public static String notepadText(String playerName) {
        return "hello " + playerName + " this server is not for you please leave from this server";
    }

    public static boolean isRunning() {
        return active != null;
    }

    /**
     * The painter of the running scare.
     *
     * <p>Handed to the in-game overlay for every scare, not only the ones without a window: if the
     * monitor window is up it covers the game and the fallback is invisible anyway, and if the
     * window silently failed to appear the player still sees the event instead of a dead button.
     */
    public static DesktopOverlayWindow inGamePainter() {
        Active a = active;
        return a == null ? null : a.window;
    }

    /** Is a window painting on the monitor right now? */
    public static boolean isWindowUp() {
        Active a = active;
        return a != null && a.windowUp;
    }

    /** Id of the running event, or -1. */
    public static int runningEvent() {
        Active a = active;
        return a == null ? -1 : a.event;
    }

    /**
     * Warms the desktop probe up on a background thread.
     *
     * <p>Called when a world finishes loading: the first AWT call in a JVM takes a few hundred
     * milliseconds (toolkit init, X connection, font loading) and doing it here means the first
     * scare does not stutter the game.
     */
    public static void warmUp() {
        Thread t = new Thread(() -> {
            try {
                DesktopSurface.bypassHeadless();
                DesktopSurface.available();
                com.underworld.mod.UnderWorldMod.LOGGER.info(
                        "[under_world] desktop scares: {}", DesktopSurface.describe());
            } catch (Throwable ignored) {
            }
        }, "under-world-desktop-probe");
        t.setDaemon(true);
        t.start();
    }

    /** Why the last attempt did nothing, or an empty string. Shown in the panel. */
    public static String lastFailure() {
        return lastFailure;
    }

    /** One-line state of this machine, for the panel: headless flag, monitors, capture. */
    public static String diagnostics() {
        return DesktopSurface.describe();
    }

    /** Drops the cached "can we use the desktop" answer, so the panel can re-probe. */
    public static void invalidateProbe() {
        DesktopSurface.invalidate();
    }

    /** Randomised join names for the hello chat spam: 4-8 letters, then 1-5 digits. */
    public static String randomPlayerName(Random random) {
        StringBuilder sb = new StringBuilder();
        int letters = 4 + random.nextInt(5);
        for (int i = 0; i < letters; i++) {
            sb.append((char) ('a' + random.nextInt(26)));
        }
        int digits = 1 + random.nextInt(5);
        for (int i = 0; i < digits; i++) {
            sb.append((char) ('0' + random.nextInt(10)));
        }
        return sb.toString();
    }
}
