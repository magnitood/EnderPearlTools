package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.mag.enderpearlsolver.ui.CustomKeyMappings;
import com.mag.enderpearlsolver.ui.ImGuiManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;

@Debug(export = true)
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Final private Minecraft minecraft;

    @Definition(id = "minecraft", field = "Lnet/minecraft/client/renderer/GameRenderer;minecraft:Lnet/minecraft/client/Minecraft;")
    @Definition(id = "overlay", field = "Lnet/minecraft/client/Minecraft;overlay:Lnet/minecraft/client/gui/screens/Overlay;")
    @Expression("this.minecraft.overlay != null")
    @Inject(method = "render", at = @At(value = "MIXINEXTRAS:EXPRESSION"))
    private void beforePauseMenuRendering(CallbackInfo ci) {
        ImGuiManager.render();
    }

    @Inject(method = "render", at = @At(value = "HEAD"))
    private void onRender(CallbackInfo ci) {
        if (CustomKeyMappings.TOGGLE_UI.consumeClick()) {
            ImGuiManager.toggleUi();
        }

        ImGuiManager.newFrame();
        ImGuiManager.showMainMenu();
    }
}
