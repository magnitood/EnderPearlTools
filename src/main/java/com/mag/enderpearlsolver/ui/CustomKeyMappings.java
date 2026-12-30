package com.mag.enderpearlsolver.ui;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;

public class CustomKeyMappings {
    public static final String CATEGORY_NAME = "key.categories.enderpearlsolver";

    public static final KeyMapping TOGGLE_UI = new KeyMapping(
        "key.toggleUi",
        GLFW.GLFW_KEY_GRAVE_ACCENT,
        CATEGORY_NAME
    );

}
