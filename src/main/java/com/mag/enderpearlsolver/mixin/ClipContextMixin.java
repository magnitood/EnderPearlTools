package com.mag.enderpearlsolver.mixin;

import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;

@Debug(export = true)
@Mixin(ClipContext.class)
public abstract class ClipContextMixin {
    @Final @Shadow CollisionContext collisionContext;

    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/phys/shapes/CollisionContext;of(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/shapes/CollisionContext;"
        )
    )
    private CollisionContext onNullEntity(Entity entity, Operation<CollisionContext> original) {
        return (entity != null) ? original.call(entity) : CollisionContext.empty();
    }
}
