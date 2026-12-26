package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mag.enderpearlsolver.PearlSimulator;
import com.mag.enderpearlsolver.renderer.SimulationRenderer;
import com.mag.enderpearlsolver.ui.ImGuiManager;
import com.mag.enderpearlsolver.ui.Ui;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

@Debug(export = true)
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private RenderBuffers renderBuffers;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void onRenderLevelHead(CallbackInfo ci) {
        ImGuiManager.newFrame();

        Ui.showMainMenu();

        if (minecraft.player.isHolding(Items.ENDER_PEARL)) {
            Player player = minecraft.player;
            Vec3 playerPosition = player.position();
            Vec3 playerDeltaMovement = player.getDeltaMovement();
            PearlSimulator.simulatePearlThrow(
                player.level, player,
                playerPosition.x, playerPosition.y, playerPosition.z,
                player.xRot, player.yRot,
                playerDeltaMovement.x, playerDeltaMovement.y, playerDeltaMovement.z,
                player.isOnGround()
            );
        }
    }

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void onRenderLevelTail(CallbackInfo ci) {
        ImGuiManager.render();
    }

    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OutlineBufferSource;endOutlineBatch()V"
        )
    )
    private void onRenderLevel(
            PoseStack poseStack,
            float f, long l, boolean bl,
            Camera camera,
            GameRenderer gameRenderer,
            LightTexture lightTexture,
            Matrix4f matrix4f,
            CallbackInfo ci
    ) {
        SimulationRenderer.renderSimulationSamples(poseStack, camera, renderBuffers);
    }


    @Definition(id = "bl4", local = @Local(type = boolean.class, ordinal = 3))
    @Expression("bl4")
    @ModifyExpressionValue(
        method = "renderLevel",
        at = @At(value = "MIXINEXTRAS:EXPRESSION")
    )
    private boolean setOutlineCheck(boolean original) {
        return SimulationRenderer.renderOutline.get() || original;
    }
}
