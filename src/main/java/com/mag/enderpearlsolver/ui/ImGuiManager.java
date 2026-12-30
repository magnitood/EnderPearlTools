package com.mag.enderpearlsolver.ui;

import com.mag.enderpearlsolver.EntryPoint;
import com.mag.enderpearlsolver.PearlSimulator;
import com.mag.enderpearlsolver.renderer.SimulationRenderer;

import imgui.ImGui;
import imgui.ImGuiIO;
import imgui.flag.ImGuiConfigFlags;
import imgui.gl3.ImGuiImplGl3;
import imgui.glfw.ImGuiImplGlfw;
import imgui.type.ImBoolean;
import net.minecraft.client.Minecraft;

public class ImGuiManager {
    public static boolean initialized = false;

    private static ImGuiImplGlfw imguiImplGlfw = new ImGuiImplGlfw();
    private static ImGuiImplGl3 imguiImplGl3 = new ImGuiImplGl3();

    private static ImBoolean showDebugMenu = new ImBoolean(false);

    public static void initialize() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.addConfigFlags(ImGuiConfigFlags.NavEnableKeyboard);
        io.addConfigFlags(ImGuiConfigFlags.DockingEnable);
        // io.addConfigFlags(ImGuiConfigFlags.DpiEnableScaleViewports);
        // io.addConfigFlags(ImGuiConfigFlags.DpiEnableScaleFonts);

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

    /////////////////
    // UI Elements //
    /////////////////

    public static void showMainMenu() {
        if (!ModSettings.showModMenu.get()) return;

        if (ImGui.begin("Options")) {
            ImGui.checkbox("Draw outline", SimulationRenderer.renderOutline);
            ImGui.checkbox("Simulate entity collisions", PearlSimulator.simulateEntityCollision);
            ImGui.checkbox("Simulate block collisions", PearlSimulator.simulateBlockCollision);
            if (ImGui.button("Show debug information")) showDebugMenu.set(true);
        }
        ImGui.end();

        if (showDebugMenu.get()) showDebug();
    }

    public static void showDebug() {
        if (ImGui.begin("Debug", showDebugMenu)) {
            ImGui.text("DPI Scale: " + Float.toString(ImGui.getWindowDpiScale()));
            ImGui.text(String.format("Simulation Time: %6.2fus", PearlSimulator.nanoSimulationTime / 1000d));
        }
        ImGui.end();
    }

    public static void showSimulatorSettings() {
        if (ImGui.begin("Simulator settings")) {
        }
        ImGui.end();
    }
}
