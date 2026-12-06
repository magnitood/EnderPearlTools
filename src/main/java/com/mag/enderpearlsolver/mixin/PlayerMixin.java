package com.mag.enderpearlsolver.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.mag.enderpearlsolver.SampleStorage;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@Mixin(Player.class)
public abstract class PlayerMixin implements SampleStorage {
    @Unique List<Vec3> enderPearlSimSamples = new ArrayList<>();

    @Override
    public List<Vec3> enderpearlsolver$getEnderPearlSimSamples() {
        return this.enderPearlSimSamples;
    }
}
