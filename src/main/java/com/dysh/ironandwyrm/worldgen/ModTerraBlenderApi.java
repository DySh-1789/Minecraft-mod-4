package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import terrablender.api.TerraBlenderApi;

/**
 * TerraBlender entrypoint placeholder for Stage 1.
 * Custom Overworld biome regions and surface rules will be registered here in Stage 3.
 */
public class ModTerraBlenderApi implements TerraBlenderApi {
    @Override
    public void onTerraBlenderInitialized() {
        IronAndWyrmMod.LOGGER.info("TerraBlender API initialized for {}", IronAndWyrmMod.MOD_ID);
    }
}
