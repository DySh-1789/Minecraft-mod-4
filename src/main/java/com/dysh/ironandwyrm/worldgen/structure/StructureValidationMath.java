package com.dysh.ironandwyrm.worldgen.structure;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Pure, bootstrap-free helpers for Stage 6 terrain slope validation and DATA spawn marker parsing.
 */
public final class StructureValidationMath {
    public static final String SPAWN_PREFIX = "iron_and_wyrm:spawn/";
    private static final Pattern VALID_ENTITY_PATH = Pattern.compile("[a-z0-9_./-]+");

    private StructureValidationMath() {
    }

    /**
     * Computes vertical height spread (max - min) across sampled terrain points.
     */
    public static int computeSlope(int[] heights) {
        if (heights == null || heights.length == 0) {
            return Integer.MAX_VALUE;
        }
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        for (int h : heights) {
            if (h < min) min = h;
            if (h > max) max = h;
        }
        return max - min;
    }

    /**
     * Returns true if sampled ground heights stay within maxAllowedSlope.
     */
    public static boolean isSlopeAcceptable(int[] heights, int maxAllowedSlope) {
        return maxAllowedSlope >= 0 && computeSlope(heights) <= maxAllowedSlope;
    }

    /**
     * Extracts the entity path from a DATA structure block metadata string matching
     * {@code iron_and_wyrm:spawn/<entity_path>}.
     */
    public static Optional<String> parseSpawnEntityPath(@Nullable String metadata) {
        if (metadata == null || !metadata.startsWith(SPAWN_PREFIX)) {
            return Optional.empty();
        }
        String entityPath = metadata.substring(SPAWN_PREFIX.length()).trim();
        if (entityPath.isEmpty() || !VALID_ENTITY_PATH.matcher(entityPath).matches()) {
            return Optional.empty();
        }
        return Optional.of(entityPath);
    }
}
