package com.underworld.mod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.underworld.mod.UnderWorldMod;
import com.underworld.mod.entity.TheJoyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Renders The Joy entity matching the dark-green core surrounded by overlapping
 * red, yellow, orange, blue, lime, and purple spheres.
 */
public class TheJoyRenderer extends EntityRenderer<TheJoyEntity> {
    private static final ResourceLocation WHITE_TEXTURE =
            UnderWorldMod.id("textures/entity/the_joy/white.png");

    private static final int[][] BALL_COLORS = {
            {218, 28, 36},   // Red
            {255, 224, 34},  // Yellow
            {245, 130, 30},  // Orange
            {32, 76, 232},   // Blue
            {58, 212, 54},   // Lime Green
            {142, 42, 224}   // Purple
    };

    private static final float[][] CLUSTER_OFFSETS = buildClusterOffsets();

    public TheJoyRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.72F;
    }

    private static float[][] buildClusterOffsets() {
        int count = 16;
        float[][] out = new float[count][4];
        double golden = Math.PI * (3.0D - Math.sqrt(5.0D));
        for (int i = 0; i < count; i++) {
            double y = 1.0D - (i / (double) (count - 1)) * 2.0D;
            double rad = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
            double theta = golden * i;
            double x = Math.cos(theta) * rad;
            double z = Math.sin(theta) * rad;
            float dist = 0.44F + ((i % 3) * 0.07F);
            float ballR = 0.25F + ((i % 4) * 0.032F);
            out[i] = new float[]{(float) (x * dist), (float) (y * dist), (float) (z * dist), ballR};
        }
        return out;
    }

    @Override
    public ResourceLocation getTextureLocation(TheJoyEntity entity) {
        return WHITE_TEXTURE;
    }

    @Override
    public void render(TheJoyEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float t = (entity.tickCount + partialTick) * 0.08F;

        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() * 0.5D + Math.sin(t * 1.4F) * 0.08D, 0.0D);

        VertexConsumer vc = bufferSource.getBuffer(RenderType.entitySolid(WHITE_TEXTURE));
        PoseStack.Pose last = poseStack.last();
        Matrix4f pose = last.pose();
        Matrix3f norm = last.normal();

        // Central dark green/black core
        float corePulse = 0.62F + 0.04F * Mth.sin(t * 1.8F);
        renderSphere(vc, pose, norm, packedLight, 0.0F, 0.0F, 0.0F, corePulse, 14, 42, 16, 12, 16);

        // Orbiting/embedded saturated plastic balls
        float cosRot = Mth.cos(t * 0.35F);
        float sinRot = Mth.sin(t * 0.35F);
        for (int i = 0; i < CLUSTER_OFFSETS.length; i++) {
            float[] spec = CLUSTER_OFFSETS[i];
            float rx = spec[0] * cosRot - spec[2] * sinRot;
            float rz = spec[0] * sinRot + spec[2] * cosRot;
            float ry = spec[1] + 0.05F * Mth.sin(t * 1.9F + i * 0.9F);
            float br = spec[3] * (0.94F + 0.10F * Mth.sin(t * 2.2F + i));
            int[] col = BALL_COLORS[i % BALL_COLORS.length];
            renderSphere(vc, pose, norm, packedLight, rx, ry, rz, br, col[0], col[1], col[2], 10, 14);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void renderSphere(VertexConsumer vc, Matrix4f pose, Matrix3f norm, int packedLight,
                                     float ox, float oy, float oz, float radius,
                                     int r, int g, int b, int stacks, int slices) {
        for (int i = 0; i < stacks; i++) {
            float lat0 = (float) Math.PI * (-0.5F + (float) i / stacks);
            float lat1 = (float) Math.PI * (-0.5F + (float) (i + 1) / stacks);
            float y0 = Mth.sin(lat0);
            float r0 = Mth.cos(lat0);
            float y1 = Mth.sin(lat1);
            float r1 = Mth.cos(lat1);
            float v0 = (float) i / stacks;
            float v1 = (float) (i + 1) / stacks;

            for (int j = 0; j < slices; j++) {
                float lon0 = (float) (2.0D * Math.PI * j / slices);
                float lon1 = (float) (2.0D * Math.PI * (j + 1) / slices);
                float x00 = Mth.cos(lon0) * r0;
                float z00 = Mth.sin(lon0) * r0;
                float x01 = Mth.cos(lon1) * r0;
                float z01 = Mth.sin(lon1) * r0;
                float x10 = Mth.cos(lon0) * r1;
                float z10 = Mth.sin(lon0) * r1;
                float x11 = Mth.cos(lon1) * r1;
                float z11 = Mth.sin(lon1) * r1;

                float u0 = (float) j / slices;
                float u1 = (float) (j + 1) / slices;

                emitVertex(vc, pose, norm, packedLight, ox, oy, oz, radius, x00, y0, z00, u0, v0, r, g, b);
                emitVertex(vc, pose, norm, packedLight, ox, oy, oz, radius, x10, y1, z10, u0, v1, r, g, b);
                emitVertex(vc, pose, norm, packedLight, ox, oy, oz, radius, x11, y1, z11, u1, v1, r, g, b);
                emitVertex(vc, pose, norm, packedLight, ox, oy, oz, radius, x01, y0, z01, u1, v0, r, g, b);
            }
        }
    }

    private static void emitVertex(VertexConsumer vc, Matrix4f pose, Matrix3f norm, int packedLight,
                                   float ox, float oy, float oz, float radius,
                                   float nx, float ny, float nz, float u, float v,
                                   int baseR, int baseG, int baseB) {
        float shade = 0.72F + 0.28F * Math.max(-0.2F, ny * 0.75F + nx * 0.25F);
        int cr = Mth.clamp(Math.round(baseR * shade), 0, 255);
        int cg = Mth.clamp(Math.round(baseG * shade), 0, 255);
        int cb = Mth.clamp(Math.round(baseB * shade), 0, 255);

        vc.vertex(pose, ox + nx * radius, oy + ny * radius, oz + nz * radius)
                .color(cr, cg, cb, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(norm, nx, ny, nz)
                .endVertex();
    }
}
