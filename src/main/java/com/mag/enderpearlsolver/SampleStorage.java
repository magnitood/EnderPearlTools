package com.mag.enderpearlsolver;

import java.util.List;

import net.minecraft.world.phys.Vec3;

public interface SampleStorage {
    default public List<Vec3> enderpearlsolver$getEnderPearlSimSamples() {
		throw new AssertionError("Implemented in Mixin");
    }
}
