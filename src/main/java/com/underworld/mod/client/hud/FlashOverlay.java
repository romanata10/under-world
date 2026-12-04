package com.underworld.mod.client.hud;

import com.underworld.mod.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.gui.overlay.ForgeGui;

/**
 * The white-out of the "flash" effect: five seconds of a screen that is simply white, over a
 * piercing tone that only stops when the effect does.
 */
public final class FlashOverlay {
    private static int lastTickSound = -100;
    private static int soundTicks = 0;

    private FlashOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        MobEffectInstance instance = mc.player.getEffect(ModEffects.FLASH.get());
        if (instance == null) {
            soundTicks = 0;
            return;
        }
        // Full white for the whole duration, with a barely-there fade on the last few ticks so
        // the return of the world is not a hard cut.
        int remaining = instance.getDuration();
        int alpha = remaining < 8 ? (int) (255.0F * remaining / 8.0F) : 255;

        g.fill(0, 0, width, height, (alpha << 24) | 0xFFFFFF);

        // A single high, thin tone: the same sound re-triggered every 3 ticks reads as a
        // continuous piercing whine.
        int ticks = mc.player.tickCount;
        if (ticks - lastTickSound >= 3) {
            lastTickSound = ticks;
            soundTicks++;
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS,
                    1.0F, 1.95F, false);
        }
    }
}
