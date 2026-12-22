package com.dysh.ironandwyrm.recipe;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.progression.EngramRegistry;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class StationRecipeManager {
    private static volatile Map<Identifier, StationRecipe> RECIPES = Collections.unmodifiableMap(buildDefaults());

    private StationRecipeManager() {
    }

    private static Identifier modId(String path) {
        return new Identifier(IronAndWyrmMod.MOD_ID, path);
    }

    private static Identifier mcId(String path) {
        return new Identifier("minecraft", path);
    }

    public static void registerDefaults() {
        RECIPES = Collections.unmodifiableMap(buildDefaults());
    }

    private static Map<Identifier, StationRecipe> buildDefaults() {
        Map<Identifier, StationRecipe> map = new LinkedHashMap<>();

        // === GUNSMITH BENCH (Tier 1-2) ===
        add(map, new StationRecipe(
            modId("gunsmith_gunpowder"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.BLACKPOWDER_BASICS,
            0,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 1),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 2),
                new StationRecipe.IngredientEntry(mcId("charcoal"), 1)
            ),
            mcId("gunpowder"), 4
        ));
        add(map, new StationRecipe(
            modId("gunsmith_brass_casing"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.BRASS_CASINGS,
            0,
            List.of(
                new StationRecipe.IngredientEntry(mcId("copper_ingot"), 2),
                new StationRecipe.IngredientEntry(mcId("gold_nugget"), 2)
            ),
            modId("brass_casing"), 8
        ));
        add(map, new StationRecipe(
            modId("gunsmith_smokeless_powder"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.SMOKELESS_CHEMISTRY,
            0,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 2),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 3),
                new StationRecipe.IngredientEntry(mcId("gunpowder"), 2)
            ),
            modId("smokeless_powder"), 4
        ));
        add(map, new StationRecipe(
            modId("gunsmith_steel_barrel"),
            StationType.GUNSMITH_BENCH,
            EngramRegistry.STEEL_BARREL_FORGING,
            0,
            List.of(
                new StationRecipe.IngredientEntry(mcId("iron_ingot"), 4),
                new StationRecipe.IngredientEntry(mcId("coal"), 2)
            ),
            modId("steel_barrel"), 1
        ));

        // === FABRICATOR (Tier 3 - Oil/Coal Fuel) ===
        add(map, new StationRecipe(
            modId("fabricator_polymer"),
            StationType.FABRICATOR,
            EngramRegistry.POLYMER_REFINING,
            40,
            List.of(
                new StationRecipe.IngredientEntry(modId("crude_oil"), 2),
                new StationRecipe.IngredientEntry(modId("sulfur"), 1)
            ),
            modId("polymer"), 4
        ));
        add(map, new StationRecipe(
            modId("fabricator_gun_receiver"),
            StationType.FABRICATOR,
            EngramRegistry.MODERN_RECEIVERS,
            80,
            List.of(
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 3),
                new StationRecipe.IngredientEntry(modId("polymer"), 2),
                new StationRecipe.IngredientEntry(mcId("redstone"), 2)
            ),
            modId("gun_receiver"), 1
        ));
        add(map, new StationRecipe(
            modId("fabricator_advanced_optics"),
            StationType.FABRICATOR,
            EngramRegistry.ADVANCED_OPTICS,
            100,
            List.of(
                new StationRecipe.IngredientEntry(mcId("amethyst_shard"), 2),
                new StationRecipe.IngredientEntry(mcId("glass_pane"), 2),
                new StationRecipe.IngredientEntry(modId("polymer"), 2),
                new StationRecipe.IngredientEntry(mcId("redstone"), 4)
            ),
            modId("advanced_optics"), 1
        ));
        add(map, new StationRecipe(
            modId("fabricator_smokeless_bulk"),
            StationType.FABRICATOR,
            EngramRegistry.FABRICATOR_TECH,
            60,
            List.of(
                new StationRecipe.IngredientEntry(modId("sulfur"), 4),
                new StationRecipe.IngredientEntry(modId("saltpeter"), 4),
                new StationRecipe.IngredientEntry(modId("crude_oil"), 1)
            ),
            modId("smokeless_powder"), 12
        ));
        add(map, new StationRecipe(
            modId("fabricator_arcane_replicator"),
            StationType.FABRICATOR,
            EngramRegistry.ARCANE_REPLICATOR_TECH,
            250,
            List.of(
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 6),
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 4),
                new StationRecipe.IngredientEntry(modId("mana_crystal"), 6),
                new StationRecipe.IngredientEntry(modId("polymer"), 4)
            ),
            modId("arcane_replicator"), 1
        ));

        // === ARCANE REPLICATOR (Tier 4 - Mana Fuel) ===
        add(map, new StationRecipe(
            modId("replicator_mana_cell"),
            StationType.ARCANE_REPLICATOR,
            EngramRegistry.MANA_CONTAINMENT,
            80,
            List.of(
                new StationRecipe.IngredientEntry(modId("mana_crystal"), 4),
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 2),
                new StationRecipe.IngredientEntry(modId("polymer"), 2)
            ),
            modId("mana_cell"), 2
        ));
        add(map, new StationRecipe(
            modId("replicator_arcane_core"),
            StationType.ARCANE_REPLICATOR,
            EngramRegistry.ARCANE_CORE_SYNTHESIS,
            200,
            List.of(
                new StationRecipe.IngredientEntry(modId("mythril_ingot"), 4),
                new StationRecipe.IngredientEntry(modId("mana_cell"), 2),
                new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2),
                new StationRecipe.IngredientEntry(mcId("diamond"), 1)
            ),
            modId("arcane_core"), 1
        ));

        // === STAGE 2: GUNSMITH BENCH AMMO & TIER 1-2 WEAPONS ===
        add(map, new StationRecipe(modId("ammo_lead_ball"), StationType.GUNSMITH_BENCH, EngramRegistry.BLACKPOWDER_BASICS, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("iron_nugget"), 4), new StationRecipe.IngredientEntry(mcId("gunpowder"), 2)),
            modId("lead_ball"), 12));
        add(map, new StationRecipe(modId("ammo_buckshot"), StationType.GUNSMITH_BENCH, EngramRegistry.BLACKPOWDER_BASICS, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("iron_nugget"), 6), new StationRecipe.IngredientEntry(mcId("gunpowder"), 2)),
            modId("buckshot"), 8));
        add(map, new StationRecipe(modId("ammo_44"), StationType.GUNSMITH_BENCH, EngramRegistry.BRASS_CASINGS, 0,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 4), new StationRecipe.IngredientEntry(mcId("iron_nugget"), 4), new StationRecipe.IngredientEntry(mcId("gunpowder"), 2)),
            modId("ammo_44"), 12));
        add(map, new StationRecipe(modId("ammo_762"), StationType.GUNSMITH_BENCH, EngramRegistry.SMOKELESS_CHEMISTRY, 0,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 4), new StationRecipe.IngredientEntry(mcId("iron_ingot"), 1), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 1)),
            modId("ammo_762"), 10));
        add(map, new StationRecipe(modId("ammo_12ga"), StationType.GUNSMITH_BENCH, EngramRegistry.SMOKELESS_CHEMISTRY, 0,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 4), new StationRecipe.IngredientEntry(mcId("iron_nugget"), 8), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 1)),
            modId("ammo_12ga"), 8));
        add(map, new StationRecipe(modId("craft_dynamite"), StationType.GUNSMITH_BENCH, EngramRegistry.SMOKELESS_CHEMISTRY, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("paper"), 2), new StationRecipe.IngredientEntry(mcId("gunpowder"), 3), new StationRecipe.IngredientEntry(mcId("string"), 1)),
            modId("dynamite"), 2));

        add(map, new StationRecipe(modId("craft_flintlock_pistol"), StationType.GUNSMITH_BENCH, EngramRegistry.FLINTLOCK_WEAPONS, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("iron_ingot"), 3), new StationRecipe.IngredientEntry(mcId("oak_planks"), 2), new StationRecipe.IngredientEntry(mcId("flint"), 1)),
            modId("flintlock_pistol"), 1));
        add(map, new StationRecipe(modId("craft_musket"), StationType.GUNSMITH_BENCH, EngramRegistry.FLINTLOCK_WEAPONS, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("iron_ingot"), 5), new StationRecipe.IngredientEntry(mcId("oak_planks"), 4), new StationRecipe.IngredientEntry(mcId("flint"), 1)),
            modId("musket"), 1));
        add(map, new StationRecipe(modId("craft_blunderbuss"), StationType.GUNSMITH_BENCH, EngramRegistry.FLINTLOCK_WEAPONS, 0,
            List.of(new StationRecipe.IngredientEntry(mcId("iron_ingot"), 4), new StationRecipe.IngredientEntry(mcId("copper_ingot"), 2), new StationRecipe.IngredientEntry(mcId("oak_planks"), 3)),
            modId("blunderbuss"), 1));

        add(map, new StationRecipe(modId("craft_revolver"), StationType.GUNSMITH_BENCH, EngramRegistry.INDUSTRIAL_FIREARMS, 0,
            List.of(new StationRecipe.IngredientEntry(modId("steel_barrel"), 1), new StationRecipe.IngredientEntry(mcId("iron_ingot"), 4), new StationRecipe.IngredientEntry(modId("brass_casing"), 6)),
            modId("revolver"), 1));
        add(map, new StationRecipe(modId("craft_bolt_rifle"), StationType.GUNSMITH_BENCH, EngramRegistry.INDUSTRIAL_FIREARMS, 0,
            List.of(new StationRecipe.IngredientEntry(modId("steel_barrel"), 2), new StationRecipe.IngredientEntry(mcId("iron_ingot"), 5), new StationRecipe.IngredientEntry(mcId("oak_planks"), 4)),
            modId("bolt_rifle"), 1));
        add(map, new StationRecipe(modId("craft_pump_shotgun"), StationType.GUNSMITH_BENCH, EngramRegistry.INDUSTRIAL_FIREARMS, 0,
            List.of(new StationRecipe.IngredientEntry(modId("steel_barrel"), 2), new StationRecipe.IngredientEntry(mcId("iron_ingot"), 4), new StationRecipe.IngredientEntry(mcId("oak_planks"), 3)),
            modId("pump_shotgun"), 1));

        // === STAGE 2: FABRICATOR TIER 3 AMMO, WEAPONS, TURRET & ARMOR ===
        add(map, new StationRecipe(modId("ammo_9mm"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 20,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 6), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 2), new StationRecipe.IngredientEntry(mcId("iron_nugget"), 6)),
            modId("ammo_9mm"), 24));
        add(map, new StationRecipe(modId("ammo_556"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 30,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 8), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 3), new StationRecipe.IngredientEntry(mcId("iron_ingot"), 2)),
            modId("ammo_556"), 30));
        add(map, new StationRecipe(modId("ammo_50_mythril"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 50,
            List.of(new StationRecipe.IngredientEntry(modId("brass_casing"), 4), new StationRecipe.IngredientEntry(modId("mythril_ingot"), 1), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 2)),
            modId("ammo_50_mythril"), 10));
        add(map, new StationRecipe(modId("ammo_rocket"), StationType.FABRICATOR, EngramRegistry.HEAVY_ORDNANCE, 60,
            List.of(new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2), new StationRecipe.IngredientEntry(mcId("tnt"), 1), new StationRecipe.IngredientEntry(modId("smokeless_powder"), 4)),
            modId("rocket_ammo"), 2));

        add(map, new StationRecipe(modId("craft_tactical_pistol"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 80,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 1), new StationRecipe.IngredientEntry(modId("steel_barrel"), 1), new StationRecipe.IngredientEntry(modId("polymer"), 2)),
            modId("tactical_pistol"), 1));
        add(map, new StationRecipe(modId("craft_assault_rifle"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 120,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 1), new StationRecipe.IngredientEntry(modId("steel_barrel"), 2), new StationRecipe.IngredientEntry(modId("polymer"), 4), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2)),
            modId("assault_rifle"), 1));
        add(map, new StationRecipe(modId("craft_sniper_rifle"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 160,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 1), new StationRecipe.IngredientEntry(modId("steel_barrel"), 3), new StationRecipe.IngredientEntry(modId("advanced_optics"), 1), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 4)),
            modId("sniper_rifle"), 1));
        add(map, new StationRecipe(modId("craft_lmg"), StationType.FABRICATOR, EngramRegistry.TACTICAL_ARSENAL, 180,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 2), new StationRecipe.IngredientEntry(modId("steel_barrel"), 3), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 5), new StationRecipe.IngredientEntry(modId("polymer"), 4)),
            modId("lmg"), 1));
        add(map, new StationRecipe(modId("craft_rocket_launcher"), StationType.FABRICATOR, EngramRegistry.HEAVY_ORDNANCE, 200,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 1), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 8), new StationRecipe.IngredientEntry(modId("advanced_optics"), 1), new StationRecipe.IngredientEntry(modId("polymer"), 4)),
            modId("rocket_launcher"), 1));
        add(map, new StationRecipe(modId("craft_auto_turret"), StationType.FABRICATOR, EngramRegistry.AUTO_TURRET_DEFENSE, 220,
            List.of(new StationRecipe.IngredientEntry(modId("gun_receiver"), 2), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 6), new StationRecipe.IngredientEntry(modId("advanced_optics"), 1), new StationRecipe.IngredientEntry(mcId("redstone_block"), 2)),
            modId("auto_turret"), 1));

        // Tactical Kevlar Armor
        add(map, new StationRecipe(modId("craft_tactical_helmet"), StationType.FABRICATOR, EngramRegistry.POLYMER_REFINING, 40,
            List.of(new StationRecipe.IngredientEntry(modId("polymer"), 5), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2)), modId("tactical_helmet"), 1));
        add(map, new StationRecipe(modId("craft_tactical_chestplate"), StationType.FABRICATOR, EngramRegistry.POLYMER_REFINING, 60,
            List.of(new StationRecipe.IngredientEntry(modId("polymer"), 8), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 4)), modId("tactical_chestplate"), 1));
        add(map, new StationRecipe(modId("craft_tactical_leggings"), StationType.FABRICATOR, EngramRegistry.POLYMER_REFINING, 50,
            List.of(new StationRecipe.IngredientEntry(modId("polymer"), 7), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 3)), modId("tactical_leggings"), 1));
        add(map, new StationRecipe(modId("craft_tactical_boots"), StationType.FABRICATOR, EngramRegistry.POLYMER_REFINING, 40,
            List.of(new StationRecipe.IngredientEntry(modId("polymer"), 4), new StationRecipe.IngredientEntry(modId("tungsten_ingot"), 2)), modId("tactical_boots"), 1));

        // === STAGE 2: ARCANE REPLICATOR TIER 4 AMMO, WEAPONS & EXO ARMOR ===
        add(map, new StationRecipe(modId("ammo_mana_rod"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_TEK_ARSENAL, 60,
            List.of(new StationRecipe.IngredientEntry(modId("mythril_ingot"), 2), new StationRecipe.IngredientEntry(modId("mana_crystal"), 2)),
            modId("mana_rod"), 6));
        add(map, new StationRecipe(modId("ammo_plasma_cell"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_TEK_ARSENAL, 70,
            List.of(new StationRecipe.IngredientEntry(modId("mana_cell"), 1), new StationRecipe.IngredientEntry(modId("mythril_ingot"), 1)),
            modId("plasma_cell"), 4));
        add(map, new StationRecipe(modId("craft_mythril_railgun"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_TEK_ARSENAL, 350,
            List.of(new StationRecipe.IngredientEntry(modId("arcane_core"), 2), new StationRecipe.IngredientEntry(modId("mythril_ingot"), 8), new StationRecipe.IngredientEntry(modId("advanced_optics"), 1), new StationRecipe.IngredientEntry(modId("storm_dragon_heart"), 1)),
            modId("mythril_railgun"), 1));
        add(map, new StationRecipe(modId("craft_wyrm_plasma_cannon"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_TEK_ARSENAL, 350,
            List.of(new StationRecipe.IngredientEntry(modId("arcane_core"), 2), new StationRecipe.IngredientEntry(modId("mythril_ingot"), 6), new StationRecipe.IngredientEntry(modId("mana_cell"), 4), new StationRecipe.IngredientEntry(modId("fire_dragon_heart"), 1)),
            modId("wyrm_plasma_cannon"), 1));

        // Arcane Exo Armor
        add(map, new StationRecipe(modId("craft_arcane_exo_helmet"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_CORE_SYNTHESIS, 180,
            List.of(new StationRecipe.IngredientEntry(modId("mythril_ingot"), 5), new StationRecipe.IngredientEntry(modId("arcane_core"), 1), new StationRecipe.IngredientEntry(modId("mana_cell"), 1)), modId("arcane_exo_helmet"), 1));
        add(map, new StationRecipe(modId("craft_arcane_exo_chestplate"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_CORE_SYNTHESIS, 260,
            List.of(new StationRecipe.IngredientEntry(modId("mythril_ingot"), 8), new StationRecipe.IngredientEntry(modId("arcane_core"), 2), new StationRecipe.IngredientEntry(modId("mana_cell"), 2)), modId("arcane_exo_chestplate"), 1));
        add(map, new StationRecipe(modId("craft_arcane_exo_leggings"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_CORE_SYNTHESIS, 220,
            List.of(new StationRecipe.IngredientEntry(modId("mythril_ingot"), 7), new StationRecipe.IngredientEntry(modId("arcane_core"), 1), new StationRecipe.IngredientEntry(modId("mana_cell"), 2)), modId("arcane_exo_leggings"), 1));
        add(map, new StationRecipe(modId("craft_arcane_exo_boots"), StationType.ARCANE_REPLICATOR, EngramRegistry.ARCANE_CORE_SYNTHESIS, 160,
            List.of(new StationRecipe.IngredientEntry(modId("mythril_ingot"), 4), new StationRecipe.IngredientEntry(modId("arcane_core"), 1), new StationRecipe.IngredientEntry(modId("mana_cell"), 1)), modId("arcane_exo_boots"), 1));
        return map;
    }

    private static void add(Map<Identifier, StationRecipe> map, StationRecipe recipe) {
        map.put(recipe.id(), recipe);
    }

    public static void register() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return new Identifier(IronAndWyrmMod.MOD_ID, "station_recipes");
            }

            @Override
            public void reload(ResourceManager manager) {
                Map<Identifier, StationRecipe> staged = buildDefaults();
                Map<Identifier, Resource> resources = manager.findResources("station_recipes", path -> path.getPath().endsWith(".json"));
                for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
                    try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        StationRecipe parsed = parseJson(entry.getKey(), json);
                        staged.put(parsed.id(), parsed);
                    } catch (Exception e) {
                        IronAndWyrmMod.LOGGER.error("Failed to parse station recipe {}", entry.getKey(), e);
                    }
                }
                RECIPES = Collections.unmodifiableMap(staged);
                IronAndWyrmMod.LOGGER.info("Loaded {} crafting station recipes", staged.size());
            }
        });
    }

    public static StationRecipe parseJson(Identifier resourceId, JsonObject json) {
        String path = resourceId.getPath();
        String stripped = path.substring("station_recipes/".length(), path.length() - ".json".length());
        Identifier id = json.has("id")
            ? new Identifier(json.get("id").getAsString())
            : new Identifier(resourceId.getNamespace(), stripped);
        String rawStation = json.get("station").getAsString();
        StationType station = null;
        for (StationType candidate : StationType.values()) {
            if (candidate.getId().equalsIgnoreCase(rawStation)) {
                station = candidate;
                break;
            }
        }
        if (station == null) {
            throw new IllegalArgumentException("Unknown station '" + rawStation + "' for recipe " + id);
        }
        Identifier requiredEngram = json.has("required_engram") && !json.get("required_engram").isJsonNull()
            ? new Identifier(json.get("required_engram").getAsString())
            : null;
        int fuelCost = json.has("fuel_cost") ? json.get("fuel_cost").getAsInt() : 0;
        if (fuelCost < 0) {
            throw new IllegalArgumentException("fuel_cost must be >= 0 for recipe " + id);
        }
        List<StationRecipe.IngredientEntry> ingredients = new ArrayList<>();
        JsonArray arr = json.getAsJsonArray("ingredients");
        for (JsonElement el : arr) {
            JsonObject ing = el.getAsJsonObject();
            int count = ing.get("count").getAsInt();
            if (count <= 0) {
                throw new IllegalArgumentException("ingredient count must be > 0 for recipe " + id);
            }
            ingredients.add(new StationRecipe.IngredientEntry(
                new Identifier(ing.get("item").getAsString()),
                count
            ));
        }
        if (ingredients.isEmpty()) {
            throw new IllegalArgumentException("ingredients must not be empty for recipe " + id);
        }
        JsonObject out = json.getAsJsonObject("output");
        Identifier outputItem = new Identifier(out.get("item").getAsString());
        int outputCount = out.has("count") ? out.get("count").getAsInt() : 1;
        if (outputCount <= 0) {
            throw new IllegalArgumentException("output count must be > 0 for recipe " + id);
        }
        return new StationRecipe(id, station, requiredEngram, fuelCost, List.copyOf(ingredients), outputItem, outputCount);
    }

    public static Optional<StationRecipe> get(Identifier id) {
        return Optional.ofNullable(RECIPES.get(id));
    }

    public static Collection<StationRecipe> getAll() {
        return Collections.unmodifiableCollection(RECIPES.values());
    }

    public static List<StationRecipe> getForStation(StationType station) {
        return RECIPES.values().stream()
            .filter(r -> r.station() == station)
            .toList();
    }
}
