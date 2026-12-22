package com.dysh.ironandwyrm.recipe;

import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Objects;

public record StationRecipe(
    Identifier id,
    StationType station,
    Identifier requiredEngram,
    int fuelCost,
    List<IngredientEntry> ingredients,
    Identifier outputItem,
    int outputCount
) {
    public StationRecipe {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(station, "station must not be null");
        Objects.requireNonNull(outputItem, "outputItem must not be null");
        if (fuelCost < 0) {
            throw new IllegalArgumentException("fuelCost must be >= 0");
        }
        if (outputCount <= 0) {
            throw new IllegalArgumentException("outputCount must be > 0");
        }
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException("ingredients must not be empty");
        }
        ingredients = List.copyOf(ingredients);
    }

    public record IngredientEntry(Identifier itemId, int count) {
        public IngredientEntry {
            Objects.requireNonNull(itemId, "itemId must not be null");
            if (count <= 0) {
                throw new IllegalArgumentException("Ingredient count must be positive");
            }
        }
    }
}
