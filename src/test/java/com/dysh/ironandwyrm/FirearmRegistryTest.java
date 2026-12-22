package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.weapon.AmmoType;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FirearmRegistryTest {
    private static final List<String> EXPECTED_FIREARMS = List.of(
        "flintlock_pistol", "musket", "blunderbuss",
        "revolver", "bolt_rifle", "pump_shotgun",
        "tactical_pistol", "assault_rifle", "sniper_rifle", "lmg", "rocket_launcher",
        "mythril_railgun", "wyrm_plasma_cannon"
    );

    @Test
    void allFirearmsAndAmmoHaveRecipesAndGeckoModels() {
        EngramRegistry.registerDefaults();
        StationRecipeManager.registerDefaults();

        for (String fw : EXPECTED_FIREARMS) {
            Identifier outId = new Identifier("iron_and_wyrm", fw);
            boolean hasRecipe = StationRecipeManager.getAll().stream()
                .anyMatch(r -> r.outputItem().equals(outId));
            assertTrue(hasRecipe, "Missing station recipe for firearm: " + fw);

            Path itemModel = Path.of("src/main/resources/assets/iron_and_wyrm/models/item/" + fw + ".json");
            assertTrue(Files.exists(itemModel), "Missing builtin/entity item model for firearm: " + fw);
        }

        for (AmmoType ammo : AmmoType.values()) {
            boolean hasAmmoRecipe = StationRecipeManager.getAll().stream()
                .anyMatch(r -> r.outputItem().equals(ammo.getItemId()));
            assertTrue(hasAmmoRecipe, "Missing station recipe for ammo: " + ammo.getItemName());
        }

        for (String group : List.of("pistol", "rifle", "shotgun", "sniper", "lmg", "rpg", "railgun", "plasma")) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/geo/item/firearm/" + group + ".geo.json")));
            assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/animations/item/firearm/" + group + ".animation.json")));
            assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/textures/item/firearm/" + group + ".png")));
        }

        assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/geo/block/auto_turret.geo.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/assets/iron_and_wyrm/animations/block/auto_turret.animation.json")));
    }
}
