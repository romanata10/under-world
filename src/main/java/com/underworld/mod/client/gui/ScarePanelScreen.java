package com.underworld.mod.client.gui;

import com.underworld.mod.client.desktop.DesktopEventClient;
import com.underworld.mod.client.desktop.ScareEntry;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The desk of scares: every GDI effect and every window event on one screen, one click each.
 *
 * <p>Built because the command surface was the only way in, and the command needs permission level
 * two - in a fresh single player world with cheats off there was nowhere to click at all. This
 * screen fires the events straight from the client, so it works in single player, on a server of
 * somebody else, and in the main menu, with no permissions involved.
 *
 * <p>Open it with F9 or {@code /scares}.
 */
public final class ScarePanelScreen extends Screen {
    private static final int ACCENT = 0xFFE63946;
    private static final int PANEL = 0xCC0A0F16;
    private static final int BORDER = 0x883A4A60;
    private static final int TEXT = 0xFFCFD8E3;
    private static final int DIM = 0xFF8C9BB0;

    private final Screen parent;
    private final List<Button> effectButtons = new ArrayList<>();
    private final List<Button> windowButtons = new ArrayList<>();
    private Button randomButton;
    private Button stopButton;
    private Button probeButton;

    private String status = "";
    private long statusUntil;

    public ScarePanelScreen(Screen parent) {
        super(Component.translatable("under_world.scares.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.effectButtons.clear();
        this.windowButtons.clear();

        int margin = 14;
        int top = 44;

        // ---- column 1: the seven GDI screen effects
        int colW = (this.width - margin * 3) / 2;
        int x = margin;
        int y = top + 16;
        for (ScareEntry entry : ScareEntry.ALL) {
            if (!entry.gdi) {
                continue;
            }
            final ScareEntry target = entry;
            Button b = Button.builder(Component.translatable("under_world.scares." + entry.key),
                    btn -> fire(target)).bounds(x, y, colW, 20).build();
            this.addRenderableWidget(b);
            this.effectButtons.add(b);
            y += 23;
        }

        // ---- column 2: the four window events
        int x2 = margin * 2 + colW;
        int y2 = top + 16;
        for (ScareEntry entry : ScareEntry.ALL) {
            if (entry.gdi) {
                continue;
            }
            final ScareEntry target = entry;
            Button b = Button.builder(Component.translatable("under_world.scares." + entry.key),
                    btn -> fire(target)).bounds(x2, y2, colW, 20).build();
            this.addRenderableWidget(b);
            this.windowButtons.add(b);
            y2 += 23;
        }

        // ---- bottom row
        int bottom = Math.max(y, y2) + 12;
        int half = (colW - 6) / 2;
        this.randomButton = Button.builder(Component.translatable("under_world.scares.random"),
                btn -> fireRandom()).bounds(margin, bottom, half, 20).build();
        this.addRenderableWidget(this.randomButton);
        this.stopButton = Button.builder(Component.translatable("under_world.scares.stop"),
                btn -> {
                    DesktopEventClient.stop();
                    flash(I18n.get("under_world.scares.stopped"));
                }).bounds(margin + half + 6, bottom, half, 20).build();
        this.addRenderableWidget(this.stopButton);

        int x2b = margin * 2 + colW;
        this.probeButton = Button.builder(Component.translatable("under_world.scares.probe"),
                btn -> {
                    DesktopEventClient.invalidateProbe();
                    flash(DesktopEventClient.diagnostics());
                }).bounds(x2b, bottom, half, 20).build();
        this.addRenderableWidget(this.probeButton);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.back"),
                btn -> this.onClose())
                .bounds(x2b + half + 6, bottom, half, 20).build());
    }

    private void fire(ScareEntry entry) {
        // the panel is drawn over the game; closing it means the event is the only thing on
        // screen, and the game does not have to fight a GUI for the mouse
        this.minecraft.setScreen(null);
        entry.fire();
        String failure = DesktopEventClient.lastFailure();
        if (!failure.isEmpty()) {
            // nothing could be painted: say why, back in the game, in the chat
            var player = this.minecraft.player;
            if (player != null) {
                player.displayClientMessage(Component.translatable(
                        "under_world.scares.failed", failure), false);
            }
        }
    }

    private void fireRandom() {
        ScareEntry[] all = ScareEntry.ALL;
        fire(all[(int) (Math.random() * all.length)]);
    }

    private void flash(String text) {
        this.status = text;
        this.statusUntil = Util.getMillis() + 7000L;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // the same cathode-ray look as the rest of the mod's screens
        g.fillGradient(0, 0, this.width, this.height, 0xFF04060A, 0xFF0C121B);
        for (int y = 0; y < this.height; y += 3) {
            g.fill(0, y, this.width, y + 1, 0x22000000);
        }
        g.fill(0, 0, this.width, 26, 0xCC090D14);
        g.fill(0, 25, this.width, 26, ACCENT);
        g.drawString(this.font, this.title, 12, 9, 0xFFFF5566, false);
        String hint = I18n.get("under_world.scares.hint");
        g.drawString(this.font, hint, this.width - this.font.width(hint) - 12, 9, DIM, false);

        int margin = 14;
        int colW = (this.width - margin * 3) / 2;
        int top = 44;

        // panel behind each column, with its own heading
        g.fill(margin - 4, top - 4, margin + colW + 4, top + 12 + 7 * 23, PANEL);
        g.fill(margin - 4, top - 4, margin + colW + 4, top - 3, ACCENT);
        g.drawString(this.font, I18n.get("under_world.scares.gdi_header"), margin, top + 2,
                0xFFFF8A99, false);
        int x2 = margin * 2 + colW;
        g.fill(x2 - 4, top - 4, x2 + colW + 4, top + 12 + 4 * 23, PANEL);
        g.fill(x2 - 4, top - 4, x2 + colW + 4, top - 3, ACCENT);
        g.drawString(this.font, I18n.get("under_world.scares.window_header"), x2, top + 2,
                0xFFFF8A99, false);

        super.render(g, mouseX, mouseY, partialTick);

        // diagnostics: this is the answer to "why did nothing happen"
        int lineY = this.height - 34;
        g.fill(margin - 4, lineY - 4, this.width - margin + 4, lineY + 10, 0xCC05080D);
        g.drawString(this.font, DesktopEventClient.diagnostics(), margin, lineY, TEXT, false);

        if (!this.status.isEmpty() && Util.getMillis() < this.statusUntil) {
            int y = this.height - 20;
            g.fill(margin - 4, y - 4, this.width - margin + 4, y + 10, 0xDD05080D);
            g.drawString(this.font, this.status, margin, y, 0xFFFFC46B, false);
        } else if (!this.status.isEmpty()) {
            this.status = "";
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
