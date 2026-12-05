package com.underworld.mod.client.desktop;

import com.mojang.blaze3d.vertex.PoseStack;
import com.underworld.mod.network.DesktopEventPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.Random;

/**
 * The in-game fallback for the four window scares.
 *
 * <p>When the real AWT window cannot be opened - headless JVM, a locked-down desktop - these are
 * drawn over the Minecraft screen instead: the same Notepad being typed into, the same pile of
 * explorer.exe errors, the same red GO AWAY wash and the same corner "hello". The player sees the
 * event either way.
 */
public final class DesktopWindowsOverlay {
    private static final ResourceLocation NOTEPAD =
            new ResourceLocation("under_world", "textures/gui/win7_notepad.png");
    private static final ResourceLocation ERROR =
            new ResourceLocation("under_world", "textures/gui/win7_error.png");
    private static final int NOTEPAD_W = 240;
    private static final int NOTEPAD_H = 132;
    private static final int ERROR_W = 240;
    private static final int ERROR_H = 116;

    private DesktopWindowsOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        if (DesktopEventClient.isWindowUp()) {
            // the real window on the monitor is already showing this
            return;
        }
        DesktopEventClient.Snapshot snapshot = DesktopEventClient.snapshot();
        if (snapshot == null) {
            return;
        }
        if (snapshot.event() >= 10) {
            // a GDI effect owns the screen; the window overlay must not paint over it
            return;
        }
        float t = snapshot.progress();
        switch (snapshot.event()) {
            case DesktopEventPacket.NOTEPAD -> renderNotepad(g, width, height, snapshot, t);
            case DesktopEventPacket.ERROR_STORM -> renderErrorStorm(g, width, height, snapshot, t);
            case DesktopEventPacket.GO_AWAY -> renderGoAway(g, width, height, t);
            case DesktopEventPacket.HELLO -> renderHello(g, width, height);
            default -> { }
        }
    }

    private static void renderNotepad(GuiGraphics g, int w, int h,
                                      DesktopEventClient.Snapshot snapshot, float t) {
        g.fill(0, 0, w, h, 0x88000000);
        int nw = Math.min((int) (w * 0.72F), 640);
        int nh = nw * NOTEPAD_H / NOTEPAD_W;
        int nx = (w - nw) / 2;
        int ny = (int) (h * 0.30F) - (int) (Math.sin(t * Math.PI) * 6.0F);
        g.fill(nx + 6, ny + 8, nx + nw + 6, ny + nh + 8, 0x66000000);
        PoseStack notePose = g.pose();
        notePose.pushPose();
        notePose.translate(nx, ny, 0);
        notePose.scale(nw / (float) NOTEPAD_W, nh / (float) NOTEPAD_H, 1.0F);
        g.blit(NOTEPAD, 0, 0, 0, 0, NOTEPAD_W, NOTEPAD_H, NOTEPAD_W, NOTEPAD_H);
        notePose.popPose();

        float scale = nw / (float) NOTEPAD_W;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(nx, ny, 0);
        pose.scale(scale, scale, 1.0F);

        // caption and menus, drawn with the game font so it is always legible
        g.drawString(Minecraft.getInstance().font, "Untitled - Notepad", 24, 8, 0xFF1C2028);
        int menuX = 8;
        for (String menu : new String[]{"File", "Edit", "Format", "View", "Help"}) {
            g.drawString(Minecraft.getInstance().font, menu, menuX, 25, 0xFF3A3A3A);
            menuX += Minecraft.getInstance().font.width(menu) + 10;
        }
        // the typed text
        String full = snapshot.payload();
        int chars = (int) Math.min(full.length(), snapshot.elapsedMillis() / 70L);
        String shown = full.substring(0, chars);
        int line = 0;
        String[] words = shown.split(" ");
        StringBuilder current = new StringBuilder();
        for (String word : words) {
            String probe = current.length() == 0 ? word : current + " " + word;
            if (Minecraft.getInstance().font.width(probe) > NOTEPAD_W - 34) {
                g.drawString(Minecraft.getInstance().font, current.toString(), 6, 38 + line * 10,
                        0xFF14141A);
                line++;
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(probe);
            }
        }
        g.drawString(Minecraft.getInstance().font, current.toString(), 6, 38 + line * 10, 0xFF14141A);
        // caret
        if ((System.currentTimeMillis() / 400L) % 2 == 0) {
            int caretX = 6 + Minecraft.getInstance().font.width(current.toString());
            g.fill(caretX + 1, 37 + line * 10, caretX + 2, 45 + line * 10, 0xFF14141A);
        }
        pose.popPose();
    }

    private static void renderErrorStorm(GuiGraphics g, int w, int h,
                                         DesktopEventClient.Snapshot snapshot, float t) {
        g.fill(0, 0, w, h, 0xCC0A0A0C);
        int dw = Math.min((int) (w * 0.34F), 320);
        int dh = dw * ERROR_H / ERROR_W;
        int wanted = (int) Math.min(26, snapshot.elapsedMillis() / 450L + 1);
        Random rng = new Random(9001L);
        for (int i = 0; i < wanted; i++) {
            int x = rng.nextInt(Math.max(1, w - dw));
            int y = rng.nextInt(Math.max(1, h - dh));
            PoseStack errPose = g.pose();
            errPose.pushPose();
            errPose.translate(x, y, 0);
            errPose.scale(dw / (float) ERROR_W, dh / (float) ERROR_H, 1.0F);
            g.blit(ERROR, 0, 0, 0, 0, ERROR_W, ERROR_H, ERROR_W, ERROR_H);
            errPose.popPose();
            float scale = dw / (float) ERROR_W;
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 0);
            pose.scale(scale, scale, 1.0F);
            g.drawString(Minecraft.getInstance().font, "explorer.exe", 22, 7, 0xFF1C2028);
            g.drawString(Minecraft.getInstance().font, "Send Feedback", 240 - 96, 7, 0xFF1C2028);
            g.drawString(Minecraft.getInstance().font, "System call failed.", 64, 45, 0xFF3C444E);
            g.drawString(Minecraft.getInstance().font, "OK", 240 - 52, ERROR_H - 22, 0xFF28303A);
            pose.popPose();
        }
        g.fill(0, 0, w, h, 0x3C780000);
    }

    private static void renderGoAway(GuiGraphics g, int w, int h, float t) {
        g.fill(0, 0, w, h, 0xF03C0000);
        int drop = (int) (Math.min(1.0F, t * 6.0F) * h * 0.12F);
        g.fill(0, 0, w, drop, 0xC8140000);
        int copies = 1 + (int) (t * 26.0F);
        Random rng = new Random(666L);
        int tw = Minecraft.getInstance().font.width("GO AWAY") * 4;
        for (int i = 0; i < copies; i++) {
            int x = rng.nextInt(Math.max(1, w - Math.min(w, tw)));
            int y = (int) (h * 0.25F) + rng.nextInt(Math.max(1, h / 2));
            int alpha = 90 + rng.nextInt(120);
            g.drawString(Minecraft.getInstance().font, "GO AWAY", x, y,
                    (alpha << 24) | 0xFF0000);
        }
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(w / 2.0F, h / 2.0F, 0);
        pose.scale(4.0F, 4.0F, 1.0F);
        String text = "GO AWAY";
        g.drawString(Minecraft.getInstance().font, text,
                -Minecraft.getInstance().font.width(text) / 2, -4, 0xFFFFFFFF);
        pose.popPose();
    }

    private static void renderHello(GuiGraphics g, int w, int h) {
        String text = "hello";
        g.drawString(Minecraft.getInstance().font, text,
                w - Minecraft.getInstance().font.width(text) - 10, h - 20, 0xEEFFFFFF);
    }
}
