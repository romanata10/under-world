package com.underworld.mod.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.underworld.mod.UnderWorldMod;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Random;

public class UnderWorldTitleScreen extends TitleScreen {
    private static final ResourceLocation UNDER_WORLD_LOGO =
            UnderWorldMod.id("textures/gui/under_world_logo.png");

    private static final String[] HORROR_SPLASHES = {
            "this server is ^&^#&*",
            "friend joined the game",
            "don't click DOWNLOAD",
            "the plains never end",
            "welcome to the hell",
            "do not wake the turbine",
            "it watches from the wires",
            "freeze when the clock ticks",
            "don't look away from the petals",
            "something followed you out of the maze",
            "bring an axe for the wrong tree",
            "why is the sky breathing?",
            "C:\\WINDOWS\\system32\\under_world.exe",
            "404: escape route not found — RUN LEFT",
            "your boat is drifting toward the rig",
            "never mine behind Kira_99's house",
            "do not open the basement trapdoor",
            "150,000 volts and hungry",
            "the ball changed its shape again",
            "steve? no. look closer.",
            "something splashed under the boat",
            "do not dig deeper than y = 16",
            "error buffer: 01:30 remaining",
            "the desktop icons are falling",
            "http://the-MinECRaT-fREe-downladn.com/",
            "no one else is on this server",
            "it wears Misha's skin now",
            "check the void shrine before dusk",
            "don't fall below the sky islands",
            "your lighter was taken for a reason",
            "eight seconds to break bedrock",
            "stand at 0, y, 0 for thirty seconds",
            "freedom towers go up two hundred blocks",
            "jump off the pipes before he counts to one",
            "drown in the wind ocean to hear the music",
            "BETA_AI_TEST_01_VOID_UNDERINTERNET_404",
            "the void project escaped in 2000",
            "don't hit the censored figure",
            "you were never supposed to fall beneath the code",
            "delete this brick world while you still can",
            "that cow is breathing backwards",
            "don't climb down the endless ladder",
            "the darkness in voidcraft only bends for torches",
            "jump into the ball pit — no, wait, it's moving",
            "the levers decide who leaves the house",
            "be quiet — he only has ears",
            "the_builder_pro2 was a player too"
    };

    private static final String[] SCENE_LABELS = {
            "THE PLAINS // LIVING PYLON",
            "THE WIND OCEAN // TURBINE STALKER",
            "THE XP & BROWSER // THE ___.COM",
            "THE FUN WORLD & MAZE // SMILE",
            "THE TIME // ENDLESS CLOCKS",
            "THE ERROR // THE TRUTH & BALL",
            "OVERWORLD NIGHT // HANDS & FRIEND",
            "SKY CITY // ALPHA SKYSCRAPERS & HUMANS",
            "OLD CITY // WOOL CARPET & SANDWORM",
            "UNDER VOID // CHECKERBOARD HALL",
            "THE FREEDOM // MONOLITH HORIZON",
            "THE PIPES DREAMS // PIPE_MASTER_200",
            "THE HALL // CLASSICAL ARCHES",
            "BETA_AI_TEST_01 // THE OLDER MODELS",
            "THE VOID // SUB-CODE CHECKERBOARD",
            "THE OTHER BRICK WORLD // LOVER_GAMES_1337",
            "INFINITE CAVES // SPIDERS & HANDS",
            "VOIDCRAFT // VOID PLAYER & TORCHES",
            "THE PLAYGROUND // THE JOY & BALL POOL",
            "THE HOUSE // THE_BUILDER_PRO2 & LAMPS",
            "THE OFFICE? // WORKER LISTENS"
    };

    private static final Random SCENE_RNG = new Random();
    private static int lastSceneIndex = -1;
    private static int lastSplashIndex = -1;

    private int sceneIndex;
    private int splashIndex;

    public UnderWorldTitleScreen() {
        super(false);
        this.sceneIndex = pickNextDifferent(SCENE_LABELS.length, lastSceneIndex);
        lastSceneIndex = this.sceneIndex;
        this.splashIndex = pickNextDifferent(HORROR_SPLASHES.length, lastSplashIndex);
        lastSplashIndex = this.splashIndex;
    }

    private static int pickNextDifferent(int count, int last) {
        if (count <= 1) return 0;
        int pick = SCENE_RNG.nextInt(count);
        if (pick == last) {
            pick = (pick + 1 + SCENE_RNG.nextInt(count - 1)) % count;
        }
        return pick;
    }

    @Override
    protected void init() {
        super.init();
        // Corner Wiki button (top-right corner) + small BG cycle button right next to it
        int wikiW = 58;
        int bgW = 34;
        int topY = 8;
        int rightX = this.width - wikiW - 8;

        this.addRenderableWidget(Button.builder(Component.translatable("wiki.under_world.button"),
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new UnderWorldWikiScreen(this));
                    }
                }).bounds(rightX, topY, wikiW, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("under_world.scares.button"),
                btn -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new ScarePanelScreen(this));
                    }
                }).bounds(rightX, topY + 22, wikiW, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("BG ↻"),
                btn -> {
                    this.sceneIndex = (this.sceneIndex + 1) % SCENE_LABELS.length;
                    lastSceneIndex = this.sceneIndex;
                    this.splashIndex = pickNextDifferent(HORROR_SPLASHES.length, this.splashIndex);
                    lastSplashIndex = this.splashIndex;
                }).bounds(rightX - bgW - 4, topY, bgW, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long ms = Util.getMillis();
        float timeSec = ms / 1000.0F;

        renderAnimatedModScene(g, ms, timeSec, this.sceneIndex);

        // Subtle CRT horizontal scanlines + occasional analog glitch band
        for (int y = 0; y < this.height; y += 3) {
            g.fill(0, y, this.width, y + 1, 0x26000000);
        }
        if ((ms % 4200L) < 130L) {
            int glitchY = (int) ((ms * 17L) % Math.max(1, this.height - 20));
            g.fill(0, glitchY, this.width, glitchY + 3, 0x40FF2640);
            g.fill(0, glitchY + 4, this.width, glitchY + 5, 0x3036CCFF);
        }

        // Custom analog UNDER WORLD logo banner with faint horizontal glitch jitter
        int logoW = Math.min(320, Math.max(180, this.width - 40));
        int logoH = (logoW * 64) / 424;
        int jitterX = ((ms % 3100L) < 90L) ? ((ms % 2 == 0) ? 2 : -2) : 0;
        int logoX = (this.width - logoW) / 2 + jitterX;
        int logoY = 24;

        RenderSystem.enableBlend();
        g.blit(UNDER_WORLD_LOGO, logoX, logoY, logoW, logoH, 0.0F, 0.0F, 424, 64, 424, 64);
        RenderSystem.disableBlend();

        // Cryptic splash line centered below UNDER WORLD logo
        String splash = HORROR_SPLASHES[this.splashIndex];
        g.drawCenteredString(this.font, splash, this.width / 2, logoY + logoH + 6, 0xFFE63946);

        // Dark CRT framing behind active widgets + render every vanilla/Forge/mod button cleanly!
        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget w && w.visible) {
                int borderColor = w.isHoveredOrFocused() ? 0xFFE63946 : 0x883A4458;
                g.fill(w.getX() - 2, w.getY() - 2, w.getX() + w.getWidth() + 2, w.getY() + w.getHeight() + 2, 0x9906080C);
                g.fill(w.getX() - 2, w.getY() - 2, w.getX() - 1, w.getY() + w.getHeight() + 2, borderColor);
                g.fill(w.getX() + w.getWidth() + 1, w.getY() - 2, w.getX() + w.getWidth() + 2, w.getY() + w.getHeight() + 2, borderColor);
            }
        }
        for (GuiEventListener child : this.children()) {
            if (child instanceof Renderable renderable) {
                renderable.render(g, mouseX, mouseY, partialTick);
            }
        }

        // Clean analog footer strings showing active scene
        g.drawString(this.font, "Under World v2.18.2 // " + SCENE_LABELS[this.sceneIndex], 8, this.height - 14, 0xFF98A6B8);
        String copy = "Minecraft 1.20.1 (Do not look away)";
        int cw = this.font.width(copy);
        g.drawString(this.font, copy, this.width - cw - 8, this.height - 14, 0xFF7A8494);
    }

    private void renderAnimatedModScene(GuiGraphics g, long ms, float timeSec, int scene) {
        int horizonY = (int) (this.height * 0.72F);
        switch (scene) {
            case 0 -> renderPlainsPylonScene(g, ms, timeSec, horizonY);
            case 1 -> renderWindOceanScene(g, ms, timeSec, horizonY);
            case 2 -> renderXpBrowserScene(g, ms, timeSec, horizonY);
            case 3 -> renderFunMazeScene(g, ms, timeSec, horizonY);
            case 4 -> renderTimeClocksScene(g, ms, timeSec, horizonY);
            case 5 -> renderErrorTruthScene(g, ms, timeSec, horizonY);
            case 6 -> renderNightCaveScene(g, ms, timeSec, horizonY);
            case 7 -> renderSkyCityScene(g, ms, timeSec, horizonY);
            case 8 -> renderOldCityScene(g, ms, timeSec, horizonY);
            case 9 -> renderUnderVoidScene(g, ms, timeSec, horizonY);
            case 10 -> renderFreedomScene(g, ms, timeSec, horizonY);
            case 11 -> renderPipesDreamsScene(g, ms, timeSec, horizonY);
            case 12 -> renderHallScene(g, ms, timeSec, horizonY);
            case 13 -> renderBetaAiScene(g, ms, timeSec, horizonY);
            case 14 -> renderTheVoidScene(g, ms, timeSec, horizonY);
            case 15 -> renderBrickWorldScene(g, ms, timeSec, horizonY);
            case 16 -> renderInfiniteCavesScene(g, ms, timeSec, horizonY);
            case 17 -> renderVoidcraftScene(g, ms, timeSec, horizonY);
            case 18 -> renderTheHouseScene(g, ms, timeSec, horizonY);
            case 19 -> renderTheOfficeScene(g, ms, timeSec, horizonY);
            case 20 -> renderPlaygroundScene(g, ms, timeSec, horizonY);
            default -> renderPlaygroundScene(g, ms, timeSec, horizonY);
        }
    }

    private void renderPlainsPylonScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, this.height, 0xFF06090D, 0xFF141B22);
        g.fillGradient(0, horizonY - 36, this.width, horizonY + 12, 0x00141B22, 0x552B151A);
        for (int x = 0; x < this.width; x += 4) {
            float ridge = Mth.sin(x * 0.015F) * 9.0F + Mth.cos(x * 0.032F) * 5.0F;
            g.fill(x, (int) (horizonY + ridge), x + 4, this.height, 0xFF070A0D);
        }
        // Winding plains road vanishing toward center
        for (int y = horizonY + 4; y < this.height; y += 3) {
            float t = (float) (y - horizonY) / Math.max(1, this.height - horizonY);
            int halfW = Math.max(2, Math.round(4 + t * 55));
            int cx = this.width / 2 + Math.round(Mth.sin(t * 4.0F) * 18.0F);
            g.fill(cx - halfW, y, cx + halfW, y + 3, 0xFF1A1610);
        }
        // Giant Living Pylon walking with arcing sparks
        int stride = Math.round(Mth.sin(timeSec * 1.6F) * 6.0F);
        int pylonX = Math.max(54, this.width / 7);
        drawPylonSilhouette(g, pylonX, horizonY + 14, (ms / 450L) % 2L == 0L, stride);
        if ((ms / 180L) % 5L == 0L) {
            g.fill(pylonX - 24, horizonY - 46, pylonX + 24, horizonY - 45, 0xAA66E0FF);
        }
        // Glowing green/dark portal turf patch
        int px = this.width / 2 - 22;
        g.fill(px, horizonY + 18, px + 44, horizonY + 24, 0x8815422B);
        drawTurbineSilhouette(g, Math.min(this.width - 52, (this.width * 7) / 8), horizonY + 10, timeSec, false);
    }

    private void renderWindOceanScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, horizonY, 0xFF0B1117, 0xFF283744);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF0E1D29, 0xFF04090F);
        // Moving ocean waves
        for (int y = horizonY; y < this.height; y += 8) {
            int shift = Math.round(Mth.sin(timeSec * 1.4F + y * 0.1F) * 18.0F);
            for (int x = -20; x < this.width; x += 48) {
                g.fill(x + shift, y, x + shift + 28, y + 2, 0x336C96B0);
            }
        }
        // Offshore Oil Rig silhouette on left with flaming flare stack
        int rigX = Math.max(66, this.width / 6);
        int rigBase = horizonY + 18;
        g.fill(rigX - 30, rigBase - 24, rigX + 30, rigBase - 18, 0xFF14181F);
        g.fill(rigX - 24, rigBase - 18, rigX - 18, rigBase + 28, 0xFF101318);
        g.fill(rigX + 18, rigBase - 18, rigX + 24, rigBase + 28, 0xFF101318);
        g.fill(rigX - 22, rigBase - 58, rigX - 18, rigBase - 24, 0xFF181D26);
        int flameH = 4 + (int) ((ms / 110L) % 5L);
        g.fill(rigX - 23, rigBase - 58 - flameH, rigX - 17, rigBase - 58, 0xFFFF6E24);
        // Oil Rig Portal glow on deck
        g.fill(rigX - 6, rigBase - 26, rigX + 6, rigBase - 24, 0xCC33E0FF);
        // Wind Turbine Stalker awakening on right
        drawTurbineSilhouette(g, Math.min(this.width - 66, (this.width * 5) / 6), horizonY + 20, timeSec * 1.35F, true);
        // Drifting Oak Boat silhouette in middle-bottom
        int bx = this.width / 2 + Math.round(Mth.sin(timeSec * 0.8F) * 20.0F);
        int by = horizonY + 32 + Math.round(Mth.cos(timeSec * 2.1F) * 2.0F);
        g.fill(bx - 16, by, bx + 16, by + 5, 0xFF2B1D12);
        g.fill(bx - 11, by + 5, bx + 11, by + 7, 0xFF1C120B);
    }

    private void renderXpBrowserScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Windows XP Bliss sky & green hill
        g.fillGradient(0, 0, this.width, horizonY, 0xFF1A57A8, 0xFF66A8F0);
        // Drifting clouds
        for (int i = 0; i < 4; i++) {
            int cx = Math.floorMod((int) (timeSec * 12 + i * 130), this.width + 80) - 40;
            int cy = 44 + i * 18;
            g.fill(cx - 24, cy, cx + 24, cy + 10, 0x55FFFFFF);
            g.fill(cx - 14, cy - 5, cx + 14, cy + 5, 0x66FFFFFF);
        }
        // Green XP bliss hill
        for (int x = 0; x < this.width; x += 4) {
            float curve = Mth.sin(x * 0.008F) * 24.0F;
            int hy = (int) (horizonY - 12 + curve);
            g.fill(x, hy, x + 4, this.height - 18, 0xFF256E22);
        }
        // Windows XP Blue Taskbar & Green Start
        g.fill(0, this.height - 18, this.width, this.height, 0xFF1942A8);
        g.fill(0, this.height - 18, 52, this.height, 0xFF2FA134);
        // Falling/corrupted black desktop icons on left
        for (int i = 0; i < 3; i++) {
            int ix = 22 + i * 32;
            int iy = (int) ((58 + i * 36 + (ms / 35L) % 60));
            g.fill(ix, iy, ix + 14, iy + 14, 0xAA0C0D12);
            g.fill(ix + 2, iy + 2, ix + 12, iy + 6, 0xAAFF3344);
        }
        // Corrupted Browser window + The ___.com claw silhouette on right
        int wx = Math.max(this.width / 2 + 24, this.width - 170);
        int wy = Math.max(46, horizonY - 96);
        g.fill(wx, wy, wx + 140, wy + 92, 0xCC12141A);
        g.fill(wx, wy, wx + 140, wy + 14, 0xFF2C3444);
        g.fill(wx + 6, wy + 4, wx + 115, wy + 10, 0xFF0A0D12); // address bar
        // Green DOWNLOAD button + crimson eyes inside browser frame
        g.fill(wx + 24, wy + 58, wx + 116, wy + 76, ((ms / 350L) % 2L == 0L) ? 0xFF33B844 : 0xFFCC2233);
        g.fill(wx + 48, wy + 30, wx + 56, wy + 34, 0xFFFF2233);
        g.fill(wx + 84, wy + 30, wx + 92, wy + 34, 0xFFFF2233);
        g.fill(wx + 50, wy + 40, wx + 90, wy + 47, 0xFFFFEEEE);
    }

    private void renderFunMazeScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Bright neon-green meadow darkening toward crimson Maze doorway
        g.fillGradient(0, 0, this.width, horizonY, 0xFF143D72, 0xFF2A1822);
        for (int x = 0; x < this.width; x += 4) {
            float h = Mth.sin(x * 0.02F) * 14.0F;
            g.fill(x, (int) (horizonY + h), x + 4, this.height, 0xFF2F8C1F);
        }
        // Eyes of Fun tall daisies on left
        for (int i = 0; i < 3; i++) {
            int fx = 40 + i * 38;
            int fy = horizonY + 12;
            g.fill(fx - 2, fy - 48, fx + 2, fy, 0xFF256E1A);
            g.fill(fx - 10, fy - 64, fx + 10, fy - 46, 0xFFE6C83A);
            g.fill(fx - 5, fy - 58, fx - 2, fy - 54, 0xFF09090B);
            g.fill(fx + 2, fy - 58, fx + 5, fy - 54, 0xFF09090B);
        }
        // Red brick Maze wall & Smile glowing face on right
        int mx = this.width - 130;
        g.fill(mx, 44, this.width - 14, this.height - 18, 0xAA5A1818);
        g.fill(mx + 26, 68, mx + 92, this.height - 18, 0xFF040406);
        float bob = Mth.sin(timeSec * 3.0F) * 3.0F;
        int sx = mx + 59;
        int sy = (int) (106 + bob);
        g.fill(sx - 14, sy - 10, sx - 6, sy - 2, 0xFFFFEEEE);
        g.fill(sx + 6, sy - 10, sx + 14, sy - 2, 0xFFFFEEEE);
        g.fill(sx - 18, sy + 8, sx + 18, sy + 14, 0xFFFF3344);
    }

    private void renderTimeClocksScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, this.height, 0xFF1A1426, 0xFF3A2918);
        // Floating clock platforms in the sky
        int[] dx = {this.width / 5, this.width / 2, (this.width * 4) / 5};
        int[] dy = {horizonY - 30, horizonY + 14, horizonY - 48};
        for (int i = 0; i < 3; i++) {
            float floatY = Mth.sin(timeSec * 1.1F + i * 2.0F) * 5.0F;
            int cy = Math.round(dy[i] + floatY);
            g.fill(dx[i] - 34, cy - 6, dx[i] + 34, cy + 6, 0xFF6B5326);
            g.fill(dx[i] - 28, cy - 4, dx[i] + 28, cy + 4, 0xFFD9C69C);
            // Rotating clock hands
            float ang = timeSec * (i % 2 == 0 ? 1.5F : -2.2F);
            int hx = dx[i] + Math.round(Mth.cos(ang) * 16);
            int hy = cy - 16 + Math.round(Mth.sin(ang) * 16);
            g.fill(dx[i] - 10, cy - 26, dx[i] + 10, cy - 6, 0xAAE8D8B0);
            g.fill(hx - 2, hy - 2, hx + 2, hy + 2, 0xFF14100C);
        }
        // Clock entity tall silhouette on center disc
        int cx = this.width / 2;
        int base = horizonY + 10;
        g.fill(cx - 3, base - 76, cx + 3, base, 0xFF0A090C);
        g.fill(cx - 14, base - 98, cx + 14, base - 70, 0xFFC8B070);
        g.fill(cx - 10, base - 94, cx + 10, base - 74, 0xFF121014);
        if ((ms / 500L) % 2L == 0L) {
            g.fill(cx - 1, base - 90, cx + 1, base - 78, 0xFFFF3344);
        }
    }

    private void renderErrorTruthScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Error Wastes neon glitch sky + dark terrain
        g.fillGradient(0, 0, this.width, horizonY, 0xFF12081E, 0xFF241630);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF09040E, 0xFF050208);
        // Scattered Error glitch blocks
        for (int i = 0; i < 12; i++) {
            int gx = (i * 73 + (int) (ms / 90L)) % Math.max(1, this.width);
            int gy = 40 + ((i * 53) % Math.max(1, horizonY - 40));
            int col = (i % 3 == 0) ? 0x66FF00FF : (i % 3 == 1 ? 0x66FFFF00 : 0x6600FFFF);
            g.fill(gx, gy, gx + 14, gy + 14, col);
        }
        // Colossal 'the truth' towering silhouette in background
        int tx = this.width / 2;
        g.fill(tx - 68, 22, tx + 68, this.height - 20, 0xAA030305);
        g.fill(tx - 38, 66, tx - 14, 80, 0xFFFFFFFF);
        g.fill(tx + 14, 66, tx + 38, 80, 0xFFFFFFFF);
        // Morphing The Ball floating on left
        int bx = Math.max(60, this.width / 6);
        int by = horizonY - 38 + Math.round(Mth.sin(timeSec * 2.0F) * 8.0F);
        int morph = 14 + Math.round(Mth.cos(timeSec * 3.1F) * 6.0F);
        g.fill(bx - morph, by - 16, bx + morph, by + 16, 0xFF040407);
        g.fill(bx - morph - 1, by - 17, bx + morph + 1, by - 16, 0xAA9B4DFF);
    }

    private void renderNightCaveScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, horizonY, 0xFF030408, 0xFF0B0E18);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF050608, 0xFF020204);
        // Giant The Sky towering in misty backdrop
        int sx = this.width - 96;
        g.fill(sx - 28, 12, sx + 28, horizonY + 12, 0x660B0D14);
        // Tree? crooked silhouette on left
        int tx = 58;
        g.fill(tx - 4, horizonY - 64, tx + 4, horizonY + 16, 0xFF12100C);
        g.fill(tx - 24, horizonY - 82, tx + 24, horizonY - 56, 0xFF0A140B);
        if ((ms / 500L) % 3L == 0L) {
            g.fill(tx - 3, horizonY - 68, tx - 1, horizonY - 66, 0xFFFF2233);
            g.fill(tx + 1, horizonY - 68, tx + 3, horizonY - 66, 0xFFFF2233);
        }
        // friend peeking from window frame on right
        int fx = this.width - 70;
        g.fill(fx - 12, horizonY - 32, fx + 12, horizonY - 6, 0xFF1B2430);
        g.fill(fx - 4, horizonY - 26, fx + 4, horizonY - 18, 0xFF2B6F99);
        // Multi-jointed Hands reaching up from bottom cave
        int reach = Math.round(Mth.sin(timeSec * 2.5F) * 8.0F);
        int hx = this.width / 2 - 160;
        if (hx > 90) {
            g.fill(hx, this.height - 54 - reach, hx + 5, this.height, 0xFF08080A);
            g.fill(hx + 16, this.height - 62 + reach, hx + 21, this.height, 0xFF08080A);
        }
    }

    private static void drawPylonSilhouette(GuiGraphics g, int cx, int baseY, boolean blinkRed, int stride) {
        int col = 0xFF101319;
        g.fill(cx - 10 - stride, baseY - 24, cx - 5 - stride, baseY, col);
        g.fill(cx + 5 + stride, baseY - 24, cx + 10 + stride, baseY, col);
        g.fill(cx - 3, baseY - 90, cx + 3, baseY - 20, col);
        g.fill(cx - 24, baseY - 62, cx + 24, baseY - 58, col);
        g.fill(cx - 18, baseY - 78, cx + 18, baseY - 74, col);
        g.fill(cx - 23, baseY - 58, cx - 21, baseY - 40, 0xAA0C0D12);
        g.fill(cx + 21, baseY - 58, cx + 23, baseY - 43, 0xAA0C0D12);
        if (blinkRed) {
            g.fill(cx - 1, baseY - 95, cx + 2, baseY - 91, 0xFFFF2438);
            g.fill(cx - 19, baseY - 81, cx - 16, baseY - 78, 0xFFFF2438);
            g.fill(cx + 16, baseY - 81, cx + 19, baseY - 78, 0xFFFF2438);
        }
    }

    private static void drawTurbineSilhouette(GuiGraphics g, int cx, int baseY, float timeSec, boolean crimsonEye) {
        int col = 0xFF141922;
        int hubY = baseY - 82;
        g.fill(cx - 2, hubY, cx + 2, baseY, col);
        g.fill(cx - 4, hubY - 4, cx + 4, hubY + 4, col);
        for (int b = 0; b < 3; b++) {
            float angle = timeSec * 1.2F + b * (Mth.TWO_PI / 3.0F);
            for (int r = 4; r <= 36; r += 2) {
                int bx = cx + Math.round(Mth.cos(angle) * r);
                int by = hubY + Math.round(Mth.sin(angle) * r);
                g.fill(bx - 1, by - 1, bx + 1, by + 1, col);
            }
        }
        if (crimsonEye) {
            g.fill(cx - 2, hubY - 2, cx + 2, hubY + 2, 0xFFFF2438);
        } else if (((int) (timeSec * 2.0F)) % 2 == 0) {
            g.fill(cx - 1, hubY - 6, cx + 1, hubY - 4, 0xFFFF2438);
        }
    }

    private void renderSkyCityScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Alpha bright blue open sky gradient
        g.fillGradient(0, 0, this.width, this.height, 0xFF5FA6F5, 0xFFAEE0FF);
        // Floating Alpha islands with stone skyscrapers and glass grids
        int[] islandX = {this.width / 5, this.width / 2, (this.width * 4) / 5};
        int[] islandY = {horizonY - 10, horizonY + 18, horizonY - 28};
        int[] islandW = {76, 112, 82};
        for (int i = 0; i < 3; i++) {
            int bob = Math.round(Mth.sin(timeSec * 0.9F + i * 1.6F) * 3.0F);
            int ix = islandX[i];
            int iy = islandY[i] + bob;
            int iw = islandW[i];
            // Tapered stone island underside
            g.fill(ix - iw / 2, iy, ix + iw / 2, iy + 5, 0xFF39C932);
            g.fill(ix - iw / 2, iy + 5, ix + iw / 2, iy + 12, 0xFF6B4C32);
            g.fill(ix - iw / 3, iy + 12, ix + iw / 3, iy + 22, 0xFF686D75);
            g.fill(ix - iw / 5, iy + 22, ix + iw / 5, iy + 32, 0xFF535860);
            // Stone brick skyscrapers + glass rows
            int bW = (i == 1) ? 32 : 24;
            int bH = (i == 1) ? 94 : (i == 0 ? 72 : 84);
            int bx = ix - bW / 2 - (i == 1 ? 18 : 0);
            g.fill(bx, iy - bH, bx + bW, iy, 0xFF7D828A);
            for (int wy = iy - bH + 6; wy < iy - 8; wy += 10) {
                g.fill(bx + 3, wy, bx + bW - 3, wy + 5, 0xFFBCE6FF);
            }
            if (i == 1) {
                int bx2 = ix + 14;
                g.fill(bx2, iy - 68, bx2 + 24, iy, 0xFF6C7179);
                for (int wy = iy - 62; wy < iy - 8; wy += 10) {
                    g.fill(bx2 + 3, wy, bx2 + 21, wy + 5, 0xFFBCE6FF);
                }
            }
        }
        // Wandering Humans silhouettes with twitching limbs
        for (int h = 0; h < 2; h++) {
            int hx = this.width / 2 + (h == 0 ? -36 : 38) + Math.round(Mth.sin(timeSec + h * 2.0F) * 8.0F);
            int hy = horizonY + 18;
            int twitch = ((ms / 180L + h) % 6L == 0L) ? 4 : 0;
            g.fill(hx - 2, hy - 14, hx + 2, hy - 4, 0xFF2882A4); // Steve shirt
            g.fill(hx - 2, hy - 4, hx + 2, hy, 0xFF2F3268); // jeans
            g.fill(hx - 2 + twitch / 2, hy - 19, hx + 2 + twitch / 2, hy - 14, 0xFFC5936F); // head
            g.fill(hx - 4, hy - 14 - twitch, hx - 2, hy - 6 - twitch, 0xFFC5936F);
        }
    }

    private void renderOldCityScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Pastel toy-carpet wool city sky and vivid wool play-mat terrain
        g.fillGradient(0, 0, this.width, horizonY, 0xFFB8CDE0, 0xFFE3ECF2);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF7AD42D, 0xFF53A821);
        // Perspective wool road + dashed white wool markings + roundabout
        for (int y = horizonY; y < this.height; y += 3) {
            float t = (float) (y - horizonY) / Math.max(1, this.height - horizonY);
            int rw = Math.round(16 + t * 88);
            int cx = this.width / 2;
            g.fill(cx - rw, y, cx + rw, y + 3, 0xFF474C52);
            if (((y / 8) & 1) == 0) {
                g.fill(cx - 2, y, cx + 2, y + 3, 0xFFF2F2F2);
            }
        }
        // Wool houses (red firehouse + white/red hospital + blue station)
        int h1x = Math.max(40, this.width / 5);
        g.fill(h1x - 22, horizonY - 30, h1x + 22, horizonY + 4, 0xFFC82828);
        g.fill(h1x - 25, horizonY - 40, h1x + 25, horizonY - 30, 0xFFE67824);
        g.fill(h1x - 14, horizonY - 20, h1x - 6, horizonY - 12, 0xFF59C2D8);

        int h2x = Math.min(this.width - 42, (this.width * 4) / 5);
        g.fill(h2x - 24, horizonY - 34, h2x + 24, horizonY + 4, 0xFFF2F4F7);
        g.fill(h2x - 26, horizonY - 44, h2x + 26, horizonY - 34, 0xFF55A8E0);
        g.fill(h2x - 2, horizonY - 26, h2x + 2, horizonY - 14, 0xFFD62424);
        g.fill(h2x - 6, horizonY - 22, h2x + 6, horizonY - 18, 0xFFD62424);

        // Erupting Wool Sandworm from center carpet
        float surge = Math.max(0.0F, Mth.sin(timeSec * 1.8F));
        int wy = horizonY + 18 - Math.round(surge * 54.0F);
        int wx = this.width / 2;
        if (wy < horizonY + 14) {
            g.fill(wx - 11, wy, wx + 11, horizonY + 16, 0xFFD7D2C8);
            g.fill(wx - 8, wy - 6, wx + 8, wy + 2, 0xFF281214);
            g.fill(wx - 6, wy - 4, wx - 3, wy - 1, 0xFFFFFFFF);
            g.fill(wx + 3, wy - 4, wx + 6, wy - 1, 0xFFFFFFFF);
        }
    }

    private void renderUnderVoidScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Dense misty grey corridor with 2x2 checkerboard ceiling and foggy pillars
        g.fillGradient(0, 0, this.width, this.height, 0xFFA2A7B0, 0xFFC5C9D0);
        // Perspective checkerboard ceiling
        int ceilBot = (int) (this.height * 0.34F);
        for (int y = 0; y < ceilBot; y += 6) {
            int row = y / 6;
            for (int x = 0; x < this.width; x += 18) {
                boolean dark = (((x / 18) + row) & 1) == 0;
                g.fill(x, y, x + 18, y + 6, dark ? 0x55363940 : 0x55EAEDF2);
            }
        }
        // Foggy concrete floor
        g.fillGradient(0, horizonY - 10, this.width, this.height, 0xFF8C9098, 0xFF666A72);
        // Repeating mist pillars
        for (int i = 0; i < 6; i++) {
            int px = (i * this.width) / 5 + 16;
            int pw = (i % 2 == 0) ? 18 : 10;
            g.fill(px - pw / 2, ceilBot - 12, px + pw / 2, horizonY + 10, i % 2 == 0 ? 0xAA787D86 : 0x66989CA4);
        }
        // Luminous white cross at world center
        int cx = this.width / 2;
        int cy = horizonY - 22;
        g.fill(cx - 2, cy - 28, cx + 2, horizonY + 6, 0xEEFFFFFF);
        g.fill(cx - 14, cy - 16, cx + 14, cy - 12, 0xEEFFFFFF);
        // Flickering mod entity silhouettes appearing & vanishing in fog
        if (((ms / 240L) % 3L) != 0L) {
            int ex = (int) ((ms / 7L) % Math.max(1, this.width - 80)) + 40;
            g.fill(ex - 6, horizonY - 40, ex + 6, horizonY + 4, 0x5508090C);
            g.fill(ex - 3, horizonY - 35, ex - 1, horizonY - 33, 0xAAFFFFFF);
            g.fill(ex + 1, horizonY - 35, ex + 3, horizonY - 33, 0xAAFFFFFF);
        }
    }

    private void renderFreedomScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Bleached white-grey mist horizon with massive varied monolith pillars
        g.fillGradient(0, 0, this.width, horizonY, 0xFFD9DFE6, 0xFFE9EDF2);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFFB8BDC4, 0xFF9EA4AC);
        // Randomized grey & white monolith towers (varying widths & heights)
        int[] tx = {24, 68, 128, 185, 248, 316, 386, 442};
        int[] tw = {18, 42, 12, 54, 24, 38, 14, 46};
        int[] th = {96, 154, 64, 184, 118, 168, 82, 142};
        for (int i = 0; i < tx.length; i++) {
            int scaledX = (tx[i] * this.width) / 480;
            int col = (i % 3 == 0) ? 0xFFDFE3E8 : (i % 3 == 1 ? 0xFFA5AAB2 : 0xFF838890);
            g.fill(scaledX, Math.max(12, horizonY - th[i]), scaledX + tw[i], horizonY + 12, col);
        }
        // Mobile The Sky silhouette striding slowly across the towers
        int skyX = this.width / 2 + Math.round(Mth.sin(timeSec * 0.45F) * 65.0F);
        g.fill(skyX - 18, 18, skyX + 18, horizonY + 14, 0xAA101218);
        g.fill(skyX - 10, 48, skyX - 4, 52, 0x44FFFFFF);
        g.fill(skyX + 4, 48, skyX + 10, 52, 0x44FFFFFF);
    }

    private void renderPipesDreamsScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fill(0, 0, this.width, this.height, 0xFF040407);
        int[] pipeColors = {0xFFD8242C, 0xFF20BC48, 0xFFE6C820, 0xFFE8EEF5, 0xFF2872EA};
        for (int i = 0; i < 6; i++) {
            int py = 36 + i * ((this.height - 56) / 6);
            int shift = Math.round(Mth.sin(timeSec * 0.6F + i) * 24.0F);
            int col = pipeColors[i % pipeColors.length];
            g.fill(0, py, this.width, py + 12, col);
            g.fill(0, py + 2, this.width, py + 4, 0x44FFFFFF);
            int vx = Math.floorMod(i * 95 + shift + 40, Math.max(40, this.width - 20));
            g.fill(vx, 0, vx + 14, this.height, pipeColors[(i + 2) % pipeColors.length]);
            g.fill(vx + 3, 0, vx + 5, this.height, 0x44FFFFFF);
        }
        // pipe_master_200 silhouette reaching with his long red arm
        int pmx = this.width / 2 + 88;
        int pmy = horizonY - 24;
        g.fill(pmx - 7, pmy - 36, pmx + 7, pmy - 22, 0xFF142A18); // head
        g.fill(pmx - 4, pmy - 32, pmx - 1, pmy - 29, 0xFFFFFFFF);
        g.fill(pmx + 1, pmy - 32, pmx + 4, pmy - 29, 0xFFFFFFFF);
        g.fill(pmx - 7, pmy - 22, pmx + 7, pmy, 0xFF1E9B40);      // green body
        g.fill(pmx - 14, pmy - 20, pmx - 7, pmy + 20, 0xFFE01E28); // long red arm
        g.fill(pmx - 7, pmy, pmx - 1, pmy + 18, 0xFF2464E0);       // blue leg
        g.fill(pmx + 1, pmy, pmx + 7, pmy + 18, 0xFF8824B8);       // purple leg
    }

    private void renderHallScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, this.height, 0xFFEAF2FA, 0xFFFFFFFF);
        int cx = this.width / 2;
        // Perspective angled white vault & stepped side terraces
        for (int i = 0; i < 6; i++) {
            int inset = i * 32;
            g.fill(inset, 12 + i * 6, inset + 12, this.height - 20, 0xFFDDE5EE);
            g.fill(this.width - inset - 12, 12 + i * 6, this.width - inset, this.height - 20, 0xFFDDE5EE);
        }
        // Center vivid green lawn tapering to the infinite calm horizon
        for (int y = horizonY - 8; y < this.height; y += 2) {
            float t = (float) (y - (horizonY - 8)) / Math.max(1, this.height - (horizonY - 8));
            int half = Math.max(4, Math.round(6 + t * 92));
            g.fill(cx - half, y, cx + half, y + 2, 0xFF39C446);
            g.fill(cx - half - 18, y, cx - half, y + 2, 0xFFE6ECF2);
            g.fill(cx + half, y, cx + half + 18, y + 2, 0xFFE6ECF2);
        }
    }

    private void renderBetaAiScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // 90s CGI saturated blue sky & black floor with crisp white perspective grid
        g.fillGradient(0, 0, this.width, horizonY, 0xFF1F4CE0, 0xFF568CFF);
        g.fill(0, horizonY, this.width, this.height, 0xFF060609);
        for (int y = horizonY; y < this.height; y += 10) {
            g.fill(0, y, this.width, y + 1, 0xAAFFFFFF);
        }
        for (int x = 0; x < this.width; x += 28) {
            g.fill(x, horizonY, x + 1, this.height, 0x88FFFFFF);
        }
        // Purple CGI sphere, yellow cube, cyan arch & older model disc
        int sx = this.width / 4;
        int sy = horizonY - 46;
        g.fill(sx - 18, sy - 18, sx + 18, sy + 18, 0xFF8B2AD8);
        g.fill(sx - 10, sy - 14, sx - 2, sy - 6, 0xFFBA68FF);
        int qx = (this.width * 3) / 4;
        g.fill(qx - 14, horizonY - 42, qx + 14, horizonY - 14, 0xFFE8C820);
        // Floating white/black prototype older model
        int ox = this.width / 2 + Math.round(Mth.sin(timeSec * 1.1F) * 26.0F);
        int oy = horizonY - 38 + Math.round(Mth.cos(timeSec * 1.9F) * 6.0F);
        g.fill(ox - 13, oy - 13, ox + 13, oy + 13, 0xFF121216);
        g.fill(ox - 11, oy - 11, ox + 11, oy + 11, 0xFFF4F4F8);
        g.fill(ox - 7, oy - 2, ox + 7, oy, 0xFFE02028);
        g.fill(ox - 6, oy + 3, ox - 2, oy + 7, 0xFF20B8E8);
        g.fill(ox + 2, oy + 3, ox + 6, oy + 7, 0xFFF0C820);
        g.drawString(this.font, "BETA_AI_TEST_01_VOID_UNDERINTERNET_404", 8, 8, 0xFF7DF0FF);
    }

    private void renderTheVoidScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Pitch-black starry space above black-and-white checkerboard floor + glossy colored spheres
        g.fill(0, 0, this.width, horizonY, 0xFF020205);
        for (int i = 0; i < 60; i++) {
            int sx = ((i * 97 + 19) % Math.max(1, this.width));
            int sy = ((i * 53 + 11) % Math.max(1, horizonY - 6));
            g.fill(sx, sy, sx + 1, sy + 1, (i % 4 == 0) ? 0xFFAADDFF : 0xFFEFEFF6);
        }
        int cell = 18;
        for (int y = horizonY; y < this.height; y += cell) {
            int row = (y - horizonY) / cell;
            for (int x = 0; x < this.width; x += cell) {
                int col = x / cell;
                int c = ((row + col) & 1) == 0 ? 0xFFECEEF2 : 0xFF0A0A0E;
                g.fill(x, y, x + cell, y + cell, c);
            }
        }
        int[][] spheres = {
                {this.width / 4, horizonY - 26, 22, 0xFFD8202C},
                {this.width / 2 - 18, horizonY - 18, 16, 0xFF8C24CC},
                {this.width / 2 + 48, horizonY - 30, 24, 0xFF1AA898},
                {(this.width * 3) / 4 + 34, horizonY - 16, 15, 0xFF28B844}
        };
        for (int[] sp : spheres) {
            int r = sp[2];
            int bob = Math.round(Mth.sin(timeSec * 1.1F + sp[0]) * 3.0F);
            g.fill(sp[0] - r, sp[1] - r + bob, sp[0] + r, sp[1] + r + bob, sp[3]);
            g.fill(sp[0] - r / 2, sp[1] - r + 4 + bob, sp[0] - r / 4, sp[1] - r + 8 + bob, 0xCCFFFFFF);
        }
    }

    private void renderBrickWorldScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        // Classic 2007 Roblox daylight sky + clouds + bright green baseplate + red-roof house & pine trees
        g.fillGradient(0, 0, this.width, horizonY, 0xFF9AC8FA, 0xFFDDF0FF);
        g.fill(0, horizonY, this.width, this.height, 0xFF39C839);
        g.fill(0, horizonY + 12, this.width, horizonY + 26, 0xFF8E9094);
        // Classic beige house with red gabled roof on left
        int hx = Math.max(20, this.width / 6);
        g.fill(hx, horizonY - 46, hx + 72, horizonY + 10, 0xFFE2C9A2);
        g.fill(hx + 10, horizonY - 68, hx + 20, horizonY - 46, 0xFFE2C9A2);
        for (int r = 0; r < 24; r += 3) {
            g.fill(hx - 4 + r, horizonY - 46 - r, hx + 76 - r, horizonY - 43 - r, 0xFFC82820);
        }
        // Dark green pine trees in center
        int cx = this.width / 2;
        for (int t = -1; t <= 1; t++) {
            int tx = cx + t * 22;
            g.fill(tx - 3, horizonY - 12, tx + 3, horizonY + 2, 0xFF4C331A);
            for (int y = 0; y < 34; y += 3) {
                int hw = Math.max(2, (34 - y) / 2);
                g.fill(tx - hw, horizonY - 12 - y, tx + hw, horizonY - 9 - y, 0xFF1D4F1D);
            }
        }
        // Yellow & red brick cubes + lover_games_1337 silhouette on right
        int bx = (this.width * 3) / 4;
        g.fill(bx - 16, horizonY - 26, bx + 6, horizonY + 4, 0xFFE8C820);
        g.fill(bx + 18, horizonY - 38, bx + 42, horizonY + 6, 0xFFDF2C2C);
        int lx = this.width / 2 + 68;
        g.fill(lx - 5, horizonY - 26, lx + 5, horizonY - 16, 0xFFE8C830);
        g.fill(lx - 5, horizonY - 26, lx, horizonY - 16, 0xFF141418);
        g.fill(lx - 6, horizonY - 16, lx + 6, horizonY - 4, 0xFF707478);
        g.fill(lx - 6, horizonY - 4, lx + 6, horizonY + 8, 0xFF2858B8);
    }

    private void renderInfiniteCavesScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, this.height, 0xFF040507, 0xFF0C0F14);
        // Jagged cave ceiling and floor stalactites/pillars
        for (int x = 0; x < this.width; x += 8) {
            int topH = 26 + Math.round(Mth.sin(x * 0.045F) * 14.0F + Mth.cos(x * 0.11F) * 6.0F);
            int botY = horizonY + 18 + Math.round(Mth.cos(x * 0.038F) * 10.0F);
            g.fill(x, 0, x + 8, topH, 0xFF14181F);
            g.fill(x, botY, x + 8, this.height, 0xFF12151C);
            if (x % 40 == 0) {
                g.fill(x + 2, botY - 8, x + 6, botY - 4, 0xFF2CC8D8); // glowing diamond vein
            }
        }
        // Cave Giant Spider legs & glowing eyes on left
        int sx = Math.max(66, this.width / 5);
        int sy = horizonY + 6 + Math.round(Mth.sin(timeSec * 2.2F) * 2.0F);
        g.fill(sx - 22, sy - 6, sx + 22, sy + 8, 0xFF09090D);
        for (int l = 0; l < 4; l++) {
            int ox = 14 + l * 6;
            g.fill(sx - ox - 6, sy - 10, sx - ox, sy + 16, 0xFF0B0B10);
            g.fill(sx + ox, sy - 10, sx + ox + 6, sy + 16, 0xFF0B0B10);
        }
        g.fill(sx - 6, sy - 2, sx - 3, sy + 1, 0xFFFF2448);
        g.fill(sx + 3, sy - 2, sx + 6, sy + 1, 0xFFFF2448);
        // Old City / Infinite Caves glowing portal frame on right
        int px = Math.min(this.width - 78, (this.width * 4) / 5);
        g.fill(px - 18, horizonY - 40, px + 18, horizonY + 14, 0xFF191D26);
        g.fill(px - 12, horizonY - 34, px + 12, horizonY + 10, ((ms / 280L) % 2L == 0L) ? 0xAA3A8EFF : 0xAA265ECC);
    }

    private void renderVoidcraftScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fill(0, 0, this.width, this.height, 0xFF000000);
        // 3 starter torches casting warm pools along the dark floor corridor
        int[] torchXs = {this.width / 5, this.width / 2 - 42, this.width / 2 + 48};
        for (int i = 0; i < torchXs.length; i++) {
            int tx = torchXs[i];
            int ty = horizonY + 10;
            int flicker = ((ms / 130L + i) % 3L == 0L) ? 2 : 0;
            g.fill(tx - 24 - flicker, ty - 22, tx + 24 + flicker, ty + 22, 0x24FF9C38);
            g.fill(tx - 1, ty - 12, tx + 1, ty, 0xFF4A3018);
            g.fill(tx - 2, ty - 16 - flicker, tx + 2, ty - 12, 0xFFFFD858);
        }
        // Void Player stalking near center: Steve morphing into pure black silhouette
        boolean darkPhase = ((ms / 900L) % 2L) == 1L;
        int vx = this.width / 2 + 12;
        int vy = horizonY + 12;
        g.fill(vx - 6, vy - 38, vx + 6, vy - 26, darkPhase ? 0xFF040406 : 0xFF9C7258);
        g.fill(vx - 4, vy - 33, vx - 2, vy - 31, darkPhase ? 0xFFFFFFFF : 0xFF181828);
        g.fill(vx + 2, vy - 33, vx + 4, vy - 31, darkPhase ? 0xFFFFFFFF : 0xFF181828);
        g.fill(vx - 7, vy - 26, vx + 7, vy - 10, darkPhase ? 0xFF050507 : 0xFF1B7894);
        g.fill(vx - 7, vy - 10, vx + 7, vy + 6, darkPhase ? 0xFF030305 : 0xFF282B5E);
        // Red wake-up bed glinting dimly on the right
        int bx = Math.min(this.width - 56, (this.width * 5) / 6);
        g.fill(bx - 16, horizonY + 2, bx + 16, horizonY + 10, 0xFF9E1818);
        g.fill(bx - 16, horizonY + 2, bx - 8, horizonY + 6, 0xFFE2E4EA);
    }

    private void renderPlaygroundScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, horizonY, 0xFF96CEF8, 0xFFCAE6FF);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF2496E6, 0xFF196CB8);
        // Second-floor giant colorful plastic ball pit cut-away
        int pitX1 = 36;
        int pitX2 = this.width - 36;
        int pitY1 = horizonY - 26;
        int pitY2 = horizonY + 8;
        g.fill(pitX1 - 6, pitY1, pitX2 + 6, pitY2 + 6, 0xFFE8C828);
        int[] ballColors = {0xFFFF3A48, 0xFF2E9CFF, 0xFFFFD832, 0xFF34D65C, 0xFFFF5EC4};
        for (int i = 0; i < 38; i++) {
            int bx = pitX1 + ((i * 37) % Math.max(20, pitX2 - pitX1));
            int by = pitY1 + 4 + ((i * 19) % Math.max(8, pitY2 - pitY1 - 6));
            int bob = Math.round(Mth.sin(timeSec * 2.4F + i) * 2.0F);
            int c = ballColors[i % ballColors.length];
            g.fill(bx - 5, by - 5 + bob, bx + 5, by + 5 + bob, c);
            g.fill(bx - 3, by - 3 + bob, bx - 1, by - 1 + bob, 0xAAFFFFFF);
        }
        // The Joy colorful sphere-cluster monster bouncing in center
        int jx = this.width / 2 + Math.round(Mth.sin(timeSec * 1.4F) * 28.0F);
        int jy = pitY1 - 24 + Math.round(Math.abs(Mth.sin(timeSec * 3.1F)) * -14.0F);
        int[][] orbs = {
                {0, 0, 14, 0xFFFF4858}, {-12, -10, 9, 0xFF36A8FF}, {12, -8, 9, 0xFFFFDC3A},
                {-10, 10, 8, 0xFF3CE068}, {11, 10, 8, 0xFFFF64CC}
        };
        for (int[] o : orbs) {
            g.fill(jx + o[0] - o[2], jy + o[1] - o[2], jx + o[0] + o[2], jy + o[1] + o[2], o[3]);
        }
        g.fill(jx - 6, jy - 4, jx - 2, jy, 0xFF0A0A0F);
        g.fill(jx + 2, jy - 4, jx + 6, jy, 0xFF0A0A0F);
        g.fill(jx - 6, jy + 3, jx + 6, jy + 7, 0xFF0A0A0F);
    }

    // v2.10.0 scene: the endless dark house lit only by lamps after the lever puzzle
    private void renderTheHouseScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, this.height, 0xFF0A0806, 0xFF141010);
        // Dirt ceiling with coarse speckles
        int ceilingY = Math.max(24, this.height / 6);
        g.fill(0, 0, this.width, ceilingY, 0xFF3A2E24);
        for (int x = 0; x < this.width; x += 7) {
            for (int y = 2; y < ceilingY; y += 7) {
                int shade = ((x * 13 + y * 7) % 5 == 0) ? 0xFF4A3A2C : 0xFF2C231B;
                g.fill(x, y, x + 3, y + 3, shade);
            }
        }
        // Flower meadow floor
        for (int x = 0; x < this.width; x += 6) {
            int y = horizonY + Math.round(Mth.sin(x * 0.03F) * 3.0F);
            g.fill(x, y, x + 6, this.height, 0xFF2E4020);
        }
        for (int i = 0; i < 46; i++) {
            int fx = (i * 53) % Math.max(1, this.width);
            int fy = horizonY + 12 + ((i * 29) % Math.max(20, this.height - horizonY - 24));
            int c = (i % 3 == 0) ? 0xFFFFE14A : (i % 3 == 1 ? 0xFF4A9CFF : 0xFF6CE05A);
            g.fill(fx, fy, fx + 3, fy + 4, c);
            g.fill(fx + 1, fy + 4, fx + 2, fy + 8, 0xFF2E6A2A);
        }
        // Warm lamp pools along the corridor
        for (int i = 0; i < 4; i++) {
            int lx = 50 + i * Math.max(70, this.width / 5);
            int ly = horizonY - 46;
            int pulse = 40 + Math.round(Mth.sin(timeSec * 1.6F + i) * 10.0F);
            g.fill(lx - 6, ly - 6, lx + 6, ly + 6, 0xFFFFE9A0);
            g.fill(lx - 26 - pulse / 3, ly - 22, lx + 26 + pulse / 3, ly + 26, 0x22FFD870);
        }
        // the_builder_pro2 silhouette staring at the camera
        int bx = this.width / 2 + Math.round(Mth.sin(timeSec * 0.5F) * 10.0F);
        int by = horizonY + 26;
        g.fill(bx - 9, by - 58, bx + 9, by - 38, 0xFFE03038); // red mask
        g.fill(bx - 7, by - 56, bx - 3, by - 52, 0xFF141014);
        g.fill(bx + 3, by - 56, bx + 7, by - 52, 0xFF141014);
        g.fill(bx - 10, by - 38, bx + 10, by - 4, 0xFF26303A); // torso
        g.fill(bx - 10, by - 4, bx + 10, by + 30, 0xFF2848A0); // jeans
        for (int ant = 0; ant < 3; ant++) {
            int ay = by - 62 - ant * 6;
            g.fill(bx - 16 - ant * 4, ay, bx - 8, ay + 2, 0xFF20180F);
            g.fill(bx + 8, ay, bx + 16 + ant * 4, ay + 2, 0xFF20180F);
        }
    }

    // v2.10.0 scene: glass office block with worker's CRT head
    private void renderTheOfficeScene(GuiGraphics g, long ms, float timeSec, int horizonY) {
        g.fillGradient(0, 0, this.width, horizonY, 0xFFB6D4EC, 0xFFE4F0FA);
        g.fillGradient(0, horizonY, this.width, this.height, 0xFF8FA6BC, 0xFF6C8296);
        // Curtain glass wall with white columns
        for (int x = 0; x < this.width; x += 46) {
            g.fill(x, 0, x + 10, this.height, 0xFFF0F2F4);
            g.fill(x + 10, 0, x + 44, horizonY, 0x33FFFFFF);
        }
        for (int y = 12; y < horizonY; y += 26) {
            g.fill(0, y, this.width, y + 2, 0x66FFFFFF);
        }
        // Blue marble floor reflections
        for (int y = horizonY; y < this.height; y += 5) {
            float t = (float) (y - horizonY) / Math.max(1, this.height - horizonY);
            int w = Math.round(10 + t * 120);
            int cx = this.width / 2 + Math.round(Mth.sin(t * 3.2F) * 30.0F);
            g.fill(cx - w, y, cx + w, y + 4, 0x2238A0E0);
        }
        // Rows of identical desks and dead monitors
        for (int row = 0; row < 3; row++) {
            int dy = horizonY + 14 + row * 22;
            for (int x = 40 + row * 18; x < this.width - 40; x += 96) {
                g.fill(x, dy, x + 44, dy + 6, 0xFF8A6A46);
                g.fill(x + 12, dy - 16, x + 34, dy, 0xFF2A3E58);
                g.fill(x + 14, dy - 14, x + 32, dy - 2, 0xFF3C6EA8);
            }
        }
        // worker: black suit, CRT head, cable tail with plug
        int wx = this.width / 2 + Math.round(Mth.sin(timeSec * 0.7F) * 24.0F);
        int wy = horizonY + 34;
        g.fill(wx - 12, wy - 34, wx + 12, wy + 6, 0xFF0E0E12);
        g.fill(wx - 4, wy - 30, wx + 4, wy - 12, 0xFFE4E8EE);
        g.fill(wx - 2, wy - 26, wx + 2, wy - 12, 0xFFD23A3A);
        g.fill(wx - 12, wy + 6, wx - 2, wy + 40, 0xFF0E0E12);
        g.fill(wx + 2, wy + 6, wx + 12, wy + 40, 0xFF0E0E12);
        // CRT monitor head with flickering status glyphs
        g.fill(wx - 20, wy - 66, wx + 20, wy - 34, 0xFFE8EAEE);
        g.fill(wx - 16, wy - 62, wx + 16, wy - 38, 0xFF12203A);
        String glyph = ((ms / 700L) % 2L == 0L) ? "???" : ")))";
        g.drawString(this.font, glyph, wx - 14, wy - 56, 0xFF7CE0FF, false);
        g.fill(wx + 14, wy - 62, wx + 18, wy - 58, 0xFFE03A3A);
        g.fill(wx + 14, wy - 54, wx + 18, wy - 50, 0xFF3AE05A);
        // Cable tail dragging away
        g.fill(wx + 6, wy + 38, wx + 10, wy + 40, 0xFF0E0E12);
        g.fill(wx + 10, wy + 38, wx + 56, wy + 42, 0xFF0E0E12);
        g.fill(wx + 54, wy + 34, wx + 66, wy + 46, 0xFFC8CCD2);
    }
}
