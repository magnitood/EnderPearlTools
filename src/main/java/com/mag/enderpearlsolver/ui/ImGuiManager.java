package com.mag.enderpearlsolver.ui;

import com.mag.enderpearlsolver.EnderPearlTools;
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

    private static Minecraft minecraft;

    //////////////
    // Settings //
    //////////////

    private static ImBoolean showDebugMenu = new ImBoolean(false);
    public static ImBoolean showModMenu = new ImBoolean(false);
    public static ImBoolean keepMenuButToggleMouseGrab = new ImBoolean(false);

    public static void initialize() {
        ImGui.createContext();
        ImGuiIO io = ImGui.getIO();
        io.addConfigFlags(ImGuiConfigFlags.NavEnableKeyboard);
        io.addConfigFlags(ImGuiConfigFlags.DockingEnable);
        // io.addConfigFlags(ImGuiConfigFlags.DpiEnableScaleViewports);
        // io.addConfigFlags(ImGuiConfigFlags.DpiEnableScaleFonts);

        imguiImplGlfw.init(Minecraft.getInstance().getWindow().getWindow(), true);
        imguiImplGl3.init();

        minecraft = Minecraft.getInstance();

        initialized = true;
        EnderPearlTools.LOGGER.info("Dear ImGUI in enderpearlsolver initialized");
    }

    public static void newFrame() {
        imguiImplGlfw.newFrame();
        ImGui.newFrame();
    }

    public static void render() {
        ImGui.render();
        imguiImplGl3.renderDrawData(ImGui.getDrawData());
    }

    public static void showMainMenu() {
        if (!showModMenu.get()) return;

        if (ImGui.begin("Options")) {
            ImGui.checkbox("Draw outline", SimulationRenderer.renderOutline);
            ImGui.checkbox("Simulate entity collisions", EnderPearlTools.sim.simulateEntityCollision);
            ImGui.checkbox("Simulate block collisions", EnderPearlTools.sim.simulateBlockCollision);
            ImGui.checkbox("Keep menu but toggle mouse grab", keepMenuButToggleMouseGrab);
            if (ImGui.button("Show debug information")) showDebugMenu.set(true);
        }
        ImGui.end();

        if (showDebugMenu.get()) showDebug();
    }

    public static void showDebug() {
        if (ImGui.begin("Debug", showDebugMenu)) {
            ImGui.text("DPI Scale: " + Float.toString(ImGui.getWindowDpiScale()));
            ImGui.text(String.format("Simulation Time: %6.2fus", EnderPearlTools.sim.nanoSimulationTime / 1000d));
            ImGui.text("Mouse Grabbed: " + minecraft.mouseHandler.isMouseGrabbed());
        }
        ImGui.end();
    }

    public static void toggleUi() {
        if (keepMenuButToggleMouseGrab.get()) {
            showModMenu.set(true);
            if (minecraft.mouseHandler.isMouseGrabbed())
                minecraft.mouseHandler.releaseMouse();
            else
                minecraft.mouseHandler.grabMouse();
        } else if (showModMenu.get()) {
            showModMenu.set(false);
            minecraft.mouseHandler.grabMouse();
        } else {
            showModMenu.set(true);
            minecraft.mouseHandler.releaseMouse();
        }
    }
}
