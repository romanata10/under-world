package com.underworld.mod.client.desktop;

import com.underworld.mod.event.HelloChatSpam;
import com.underworld.mod.event.ScareIds;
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
    /** The video the browser scare opens. */
    public static final String BROWSER_URL = "https://youtu.be/VPPLEI9EzKs";

    /** A desktop scare that is currently running. */
    private static volatile Active active;
    /** Why the last attempt did nothing, shown in the panel. */
    private static volatile String lastFailure = "";

    private static Image notepadImage;
    private static Image errorImage;
    /** Independent flags: one image failing must never stop the other from being tried. */
    private static boolean notepadTried;
    private static boolean errorTried;

    private DesktopEventClient() {}

    // ------------------------------------------------------------------ resources

    /**
     * The Notepad screenshot, inserted as it is.
     *
     * <p>The "already tried" flag is per image. Sharing one between the two pictures is what made
     * Notepad stop appearing entirely: the error box was loaded first, set the shared flag, and
     * from then on the Notepad was never even looked for - so the event played its sound over an
     * empty screen.
     */
    @Nullable
    public static Image notepadImage() {
        if (notepadImage == null && !notepadTried) {
            notepadTried = true;
            notepadImage = loadImage("/assets/under_world/textures/gui/scare/notepad7.png");
            if (notepadImage == null) {
                // the pre-crop picture is still a valid Notepad; better than nothing at all
                notepadImage = loadImage("/assets/under_world/textures/gui/win7_notepad.png");
            }
            if (notepadImage == null) {
                // and if no asset can be read at all, paint one: the event must never be silent
                notepadImage = drawnNotepad();
            }
        }
        return notepadImage;
    }

    /** The explorer.exe error screenshot, inserted as it is. */
    @Nullable
    public static Image errorImage() {
        if (errorImage == null && !errorTried) {
            errorTried = true;
            errorImage = loadImage("/assets/under_world/textures/gui/scare/error.png");
            if (errorImage == null) {
                errorImage = loadImage("/assets/under_world/textures/gui/win7_error.png");
            }
            if (errorImage == null) {
                errorImage = GdiScreen.fallbackIcon(3);
            }
        }
        return errorImage;
    }

    /**
     * A Notepad window drawn from scratch, in the same proportions as the photograph.
     *
     * <p>The last line of defence: if the resource system cannot give us the PNG (a broken pack, a
     * dev environment without resources), the event still shows a window with a title bar and a
     * white page, and the typing appears in it. An event that draws nothing is indistinguishable
     * from an event that does not work.
     */
    private static Image drawnNotepad() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(707, 386,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = img.createGraphics();
        try {
            g.setColor(new java.awt.Color(240, 240, 240));
            g.fillRect(0, 0, 707, 386);
            // window frame
            g.setColor(new java.awt.Color(198, 214, 235));
            g.fillRect(0, 0, 707, 28);
            g.setColor(new java.awt.Color(120, 150, 190));
            g.drawRect(0, 0, 706, 385);
            g.drawLine(0, 28, 707, 28);
            // title
            g.setColor(new java.awt.Color(30, 30, 30));
            g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
            g.drawString("Untitled - Notepad", 8, 19);
            // menu bar
            g.setColor(new java.awt.Color(240, 240, 240));
            g.fillRect(2, 29, 705, 22);
            g.setColor(new java.awt.Color(60, 60, 60));
            g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
            g.drawString("File   Edit   Format   View   Help", 8, 44);
            // the white page the text goes on
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(23, 118, 634, 260);
            g.setColor(new java.awt.Color(230, 230, 230));
            g.drawRect(23, 118, 634, 260);
        } finally {
            g.dispose();
        }
        return img;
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
        /** Set for the events that act on the machine or the player rather than paint something. */
        MouseTakeover mouse;
        PlayerTakeover control;
        /** Set for the events that move, rename or minimise the game window itself. */
        WindowTakeover windowTakeover;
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
            if (a.event == ScareIds.SHUTDOWN) {
                // the fake shutdown is worth a second sound: the Windows "critical stop" chord
                play(Minecraft.getInstance(), ModSounds.SCARE_ERRORS.get(), 1.2F);
            }
            int millis = a.durationTicks * 50;
            switch (a.event) {
                case ScareIds.USB -> {
                    // nothing is painted: this one is only the sound of a device being unplugged,
                    // and that sound is started by playStartSound once the event is live
                    a.window = null;
                    lastFailure = "";
                    return true;
                }
                case ScareIds.MOUSE -> {
                    a.mouse = new MouseTakeover(millis);
                    return true;
                }
                case ScareIds.CONTROL -> {
                    a.control = new PlayerTakeover(millis);
                    return true;
                }
                case ScareIds.BROWSER -> {
                    boolean ok = DesktopSurface.openBrowser(BROWSER_URL);
                    if (!ok) {
                        lastFailure = "the browser could not be opened on this machine";
                        return false;
                    }
                    return true;
                }
                case DesktopEventPacket.NOTEPAD -> a.window = DesktopOverlayWindow.notepad(
                        notepadText(a.payload), millis);
                case DesktopEventPacket.ERROR_STORM ->
                        a.window = DesktopOverlayWindow.errorStorm(millis);
                case DesktopEventPacket.GO_AWAY -> a.window = DesktopOverlayWindow.goAway(millis);
                case DesktopEventPacket.HELLO -> a.window = DesktopOverlayWindow.hello(millis);
                case ScareIds.TASK_MANAGER -> a.window = DesktopOverlayWindow.taskManager(millis);
                case ScareIds.MINIMIZE -> {
                    // not a picture: the game window itself is minimised, and comes back by itself
                    a.windowTakeover = new WindowTakeover(WindowTakeover.Mode.MINIMIZE, millis);
                    a.windowTakeover.begin();
                    return true;
                }
                case ScareIds.HEADER -> {
                    // the title bar is renamed, one of three phrases at a time, never the same twice
                    a.windowTakeover = new WindowTakeover(WindowTakeover.Mode.TITLE, millis);
                    a.windowTakeover.begin();
                    return true;
                }
                case ScareIds.WINDOW_SHAKE -> {
                    a.windowTakeover = new WindowTakeover(WindowTakeover.Mode.SHAKE, millis);
                    a.windowTakeover.begin();
                    return true;
                }
                case ScareIds.SHUTDOWN -> a.window = DesktopOverlayWindow.shutdown(millis);
                case ScareIds.ERROR7 -> a.window = DesktopOverlayWindow.error7(
                        DesktopSurface.windowsUser(), millis);
                default -> {
                    GdiScreen.Effect effect = gdiEffectFor(a.event);
                    if (effect == GdiScreen.Effect.NONE) {
                        return false;
                    }
                    a.window = DesktopOverlayWindow.gdi(effect, millis);
                }
            }
            if (a.window == null) {
                // events that act on the window or the player have nothing to paint
                lastFailure = "";
                return true;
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
            case ScareIds.TUNNEL -> GdiScreen.Effect.TUNNEL;
            case ScareIds.MELT -> GdiScreen.Effect.MELT;
            case ScareIds.INVERT -> GdiScreen.Effect.INVERT;
            case ScareIds.ICONS -> GdiScreen.Effect.ICONS;
            case ScareIds.RAINBOW -> GdiScreen.Effect.RAINBOW;
            case ScareIds.ROTATE -> GdiScreen.Effect.ROTATE;
            case ScareIds.SHATTER -> GdiScreen.Effect.SHATTER;
            case ScareIds.CHECKER -> GdiScreen.Effect.CHECKER;
            case ScareIds.SHAKE -> GdiScreen.Effect.SHAKE;
            case ScareIds.EXPLODE -> GdiScreen.Effect.EXPLODE;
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
            case ScareIds.TASK_MANAGER -> ModSounds.SCARE_ERRORS.get();
            case ScareIds.MINIMIZE -> ModSounds.SCARE_DING.get();
            case ScareIds.SHUTDOWN -> ModSounds.SCARE_DING.get();
            case ScareIds.ERROR7 -> ModSounds.SCARE_ERRORS.get();
            case ScareIds.USB -> ModSounds.SCARE_USB.get();
            case ScareIds.BROWSER -> ModSounds.SCARE_TADA.get();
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
        if (a.mouse != null) {
            a.mouse.tick();
        }
        if (a.control != null) {
            a.control.tick();
        }
        if (a.windowTakeover != null) {
            a.windowTakeover.tick();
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
        if (a != null && a.mouse != null) {
            a.mouse.release();
        }
        if (a != null && a.control != null) {
            a.control.release();
        }
        if (a != null && a.windowTakeover != null) {
            a.windowTakeover.release();
        }
        if (a != null && a.window != null) {
            try {
                a.window.stop();
            } catch (Throwable ignored) {
            }
        }
    }

    /** One line for the wiki: the machine, the OS and whether a scare can reach the screen. */
    public static String machineLine() {
        return DesktopSurface.osName()
                + (DesktopSurface.isWindows11() ? "  (Windows 11 style)" : "")
                + "  user=" + DesktopSurface.windowsUser()
                + "  " + (DesktopSurface.available() ? "monitor ok" : "no monitor");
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

    /** The Windows account name the error box and the shutdown screen use. */
    public static String windowsUser() {
        return DesktopSurface.windowsUser();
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
