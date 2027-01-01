package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mag.enderpearlsolver.ui.ImGuiManager;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.MouseHandler;

@Debug(export = true)
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    public abstract boolean isMouseGrabbed();

    @Definition(id = "bl", local = @Local(type = boolean.class, ordinal = 0))
    @Definition(id = "mouseGrabbed", field = "Lnet/minecraft/client/MouseHandler;mouseGrabbed:Z")
    @Expression("bl")
    @ModifyExpressionValue(method = "onPress", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 2))
    private boolean onGrabMouse(boolean mouseButtonPressed) {
        // return original && ImGuiManager.grabMouse.get();
        return false;
    }

    @WrapOperation(
        method = "onPress",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V"
        )
    )
    private void onClick(InputConstants.Key key, Operation<Void> original) {
        if (!ImGuiManager.showModMenu.get() || isMouseGrabbed()) {
            original.call(key);
        }
    }

    @WrapOperation(
        method = "onPress",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/KeyMapping;set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V"
        )
    )
    private void onSet(InputConstants.Key key, boolean pressed, Operation<Void> original) {
        if (!ImGuiManager.showModMenu.get() || isMouseGrabbed()) {
            original.call(key, pressed);
        }
    }
}
