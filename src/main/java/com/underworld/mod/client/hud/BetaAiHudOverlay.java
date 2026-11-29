package com.underworld.mod.client.hud;

import com.underworld.mod.registry.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Displays "BETA_AI_TEST_01_VOID_UNDERINTERNET_404" in the corner of the screen
 * whenever the player is inside the retro 90s CGI test dimension.
 */
public class BetaAiHudOverlay implements IGuiOverlay {
    private static final String LABEL = "BETA_AI_TEST_01_VOID_UNDERINTERNET_404";

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) {
            return;
        }
        if (!ModDimensions.isBetaAi(mc.level)) {
            return;
        }

        Font font = mc.font;
        int x = 8;
        int y = 8;
        int w = font.width(LABEL);
        graphics.fill(x - 4, y - 3, x + w + 4, y + font.lineHeight + 3, 0xA0000018);
        graphics.drawString(font, LABEL, x, y, 0xFF7DF0FF, true);
    }
}
