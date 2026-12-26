package com.mag.enderpearlsolver.renderer;

import org.lwjgl.opengl.GL11;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.RenderType;

public class CustomRenderType extends RenderType {
    public CustomRenderType(String string, VertexFormat vertexFormat, int i, int j, boolean bl, boolean bl2, Runnable runnable, Runnable runnable2) {
        super(string, vertexFormat, i, j, bl, bl2, runnable, runnable2);
    }

    public static final RenderType TRIANGLES = create(
            "enderpearlsolver:triangles",
            DefaultVertexFormat.POSITION_COLOR,
            GL11.GL_TRIANGLES,
            200 * 24 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(),
            false, // affectsCrumbling
            false, // sortOnUpload
            RenderType.CompositeState.builder()
                .createCompositeState(false)
    );

    public static final RenderType TRIANGLES_OUTLINE = create(
            "enderpearlsolver:triangles_outline",
            DefaultVertexFormat.POSITION_COLOR,
            GL11.GL_TRIANGLES,
            200 * 24 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(),
            false, // affectsCrumbling
            false, // sortOnUpload
            RenderType.CompositeState.builder()
                .setDepthTestState(NO_DEPTH_TEST)
                .setCullState(NO_CULL)
                .setAlphaState(DEFAULT_ALPHA)
                .setFogState(NO_FOG)
                .setOutputState(OUTLINE_TARGET)
                .createCompositeState(OutlineProperty.IS_OUTLINE)
    );

    public static final RenderType TRIANGLES_OUTLINE_V2 = create(
            "enderpearlsolver:triangles_outline_v2",
            DefaultVertexFormat.POSITION_COLOR,
            GL11.GL_TRIANGLES,
            200 * 24 * DefaultVertexFormat.POSITION_COLOR.getVertexSize(),
            false, // affectsCrumbling
            false, // sortOnUpload
            RenderType.CompositeState.builder()
                .setDepthTestState(NO_DEPTH_TEST)
                .setCullState(NO_CULL)
                .setAlphaState(DEFAULT_ALPHA)
                .setFogState(NO_FOG)
                .setOutputState(OUTLINE_TARGET)
                .createCompositeState(OutlineProperty.IS_OUTLINE)
    );
}
