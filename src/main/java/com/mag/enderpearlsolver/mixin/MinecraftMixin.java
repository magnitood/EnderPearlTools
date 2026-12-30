package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mag.enderpearlsolver.ui.ImGuiManager;

import net.minecraft.client.Minecraft;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "<init>", at = @At(value = "TAIL"))
    private void onInitTail(CallbackInfo ci) {
        if (!ImGuiManager.initialized)
            ImGuiManager.initialize();
    }
}
