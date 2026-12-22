package com.dysh.ironandwyrm.progression;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class EngramRegistry {
    private static volatile Map<Identifier, EngramDefinition> ENGRAMS;

    // Tier 1: Blackpowder & Foundations
    public static final Identifier BLACKPOWDER_BASICS = id("blackpowder_basics");
    public static final Identifier GUNSMITH_BENCH = id("gunsmith_bench");
    public static final Identifier BRASS_CASINGS = id("brass_casings");
    public static final Identifier FLINTLOCK_WEAPONS = id("flintlock_weapons");

    // Tier 2: Industrial & Bolt-Action
    public static final Identifier SMOKELESS_CHEMISTRY = id("smokeless_chemistry");
    public static final Identifier STEEL_BARREL_FORGING = id("steel_barrel_forging");
    public static final Identifier INDUSTRIAL_FIREARMS = id("industrial_firearms");

    // Tier 3: Modern Tactical Arsenal
    public static final Identifier POLYMER_REFINING = id("polymer_refining");
    public static final Identifier FABRICATOR_TECH = id("fabricator_tech");
    public static final Identifier MODERN_RECEIVERS = id("modern_receivers");
    public static final Identifier ADVANCED_OPTICS = id("advanced_optics");
    public static final Identifier TACTICAL_ARSENAL = id("tactical_arsenal");
    public static final Identifier HEAVY_ORDNANCE = id("heavy_ordnance");
    public static final Identifier AUTO_TURRET_DEFENSE = id("auto_turret_defense");

    // Tier 4: Arcane-Tek (Fantasy x Sci-Fi Pinnacle)
    public static final Identifier MYTHRIL_METALLURGY = id("mythril_metallurgy");
    public static final Identifier MANA_CONTAINMENT = id("mana_containment");
    public static final Identifier ARCANE_REPLICATOR_TECH = id("arcane_replicator_tech");
    public static final Identifier ARCANE_CORE_SYNTHESIS = id("arcane_core_synthesis");
    public static final Identifier ARCANE_TEK_ARSENAL = id("arcane_tek_arsenal");

    static {
        registerDefaults();
    }

    private EngramRegistry() {
    }

    private static Identifier id(String path) {
        return new Identifier(IronAndWyrmMod.MOD_ID, path);
    }

    public static void registerDefaults() {
        ENGRAMS = Collections.unmodifiableMap(buildDefaults());
    }

    private static Map<Identifier, EngramDefinition> buildDefaults() {
        Map<Identifier, EngramDefinition> map = new LinkedHashMap<>();
        // Tier 1
        addDefault(map, new EngramDefinition(
            BLACKPOWDER_BASICS, 1, EngramBranch.AMMUNITION, 1, 2,
            List.of(), id("sulfur")
        ));
        addDefault(map, new EngramDefinition(
            GUNSMITH_BENCH, 1, EngramBranch.INDUSTRY, 1, 2,
            List.of(), id("gunsmith_bench")
        ));
        addDefault(map, new EngramDefinition(
            BRASS_CASINGS, 1, EngramBranch.AMMUNITION, 2, 2,
            List.of(GUNSMITH_BENCH), id("brass_casing")
        ));
        addDefault(map, new EngramDefinition(
            FLINTLOCK_WEAPONS, 1, EngramBranch.FIREARMS, 2, 3,
            List.of(BLACKPOWDER_BASICS, GUNSMITH_BENCH), id("steel_barrel")
        ));

        // Tier 2
        addDefault(map, new EngramDefinition(
            SMOKELESS_CHEMISTRY, 2, EngramBranch.AMMUNITION, 5, 3,
            List.of(BLACKPOWDER_BASICS), id("smokeless_powder")
        ));
        addDefault(map, new EngramDefinition(
            STEEL_BARREL_FORGING, 2, EngramBranch.INDUSTRY, 6, 3,
            List.of(GUNSMITH_BENCH), id("steel_barrel")
        ));
        addDefault(map, new EngramDefinition(
            INDUSTRIAL_FIREARMS, 2, EngramBranch.FIREARMS, 8, 4,
            List.of(FLINTLOCK_WEAPONS, STEEL_BARREL_FORGING, BRASS_CASINGS), id("gun_receiver")
        ));

        // Tier 3
        addDefault(map, new EngramDefinition(
            POLYMER_REFINING, 3, EngramBranch.INDUSTRY, 12, 4,
            List.of(SMOKELESS_CHEMISTRY), id("polymer")
        ));
        addDefault(map, new EngramDefinition(
            FABRICATOR_TECH, 3, EngramBranch.INDUSTRY, 14, 5,
            List.of(POLYMER_REFINING, STEEL_BARREL_FORGING), id("fabricator")
        ));
        addDefault(map, new EngramDefinition(
            MODERN_RECEIVERS, 3, EngramBranch.INDUSTRY, 16, 4,
            List.of(FABRICATOR_TECH), id("gun_receiver")
        ));
        addDefault(map, new EngramDefinition(
            ADVANCED_OPTICS, 3, EngramBranch.FIREARMS, 18, 4,
            List.of(FABRICATOR_TECH), id("advanced_optics")
        ));
        addDefault(map, new EngramDefinition(
            TACTICAL_ARSENAL, 3, EngramBranch.FIREARMS, 20, 6,
            List.of(INDUSTRIAL_FIREARMS, MODERN_RECEIVERS, ADVANCED_OPTICS), id("tungsten_ingot")
        ));
        addDefault(map, new EngramDefinition(
            HEAVY_ORDNANCE, 3, EngramBranch.FIREARMS, 24, 6,
            List.of(TACTICAL_ARSENAL), id("raw_tungsten")
        ));
        addDefault(map, new EngramDefinition(
            AUTO_TURRET_DEFENSE, 3, EngramBranch.INDUSTRY, 22, 6,
            List.of(FABRICATOR_TECH, MODERN_RECEIVERS), id("tungsten_block")
        ));

        // Tier 4
        addDefault(map, new EngramDefinition(
            MYTHRIL_METALLURGY, 4, EngramBranch.ARCANE_TEK, 28, 6,
            List.of(FABRICATOR_TECH), id("mythril_ingot")
        ));
        addDefault(map, new EngramDefinition(
            MANA_CONTAINMENT, 4, EngramBranch.ARCANE_TEK, 30, 6,
            List.of(MYTHRIL_METALLURGY), id("mana_cell")
        ));
        addDefault(map, new EngramDefinition(
            ARCANE_REPLICATOR_TECH, 4, EngramBranch.ARCANE_TEK, 32, 8,
            List.of(MYTHRIL_METALLURGY, MANA_CONTAINMENT), id("arcane_replicator")
        ));
        addDefault(map, new EngramDefinition(
            ARCANE_CORE_SYNTHESIS, 4, EngramBranch.ARCANE_TEK, 35, 8,
            List.of(ARCANE_REPLICATOR_TECH), id("arcane_core")
        ));
        addDefault(map, new EngramDefinition(
            ARCANE_TEK_ARSENAL, 4, EngramBranch.ARCANE_TEK, 40, 10,
            List.of(ARCANE_CORE_SYNTHESIS, TACTICAL_ARSENAL, HEAVY_ORDNANCE), id("fire_dragon_heart")
        ));
        return map;
    }

    private static void addDefault(Map<Identifier, EngramDefinition> map, EngramDefinition def) {
        map.put(def.id(), def);
    }

    public static void register() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return new Identifier(IronAndWyrmMod.MOD_ID, "engrams");
            }

            @Override
            public void reload(ResourceManager manager) {
                Map<Identifier, EngramDefinition> staged = buildDefaults();
                Map<Identifier, Resource> resources = manager.findResources("engrams", path -> path.getPath().endsWith(".json"));
                for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
                    try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        EngramDefinition parsed = parseJson(entry.getKey(), json);
                        staged.put(parsed.id(), parsed);
                    } catch (Exception e) {
                        IronAndWyrmMod.LOGGER.error("Failed to parse engram resource {}", entry.getKey(), e);
                    }
                }
                if (!isAcyclic(staged)) {
                    IronAndWyrmMod.LOGGER.error("Cycle detected in engram dependency graph! Reverting to built-in defaults.");
                    registerDefaults();
                } else {
                    ENGRAMS = Collections.unmodifiableMap(staged);
                    IronAndWyrmMod.LOGGER.info("Loaded {} engram definitions", staged.size());
                }
            }
        });
    }

    private static EngramDefinition parseJson(Identifier resourceId, JsonObject json) {
        String path = resourceId.getPath();
        String stripped = path.substring("engrams/".length(), path.length() - ".json".length());
        Identifier id = json.has("id")
            ? new Identifier(json.get("id").getAsString())
            : new Identifier(resourceId.getNamespace(), stripped);
        int tier = json.get("tier").getAsInt();
        if (tier < 1) {
            throw new IllegalArgumentException("tier must be >= 1 for engram " + id);
        }
        EngramBranch branch = EngramBranch.fromId(json.get("branch").getAsString());
        int requiredLevel = json.get("required_level").getAsInt();
        if (requiredLevel < 1) {
            throw new IllegalArgumentException("required_level must be >= 1 for engram " + id);
        }
        int pointCost = json.get("point_cost").getAsInt();
        if (pointCost < 0) {
            throw new IllegalArgumentException("point_cost must be >= 0 for engram " + id);
        }
        List<Identifier> prereqs = new ArrayList<>();
        if (json.has("prerequisites")) {
            JsonArray arr = json.getAsJsonArray("prerequisites");
            for (JsonElement el : arr) {
                prereqs.add(new Identifier(el.getAsString()));
            }
        }
        Identifier iconItem = json.has("icon")
            ? new Identifier(json.get("icon").getAsString())
            : new Identifier(IronAndWyrmMod.MOD_ID, "mythril_ingot");
        return new EngramDefinition(id, tier, branch, requiredLevel, pointCost, List.copyOf(prereqs), iconItem);
    }

    public static Optional<EngramDefinition> get(Identifier id) {
        return Optional.ofNullable(ENGRAMS.get(id));
    }

    public static Collection<EngramDefinition> getAll() {
        return Collections.unmodifiableCollection(ENGRAMS.values());
    }

    public static Map<Identifier, EngramDefinition> getAllMap() {
        return Collections.unmodifiableMap(ENGRAMS);
    }

    public static List<EngramDefinition> getByTier(int tier) {
        return ENGRAMS.values().stream()
            .filter(e -> e.tier() == tier)
            .sorted(Comparator.comparingInt(EngramDefinition::requiredLevel).thenComparing(e -> e.id().toString()))
            .toList();
    }

    /**
     * Validates that all prerequisites exist and the dependency graph is a DAG (acyclic).
     */
    public static boolean isAcyclic(Map<Identifier, EngramDefinition> graph) {
        Map<Identifier, Integer> state = new HashMap<>(); // 0=unvisited, 1=visiting, 2=visited
        for (Identifier node : graph.keySet()) {
            if (state.getOrDefault(node, 0) == 0) {
                if (hasCycleDfs(node, graph, state)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean hasCycleDfs(Identifier node, Map<Identifier, EngramDefinition> graph, Map<Identifier, Integer> state) {
        state.put(node, 1);
        EngramDefinition def = graph.get(node);
        if (def != null) {
            for (Identifier prereq : def.prerequisites()) {
                if (!graph.containsKey(prereq)) {
                    return true; // dangling prerequisite treated as invalid graph
                }
                int nextState = state.getOrDefault(prereq, 0);
                if (nextState == 1) {
                    return true;
                }
                if (nextState == 0 && hasCycleDfs(prereq, graph, state)) {
                    return true;
                }
            }
        }
        state.put(node, 2);
        return false;
    }

    public static int calculateRefundPoints(Set<Identifier> unlockedIds) {
        int total = 0;
        for (Identifier id : unlockedIds) {
            EngramDefinition def = ENGRAMS.get(id);
            if (def != null) {
                total += def.pointCost();
            }
        }
        return total;
    }
}
