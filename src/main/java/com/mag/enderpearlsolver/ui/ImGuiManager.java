package com.mag.enderpearlsolver.ui;

import org.lwjgl.glfw.GLFW;

import com.mag.enderpearlsolver.EntryPoint;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiConfigFlags;
import imgui.flag.ImGuiDockNodeFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import net.minecraft.client.Minecraft;

public class ImGuiManager {
    public static boolean initialized = false;

    private static ImGuiImplGlfw imguiImplGlfw = new ImGuiImplGlfw();
    private static ImGuiImplGl3 imguiImplGl3 = new ImGuiImplGl3();

    public static void initialize() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.addConfigFlags(ImGuiConfigFlags.NavEnableKeyboard);
        io.addConfigFlags(ImGuiConfigFlags.DockingEnable);

        imguiImplGlfw.init(Minecraft.getInstance().getWindow().getWindow(), true);
        imguiImplGl3.init();

        initialized = true;

        EntryPoint.LOGGER.info("Dear ImGUI in enderpearlsolver initialized");
    }

    public static void newFrame() {
        imguiImplGlfw.newFrame();
        ImGui.newFrame();
    }

    public static void render() {
        ImGui.render();
        imguiImplGl3.renderDrawData(ImGui.getDrawData());
    }
}
