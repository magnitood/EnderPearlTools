package com.mag.enderpearlsolver.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mag.enderpearlsolver.EnderPearlSolver;
import com.mag.enderpearlsolver.PearlSimulator;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final Minecraft minecraft;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void onRenderLevelHead(CallbackInfo ci) {
        Player player = minecraft.player;
        if (player.isHolding(Items.ENDER_PEARL)) {
            PearlSimulator.simulatePearlThrow(player);
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void onRenderLevel(CallbackInfo ci) {
        PearlSimulator.renderSamples();
    }
}
