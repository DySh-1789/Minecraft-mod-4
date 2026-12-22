package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.config.ModConfig;
import net.minecraft.util.Identifier;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.TerraBlenderApi;

/**
 * TerraBlender entrypoint registering the Iron & Wyrm Overworld region and custom surface rules.
 */
public class ModTerraBlenderApi implements TerraBlenderApi {
    @Override
    public void onTerraBlenderInitialized() {
        ModConfig.load(); // Ensure region weight is loaded even if TerraBlender runs before ModInitializer
        int weight = Math.max(1, ModConfig.get().terrablenderRegionWeight);
        Regions.register(new ModOverworldRegion(new Identifier(IronAndWyrmMod.MOD_ID, "overworld"), weight));
        SurfaceRuleManager.addSurfaceRules(
            SurfaceRuleManager.RuleCategory.OVERWORLD,
            IronAndWyrmMod.MOD_ID,
            ModSurfaceRules.makeRules()
        );
        IronAndWyrmMod.LOGGER.info("Registered TerraBlender Overworld region (weight={}) and surface rules for {}", weight, IronAndWyrmMod.MOD_ID);
    }
}
