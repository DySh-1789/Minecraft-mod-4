package com.dysh.ironandwyrm.recipe;

import net.minecraft.util.Identifier;

import java.util.List;

public record StationRecipe(
    Identifier id,
    StationType station,
    Identifier requiredEngram,
    int fuelCost,
    List<IngredientEntry> ingredients,
    Identifier outputItem,
    int outputCount
) {
    public record IngredientEntry(Identifier itemId, int count) {
        public IngredientEntry {
            if (count <= 0) {
                throw new IllegalArgumentException("Ingredient count must be positive");
            }
        }
    }
}
