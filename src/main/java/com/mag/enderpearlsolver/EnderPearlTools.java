package com.mag.enderpearlsolver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class EnderPearlTools implements ModInitializer {

	public static final String MOD_ID = "enderpearlsolver";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static final PearlSimulator sim = new PearlSimulator();

	@Override
	public void onInitialize() {
        LOGGER.info("Initialized EnderPearlSolver");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
