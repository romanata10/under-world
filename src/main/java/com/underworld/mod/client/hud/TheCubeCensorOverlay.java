package com.underworld.mod.client.hud;

import com.underworld.mod.entity.TheCubeEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Projects every visible censored TheCubeEntity into screen-space rectangles and covers it
 * with opaque black (observe) or red (angry chase) censorship squares on the player's HUD,
 * regardless of viewing angle, until the grab phase lifts the censorship.
 */
public final class TheCubeCensorOverlay {
    private static final float NEAR_W = 0.08F;
    private static final List<CensorRect> ACTIVE_CENSORS = new ArrayList<>();

    private record CensorRect(int x0, int y0, int x1, int y1, boolean angry) {}

    private TheCubeCensorOverlay() {}

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        ACTIVE_CENSORS.clear();

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        float partialTick = event.getPartialTick();

        int guiW = mc.getWindow().getGuiScaledWidth();
        int guiH = mc.getWindow().getGuiScaledHeight();
        if (guiW <= 0 || guiH <= 0) {
            return;
        }

        Matrix4f mvp = new Matrix4f(event.getProjectionMatrix()).mul(event.getPoseStack().last().pose());

        AABB search = new AABB(camPos, camPos).inflate(72.0D);
        List<TheCubeEntity> cubes = mc.level.getEntitiesOfClass(TheCubeEntity.class, search,
                c -> c.isAlive() && c.isCensored());

        for (TheCubeEntity cube : cubes) {
            if (!isAnyPointVisible(mc, camPos, cube, partialTick)) {
                continue;
            }
            CensorRect rect = projectCensorRect(cube, partialTick, camPos, mvp, guiW, guiH);
            if (rect != null) {
                ACTIVE_CENSORS.add(rect);
            }
        }
    }

    private static boolean isAnyPointVisible(Minecraft mc, Vec3 camPos, TheCubeEntity cube, float partialTick) {
        double px = Mth.lerp(partialTick, cube.xOld, cube.getX());
        double py = Mth.lerp(partialTick, cube.yOld, cube.getY());
        double pz = Mth.lerp(partialTick, cube.zOld, cube.getZ());

        if (camPos.distanceToSqr(px, py + 1.1D, pz) <= 2.4D * 2.4D) {
            return true;
        }

        Vec3[] probes = new Vec3[]{
                new Vec3(px, py + 1.15D, pz),
                new Vec3(px, py + 2.05D, pz),
                new Vec3(px, py + 0.35D, pz),
                new Vec3(px + 0.45D, py + 1.25D, pz),
                new Vec3(px - 0.45D, py + 1.25D, pz),
                new Vec3(px, py + 1.25D, pz + 0.45D),
                new Vec3(px, py + 1.25D, pz - 0.45D)
        };
        for (Vec3 target : probes) {
            ClipContext ctx = new ClipContext(camPos, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player);
            if (mc.level.clip(ctx).getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    private static CensorRect projectCensorRect(TheCubeEntity cube, float partialTick, Vec3 camPos,
                                                Matrix4f mvp, int guiW, int guiH) {
        double px = Mth.lerp(partialTick, cube.xOld, cube.getX());
        double py = Mth.lerp(partialTick, cube.yOld, cube.getY());
        double pz = Mth.lerp(partialTick, cube.zOld, cube.getZ());

        // Inflate slightly so wide root antlers and outstretched arms stay 100% hidden at any angle
        double halfW = 0.85D;
        double minY = py - 0.08D;
        double maxY = py + 2.75D;

        double[] xs = {px - halfW, px + halfW};
        double[] ys = {minY, maxY};
        double[] zs = {pz - halfW, pz + halfW};

        Vector4f[] corners = new Vector4f[8];
        boolean anyInFront = false;
        int idx = 0;
        for (int ix = 0; ix < 2; ix++) {
            for (int iy = 0; iy < 2; iy++) {
                for (int iz = 0; iz < 2; iz++) {
                    Vector4f v = new Vector4f(
                            (float) (xs[ix] - camPos.x),
                            (float) (ys[iy] - camPos.y),
                            (float) (zs[iz] - camPos.z),
                            1.0F
                    );
                    mvp.transform(v);
                    corners[idx++] = v;
                    if (v.w > NEAR_W) {
                        anyInFront = true;
                    }
                }
            }
        }
        if (!anyInFront) {
            return null;
        }

        // Clip all 12 edges of the bounding box against clip.w >= NEAR_W so close-up angles never flip
        int[][] edges = {
                {0, 1}, {2, 3}, {4, 5}, {6, 7},
                {0, 2}, {1, 3}, {4, 6}, {5, 7},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        float minSX = Float.POSITIVE_INFINITY;
        float minSY = Float.POSITIVE_INFINITY;
        float maxSX = Float.NEGATIVE_INFINITY;
        float maxSY = Float.NEGATIVE_INFINITY;

        for (Vector4f v : corners) {
            if (v.w >= NEAR_W) {
                float sx = ((v.x / v.w) * 0.5F + 0.5F) * guiW;
                float sy = (0.5F - (v.y / v.w) * 0.5F) * guiH;
                if (sx < minSX) minSX = sx;
                if (sy < minSY) minSY = sy;
                if (sx > maxSX) maxSX = sx;
                if (sy > maxSY) maxSY = sy;
            }
        }

        for (int[] e : edges) {
            Vector4f a = corners[e[0]];
            Vector4f b = corners[e[1]];
            boolean aIn = a.w >= NEAR_W;
            boolean bIn = b.w >= NEAR_W;
            if (aIn != bIn) {
                float t = (NEAR_W - a.w) / (b.w - a.w);
                float cx = Mth.lerp(t, a.x, b.x);
                float cy = Mth.lerp(t, a.y, b.y);
                float sx = ((cx / NEAR_W) * 0.5F + 0.5F) * guiW;
                float sy = (0.5F - (cy / NEAR_W) * 0.5F) * guiH;
                if (sx < minSX) minSX = sx;
                if (sy < minSY) minSY = sy;
                if (sx > maxSX) maxSX = sx;
                if (sy > maxSY) maxSY = sy;
            }
        }

        if (maxSX < 0 || minSX > guiW || maxSY < 0 || minSY > guiH) {
            return null;
        }

        int pad = 6;
        int x0 = Math.max(0, (int) Math.floor(minSX) - pad);
        int y0 = Math.max(0, (int) Math.floor(minSY) - pad);
        int x1 = Math.min(guiW, (int) Math.ceil(maxSX) + pad);
        int y1 = Math.min(guiH, (int) Math.ceil(maxSY) + pad);
        if (x1 - x0 < 8 || y1 - y0 < 8) {
            return null;
        }
        return new CensorRect(x0, y0, x1, y1, cube.isAngryCensor());
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        if (ACTIVE_CENSORS.isEmpty()) {
            return;
        }
        long step = System.currentTimeMillis() / 75L;

        for (int idx = 0; idx < ACTIVE_CENSORS.size(); idx++) {
            CensorRect r = ACTIVE_CENSORS.get(idx);
            int rw = r.x1 - r.x0;
            int rh = r.y1 - r.y0;

            int coreColor = r.angry ? 0xFF8E040C : 0xFF000000;
            g.fill(r.x0, r.y0, r.x1, r.y1, coreColor);

            // Layered mosaic censorship squares across and slightly beyond the silhouette
            int cols = Mth.clamp(rw / 10, 3, 12);
            int rows = Mth.clamp(rh / 10, 4, 14);
            int cellW = Math.max(4, (rw + cols - 1) / cols);
            int cellH = Math.max(4, (rh + rows - 1) / rows);

            for (int cy = 0; cy < rows; cy++) {
                for (int cx = 0; cx < cols; cx++) {
                    long h = (step * 1103515245L + idx * 7919L + cx * 3571L + cy * 1999L) ^ 0x5DEECE66DL;
                    h ^= (h >>> 17);
                    int jx = (int) ((h & 3) - 1) * 2;
                    int jy = (int) (((h >> 2) & 3) - 1) * 2;
                    int bx0 = r.x0 + cx * cellW + jx;
                    int by0 = r.y0 + cy * cellH + jy;
                    int bx1 = Math.min(width, bx0 + cellW + 2);
                    int by1 = Math.min(height, by0 + cellH + 2);
                    bx0 = Math.max(0, bx0);
                    by0 = Math.max(0, by0);
                    if (bx1 <= bx0 || by1 <= by0) continue;

                    int pick = (int) Math.floorMod(h >> 5, 4);
                    int sqColor;
                    if (r.angry) {
                        sqColor = switch (pick) {
                            case 0 -> 0xFFE6101C;
                            case 1 -> 0xFFAD0610;
                            case 2 -> 0xFFFF2C38;
                            default -> 0xFF1A0204;
                        };
                    } else {
                        sqColor = switch (pick) {
                            case 0 -> 0xFF000000;
                            case 1 -> 0xFF0A0A0D;
                            case 2 -> 0xFF141418;
                            default -> 0xFF040406;
                        };
                    }
                    g.fill(bx0, by0, bx1, by1, sqColor);
                }
            }
        }
    }
}
