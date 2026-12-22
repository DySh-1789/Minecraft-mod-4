package com.dysh.ironandwyrm;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BestiaryRegistryTest {
    private static final List<String> GEO_MODELS = List.of(
        "dragon", "mountain_troll", "griffin", "ogre_brute", "arcane_golem", "wyvern", "dire_wolf"
    );

    private static final List<String> TEXTURES = List.of(
        "fire_dragon", "ice_dragon", "storm_dragon",
        "mountain_troll", "griffin", "ogre_brute", "arcane_golem", "wyvern", "dire_wolf"
    );

    @Test
    void dragonsTagIncludesAllStage4DragonsAndWyvern() throws Exception {
        String raw = Files.readString(Path.of("src/main/resources/data/iron_and_wyrm/tags/entity_types/dragons.json"));
        JsonObject obj = JsonParser.parseString(raw).getAsJsonObject();
        JsonArray values = obj.getAsJsonArray("values");
        List<String> ids = new java.util.ArrayList<>();
        values.forEach(el -> ids.add(el.getAsString()));

        assertTrue(ids.contains("minecraft:ender_dragon"));
        assertTrue(ids.contains("iron_and_wyrm:fire_dragon"));
        assertTrue(ids.contains("iron_and_wyrm:ice_dragon"));
        assertTrue(ids.contains("iron_and_wyrm:storm_dragon"));
        assertTrue(ids.contains("iron_and_wyrm:wyvern"));
    }

    @Test
    void allEntityGeckoLibAssetsExistAndParse() throws Exception {
        Path assets = Path.of("src/main/resources/assets/iron_and_wyrm");
        for (String name : GEO_MODELS) {
            Path geoPath = assets.resolve("geo/entity/" + name + ".geo.json");
            Path animPath = assets.resolve("animations/entity/" + name + ".animation.json");
            assertTrue(Files.exists(geoPath), "Missing geo model: " + geoPath);
            assertTrue(Files.exists(animPath), "Missing animation file: " + animPath);

            JsonObject geo = JsonParser.parseString(Files.readString(geoPath)).getAsJsonObject();
            assertEquals("1.12.0", geo.get("format_version").getAsString());
            JsonArray bones = geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
            boolean hasHead = false;
            for (int i = 0; i < bones.size(); i++) {
                if ("head".equals(bones.get(i).getAsJsonObject().get("name").getAsString())) {
                    hasHead = true;
                }
            }
            assertTrue(hasHead, name + ".geo.json must contain a head bone for DefaultedEntityGeoModel");

            JsonObject anim = JsonParser.parseString(Files.readString(animPath)).getAsJsonObject();
            assertTrue(anim.getAsJsonObject("animations").size() >= 1, name + " must define at least one animation");
        }
        for (String tex : TEXTURES) {
            Path texPath = assets.resolve("textures/entity/" + tex + ".png");
            assertTrue(Files.exists(texPath) && Files.size(texPath) > 64, "Missing or empty texture: " + texPath);
        }
    }

    @Test
    void entityAndSpawnEggLangKeysExistInBothLocales() throws Exception {
        List<String> requiredKeys = List.of(
            "entity.iron_and_wyrm.fire_dragon",
            "entity.iron_and_wyrm.ice_dragon",
            "entity.iron_and_wyrm.storm_dragon",
            "entity.iron_and_wyrm.mountain_troll",
            "entity.iron_and_wyrm.griffin",
            "entity.iron_and_wyrm.ogre_brute",
            "entity.iron_and_wyrm.arcane_golem",
            "entity.iron_and_wyrm.wyvern",
            "entity.iron_and_wyrm.dire_wolf",
            "item.iron_and_wyrm.fire_dragon_spawn_egg",
            "item.iron_and_wyrm.storm_dragon_spawn_egg",
            "message.iron_and_wyrm.dragon_knocked_down"
        );
        for (String locale : List.of("en_us.json", "ru_ru.json")) {
            JsonObject lang = JsonParser.parseString(
                Files.readString(Path.of("src/main/resources/assets/iron_and_wyrm/lang/" + locale))
            ).getAsJsonObject();
            for (String key : requiredKeys) {
                assertTrue(lang.has(key), "Missing key " + key + " in " + locale);
            }
        }
    }
}
