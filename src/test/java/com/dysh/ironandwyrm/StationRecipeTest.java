package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.recipe.StationRecipe;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.recipe.StationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StationRecipeTest {
    @BeforeEach
    void setup() {
        EngramRegistry.registerDefaults();
        StationRecipeManager.registerDefaults();
    }

    @Test
    void everyStationHasValidRecipesWithExistingEngrams() {
        for (StationType type : StationType.values()) {
            var recipes = StationRecipeManager.getForStation(type);
            assertFalse(recipes.isEmpty(), "Expected recipes for station " + type.getId());
            for (StationRecipe recipe : recipes) {
                assertFalse(recipe.ingredients().isEmpty(), "Recipe missing ingredients: " + recipe.id());
                assertTrue(recipe.outputCount() > 0, "Recipe outputCount must be > 0: " + recipe.id());
                if (recipe.requiredEngram() != null) {
                    assertTrue(EngramRegistry.get(recipe.requiredEngram()).isPresent(),
                        "Recipe references unknown engram " + recipe.requiredEngram() + ": " + recipe.id());
                }
                if (!type.usesFuel()) {
                    assertEquals(0, recipe.fuelCost(), "Fuel-less station should have 0 fuel cost: " + recipe.id());
                } else {
                    assertTrue(recipe.fuelCost() <= type.getMaxFuel(),
                        "Recipe fuelCost exceeds station maxFuel: " + recipe.id());
                }
            }
        }
    }
}
