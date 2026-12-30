package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.lib.apache.commons.ArrayUtils;
import com.mag.enderpearlsolver.ui.CustomKeyMappings;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Shadow @Final @Mutable KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At(value = "HEAD"))
    private void onInit(CallbackInfo ci) {
        if (!KeyMapping.CATEGORY_SORT_ORDER.containsKey(CustomKeyMappings.CATEGORY_NAME)) {
            keyMappings = ArrayUtils.addAll(keyMappings, CustomKeyMappings.TOGGLE_UI);

            int max = 0;
            for (int i : KeyMapping.CATEGORY_SORT_ORDER.values())
                max = (i > max) ? i : max;

            KeyMapping.CATEGORY_SORT_ORDER.put(CustomKeyMappings.CATEGORY_NAME, max+1);
        }
    }
}
