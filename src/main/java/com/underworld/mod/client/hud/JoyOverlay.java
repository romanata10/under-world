package com.underworld.mod.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.underworld.mod.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.joml.Matrix4f;

public final class JoyOverlay {
    private static final int TOTAL_BALLS = 280;
    private static final int SEGMENTS = 16;

    private static final int[][] PALETTE = {
            {224, 28, 38},   // Red
            {255, 224, 34},  // Yellow
            {245, 130, 30},  // Orange
            {34, 82, 236},   // Blue
            {58, 212, 54},   // Lime Green
            {146, 44, 226},  // Purple
            {255, 86, 164}   // Pink
    };

    private static int maxSeenDuration = 320;

    private JoyOverlay() {}

    public static void reset() {
        maxSeenDuration = 320;
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isCreative() || mc.player.isSpectator()) {
            maxSeenDuration = 320;
            return;
        }
        MobEffectInstance inst = mc.player.getEffect(ModEffects.JOY.get());
        if (inst == null) {
            maxSeenDuration = 320;
            return;
        }

        int rem = inst.getDuration();
        if (rem > maxSeenDuration) {
            maxSeenDuration = rem;
        }
        float progress = Mth.clamp(1.0F - (rem / (float) Math.max(20, maxSeenDuration)), 0.03F, 1.0F);
        int visibleCount = Math.min(TOTAL_BALLS, 8 + Math.round((TOTAL_BALLS - 8) * (float) Math.pow(progress, 0.85D)));

        float time = (System.currentTimeMillis() % 600000L) * 0.001F;
        float minDim = Math.min(w, h);
        Matrix4f pose = g.pose().last().pose();

        // Subtle creeping colorful wash underneath as the screen fills
        if (progress > 0.65F) {
            int bgAlpha = Math.round(((progress - 0.65F) / 0.35F) * 195.0F);
            g.fill(0, 0, w, h, (bgAlpha << 24) | 0x16041A);
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buf = tesselator.getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < visibleCount; i++) {
            float hx = halton(i + 1, 2);
            float hy = halton(i + 1, 3);

            // Start filling around edges slightly earlier, then cover the whole screen uniformly
            float swayX = Mth.sin(time * (1.2F + (i % 5) * 0.25F) + i * 1.7F) * (minDim * 0.018F);
            float swayY = Mth.cos(time * (1.1F + (i % 4) * 0.3F) + i * 2.3F) * (minDim * 0.018F);

            float cx = hx * w + swayX;
            float cy = hy * h + swayY;
            float baseRadius = minDim * (0.055F + ((i * 37) % 10) * 0.0085F);
            float growScale = Mth.lerp(progress, 0.72F, 1.32F);
            float radius = baseRadius * growScale;

            int[] c = PALETTE[i % PALETTE.length];

            // Outer dark outline shadow
            addCircle(buf, pose, cx, cy, radius * 1.07F,
                    Math.max(0, c[0] / 4), Math.max(0, c[1] / 4), Math.max(0, c[2] / 4), 245);
            // Main saturated ball body
            addCircle(buf, pose, cx, cy, radius, c[0], c[1], c[2], 255);
            // Glossy plastic highlight on upper-left
            addCircle(buf, pose, cx - radius * 0.30F, cy - radius * 0.30F, radius * 0.27F,
                    Math.min(255, c[0] + 130), Math.min(255, c[1] + 130), Math.min(255, c[2] + 130), 220);
        }

        BufferUploader.drawWithShader(buf.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void addCircle(BufferBuilder buf, Matrix4f pose, float cx, float cy, float r,
                                  int red, int green, int blue, int alpha) {
        float step = (float) (Math.PI * 2.0D / SEGMENTS);
        for (int s = 0; s < SEGMENTS; s++) {
            float a0 = s * step;
            float a1 = (s + 1) * step;
            float x0 = cx + Mth.cos(a0) * r;
            float y0 = cy + Mth.sin(a0) * r;
            float x1 = cx + Mth.cos(a1) * r;
            float y1 = cy + Mth.sin(a1) * r;

            buf.vertex(pose, cx, cy, 0.0F).color(red, green, blue, alpha).endVertex();
            buf.vertex(pose, x0, y0, 0.0F).color(red, green, blue, alpha).endVertex();
            buf.vertex(pose, x1, y1, 0.0F).color(red, green, blue, alpha).endVertex();
        }
    }

    private static float halton(int index, int base) {
        float result = 0.0F;
        float f = 1.0F / base;
        int i = index;
        while (i > 0) {
            result += f * (i % base);
            i /= base;
            f /= base;
        }
        return result;
    }
}
