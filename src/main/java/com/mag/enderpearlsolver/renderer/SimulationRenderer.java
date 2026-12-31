package com.mag.enderpearlsolver.renderer;

import com.mag.enderpearlsolver.EnderPearlTools;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;

import imgui.type.ImBoolean;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.world.entity.EntityType;

public class SimulationRenderer {
    public static ImBoolean renderOutline = new ImBoolean(false);

    public static void renderSimulationSamples(PoseStack poseStack, Camera cam, RenderBuffers renderBuffers) {
        assert(EnderPearlTools.sim.samplesSize % 3 == 0);

        float[] samples = EnderPearlTools.sim.samples;

        float camX = (float) cam.getPosition().x;
        float camY = (float) cam.getPosition().y;
        float camZ = (float) cam.getPosition().z;

        float radius = EntityType.ENDER_PEARL.getHeight()/2;
        int color = 0x5BCEFA;
        int hitColor = 0xF5A9B8;

        if (EnderPearlTools.sim.samplesSize > 0) {
            MultiBufferSource.BufferSource bufferSource = renderBuffers.bufferSource();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(CustomRenderType.TRIANGLES);
            VertexConsumer outlineConsumer = renderBuffers.outlineBufferSource().getBuffer(CustomRenderType.TRIANGLES_OUTLINE);

            float r = ((color >> 16) & 0xFF)/(float)0xFF;
            float g = ((color >>  8) & 0xFF)/(float)0xFF;
            float b = ((color >>  0) & 0xFF)/(float)0xFF;

            for (int i = 0; i < EnderPearlTools.sim.samplesSize - 3; i += 3) {
                float x = samples[i];
                float y = samples[i+1];
                float z = samples[i+2];
                renderDiamond(vertexConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius, r, g, b);
                renderDiamondOutline(outlineConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius, r, g, b);
            }

            float x = samples[EnderPearlTools.sim.samplesSize-3];
            float y = samples[EnderPearlTools.sim.samplesSize-3 + 1];
            float z = samples[EnderPearlTools.sim.samplesSize-3 + 2];
            r = ((hitColor >> 16) & 0xFF)/(float)0xFF;
            g = ((hitColor >>  8) & 0xFF)/(float)0xFF;
            b = ((hitColor >>  0) & 0xFF)/(float)0xFF;
            if (EnderPearlTools.sim.pearlHitted) {
                renderDiamond(vertexConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius+0.2f, r, g, b);
                renderDiamondOutline(outlineConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius+0.2f, r, g, b);
            } else {
                renderDiamond(vertexConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius, r, g, b);
                renderDiamondOutline(outlineConsumer, poseStack.last().pose(), x - camX, y - camY, z - camZ, radius, r, g, b);
            }

            bufferSource.endBatch(CustomRenderType.TRIANGLES);
        }
    }

    private static void renderDiamond(
        VertexConsumer vertexConsumer,
        Matrix4f mat,
        float xOffset, float yOffset, float zOffset,
        float radius,
        float r, float g, float b
    ) {
        // front tl
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + 0f, zOffset + radius).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + radius, yOffset + 0f, zOffset + 0f).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + radius, zOffset + 0f).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();

        // front tl
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + 0f, zOffset + radius).color(r, g, b, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + radius, zOffset + 0f).color(r, g, b, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + -radius, yOffset + 0f, zOffset + 0f).color(r, g, b, 1f).endVertex();

        // front bl
        vertexConsumer.vertex(mat, xOffset +  0f, yOffset +  0f, zOffset + radius).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + -radius, yOffset +  0f, zOffset + 0f).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset +  0f, yOffset + -radius, zOffset + 0f).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();

        // front br
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset +  0f, zOffset + radius).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + -radius, zOffset + 0f).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + radius, yOffset +  0f, zOffset + 0f).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();

        // back tr
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + 0f, zOffset + -radius).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + radius, zOffset + 0f).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + radius, yOffset + 0f, zOffset + 0f).color(r*0.85f, g*0.85f, b*0.85f, 1f).endVertex();

        // back tl
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + 0f, zOffset + -radius).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + -radius, yOffset + 0f, zOffset + 0f).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + radius, zOffset + 0f).color(r*0.9f, g*0.9f, b*0.9f, 1f).endVertex();

        // back bl
        vertexConsumer.vertex(mat, xOffset +  0f, yOffset +  0f, zOffset + -radius).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset +  0f, yOffset + -radius, zOffset + 0f).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + -radius, yOffset +  0f, zOffset + 0f).color(r*0.95f, g*0.95f, b*0.95f, 1f).endVertex();

        // back br
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset +  0f, zOffset + -radius).color(r, g, b, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + radius, yOffset +  0f, zOffset + 0f).color(r, g, b, 1f).endVertex();
        vertexConsumer.vertex(mat, xOffset + 0f, yOffset + -radius, zOffset + 0f).color(r, g, b, 1f).endVertex();
    }

    private static void renderDiamondOutline(
        VertexConsumer vertexConsumer,
        Matrix4f mat,
        float xOffset, float yOffset, float zOffset,
        float radius,
        float r, float g, float b
    ) {
        if (renderOutline.get())
            renderDiamond(vertexConsumer, mat, xOffset, yOffset, zOffset, radius, r, g, b);
    }
}
