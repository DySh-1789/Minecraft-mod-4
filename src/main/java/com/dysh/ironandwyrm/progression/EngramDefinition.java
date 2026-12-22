package com.dysh.ironandwyrm.progression;

import net.minecraft.util.Identifier;

import java.util.List;

public record EngramDefinition(
    Identifier id,
    int tier,
    EngramBranch branch,
    int requiredLevel,
    int pointCost,
    List<Identifier> prerequisites,
    Identifier iconItem
) {
    public String getTranslationKey() {
        return "engram." + id.getNamespace() + "." + id.getPath();
    }

    public String getDescriptionKey() {
        return getTranslationKey() + ".desc";
    }
}
