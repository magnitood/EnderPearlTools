package com.mag.enderpearlsolver.ui;

import com.mag.enderpearlsolver.PearlSimulator;
import com.mag.enderpearlsolver.renderer.SimulationRenderer;

import imgui.ImGui;

public class Ui {
    public static void showMainMenu() {
        if (ImGui.begin("Options")) {
            ImGui.checkbox("Draw outline", SimulationRenderer.renderOutline);
            ImGui.checkbox("Simulate entity collisions", PearlSimulator.simulateEntityCollision);
            ImGui.checkbox("Simulate block collisions", PearlSimulator.simulateBlockCollision);
        }
        ImGui.end();
    }
}
