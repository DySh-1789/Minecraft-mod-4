package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.worldgen.structure.StructureValidationMath;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validates all Stage 6 .nbt templates, worldgen JSON cross-references, loot tables,
 * DATA-mode NPC spawn markers, vertical clearance, hanging lantern support, foundations,
 * Jigsaw pools, slope math, and absence of baked raw entities.
 */
class StructureNbtValidationTest {
    private static final Path DATA_ROOT = Path.of("src/main/resources/data/iron_and_wyrm");
    private static final Path MOD_BLOCKS_JAVA = Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModBlocks.java");
    private static final Path MOD_ENTITIES_JAVA = Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModEntities.java");
    private static final Path MOD_ITEMS_JAVA = Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModItems.java");
    private static final int EXPECTED_DATA_VERSION = 3700; // Minecraft 1.20.4
    private static final int MAX_JIGSAW_SIZE = 7;

    private record BlockCell(String name, Map<String, String> props) {}

    @Test
    void terracedSlopeMathAndDataParserWorkCorrectly() {
        assertEquals(0, StructureValidationMath.computeSlope(new int[]{70, 70, 70}));
        assertEquals(6, StructureValidationMath.computeSlope(new int[]{68, 72, 74, 70}));
        assertTrue(StructureValidationMath.isSlopeAcceptable(new int[]{68, 72, 74}, 6));
        assertFalse(StructureValidationMath.isSlopeAcceptable(new int[]{60, 75}, 8));
        assertFalse(StructureValidationMath.isSlopeAcceptable(new int[]{}, 8));
        assertFalse(StructureValidationMath.isSlopeAcceptable(new int[]{65}, -1));

        assertEquals(Optional.of("human_gunsmith"),
                StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/human_gunsmith"));
        assertEquals(Optional.of("orc_warlord"),
                StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/orc_warlord"));
        assertTrue(StructureValidationMath.parseSpawnEntityPath(null).isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("minecraft:villager").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/Invalid Upper").isEmpty());
        // M6-5 traversal & slash hardening
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/../foo").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn//orc_grunt").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/a/b").isEmpty());
        assertTrue(StructureValidationMath.parseSpawnEntityPath("iron_and_wyrm:spawn/a.").isEmpty());
    }

    @Test
    void allNbtTemplatesAreValidHaveFoundationsClearanceAndNoBakedEntities() throws IOException {
        Set<String> registeredBlocks = extractRegexSet(MOD_BLOCKS_JAVA, "register\\(\"([^\"]+)\"");
        Set<String> registeredEntities = extractRegexSet(MOD_ENTITIES_JAVA,
                "(?:new Identifier\\(IronAndWyrmMod\\.MOD_ID,\\s*\"([^\"]+)\"\\)|registerNpc\\(\"([^\"]+)\")");
        Set<String> registeredItems = extractRegexSet(MOD_ITEMS_JAVA, "register\\(\"([^\"]+)\"");

        Path structuresDir = DATA_ROOT.resolve("structures");
        assertTrue(Files.isDirectory(structuresDir), "structures directory must exist");

        List<Path> nbts;
        try (Stream<Path> s = Files.walk(structuresDir)) {
            nbts = s.filter(p -> p.toString().endsWith(".nbt")).sorted().toList();
        }
        assertTrue(nbts.size() >= 30, "Expected at least 30 .nbt structure templates, got " + nbts.size());

        int totalSpawnMarkers = 0;
        int totalChests = 0;
        int totalJigsaws = 0;

        for (Path nbtPath : nbts) {
            NbtCompound root = NbtIo.readCompressed(nbtPath, NbtSizeTracker.ofUnlimitedBytes());
            String label = structuresDir.relativize(nbtPath).toString();

            assertEquals(EXPECTED_DATA_VERSION, root.getInt("DataVersion"),
                    label + " must target Minecraft 1.20.4 (DataVersion 3700)");

            NbtList size = root.getList("size", NbtElement.INT_TYPE);
            assertEquals(3, size.size(), label + " must have 3D size");
            int sx = size.getInt(0), sy = size.getInt(1), sz = size.getInt(2);
            assertTrue(sx > 0 && sy > 0 && sz > 0 && sx <= 48 && sy <= 48 && sz <= 48,
                    label + " dimensions must be within 1..48");

            // Crucial rule: zero baked raw entities in .nbt files
            NbtList entities = root.getList("entities", NbtElement.COMPOUND_TYPE);
            assertEquals(0, entities.size(), label + " must NOT contain baked raw entities");

            // Validate palette references
            NbtList palette = root.getList("palette", NbtElement.COMPOUND_TYPE);
            assertFalse(palette.isEmpty(), label + " must have a non-empty palette");
            BlockCell[] paletteCells = new BlockCell[palette.size()];
            for (int i = 0; i < palette.size(); i++) {
                NbtCompound pEntry = palette.getCompound(i);
                String blockName = pEntry.getString("Name");
                if (blockName.startsWith("iron_and_wyrm:")) {
                    String path = blockName.substring("iron_and_wyrm:".length());
                    assertTrue(registeredBlocks.contains(path),
                            label + " references unknown block " + blockName);
                }
                Map<String, String> props = new HashMap<>();
                if (pEntry.contains("Properties", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound propTag = pEntry.getCompound("Properties");
                    for (String k : propTag.getKeys()) {
                        props.put(k, propTag.getString(k));
                    }
                }
                paletteCells[i] = new BlockCell(blockName, props);
            }

            // Index all blocks, check bounds, palette index, duplicates, foundations
            NbtList blocks = root.getList("blocks", NbtElement.COMPOUND_TYPE);
            Map<String, BlockCell> grid = new HashMap<>();
            boolean[] hasY = new boolean[4];

            for (int i = 0; i < blocks.size(); i++) {
                NbtCompound b = blocks.getCompound(i);
                NbtList pos = b.getList("pos", NbtElement.INT_TYPE);
                int x = pos.getInt(0), y = pos.getInt(1), z = pos.getInt(2);
                assertTrue(x >= 0 && x < sx && y >= 0 && y < sy && z >= 0 && z < sz,
                        label + " has out-of-bounds block at " + x + "," + y + "," + z);
                int stateIdx = b.getInt("state");
                assertTrue(stateIdx >= 0 && stateIdx < paletteCells.length,
                        label + " has invalid palette index " + stateIdx);
                String key = x + "," + y + "," + z;
                assertNull(grid.put(key, paletteCells[stateIdx]),
                        label + " has duplicate block at " + key);
                if (y < 4) {
                    hasY[y] = true;
                }
            }
            for (int y = 0; y < 4; y++) {
                assertTrue(hasY[y], label + " is missing foundation layer at y=" + y);
            }

            // Validate hanging lanterns, DATA spawn clearance, jigsaw pools, and chest loot tables
            for (int i = 0; i < blocks.size(); i++) {
                NbtCompound b = blocks.getCompound(i);
                NbtList pos = b.getList("pos", NbtElement.INT_TYPE);
                int x = pos.getInt(0), y = pos.getInt(1), z = pos.getInt(2);
                BlockCell cell = paletteCells[b.getInt("state")];

                if ((cell.name().equals("minecraft:lantern") || cell.name().equals("minecraft:soul_lantern"))
                        && "true".equals(cell.props().get("hanging"))) {
                    BlockCell above = grid.get(x + "," + (y + 1) + "," + z);
                    assertNotNull(above, label + " hanging lantern has no support above at " + x + "," + y + "," + z);
                    assertNotEquals("minecraft:air", above.name(),
                            label + " hanging lantern floats under air at " + x + "," + y + "," + z);
                }

                if (b.contains("nbt", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound tileNbt = b.getCompound("nbt");
                    String tileId = tileNbt.getString("id");
                    if ("minecraft:structure_block".equals(tileId) && "DATA".equals(tileNbt.getString("mode"))) {
                        String metadata = tileNbt.getString("metadata");
                        Optional<String> parsed = StructureValidationMath.parseSpawnEntityPath(metadata);
                        assertTrue(parsed.isPresent(), label + " has invalid DATA marker: " + metadata);
                        String entityPath = parsed.get();
                        assertTrue(registeredEntities.contains(entityPath),
                                label + " DATA marker references unknown entity: " + entityPath);

                        // M6-6: verify vertical hitbox clearance above DATA spawn marker (at least 3 blocks for orcs/bosses, 2 for humans/elves)
                        int requiredClearance = (entityPath.startsWith("orc_") || entityPath.endsWith("_dragon")
                                || entityPath.equals("arcane_golem") || entityPath.equals("wyvern")) ? 3 : 2;
                        for (int dy = 1; dy < requiredClearance; dy++) {
                            BlockCell head = grid.get(x + "," + (y + dy) + "," + z);
                            assertTrue(head == null || head.name().equals("minecraft:air"),
                                    label + " DATA marker " + entityPath + " clips into "
                                            + (head == null ? "null" : head.name()) + " at " + x + "," + (y + dy) + "," + z);
                        }
                        totalSpawnMarkers++;
                    } else if ("minecraft:jigsaw".equals(tileId)) {
                        String pool = tileNbt.getString("pool");
                        if (!"minecraft:empty".equals(pool)) {
                            assertTrue(pool.startsWith("iron_and_wyrm:"), label + " unexpected jigsaw pool: " + pool);
                            String poolRel = pool.substring("iron_and_wyrm:".length()) + ".json";
                            assertTrue(Files.isRegularFile(DATA_ROOT.resolve("worldgen/template_pool").resolve(poolRel)),
                                    label + " jigsaw references missing template_pool: " + poolRel);
                        }
                        totalJigsaws++;
                    } else if ("minecraft:chest".equals(tileId) && tileNbt.contains("LootTable")) {
                        String loot = tileNbt.getString("LootTable");
                        assertTrue(loot.startsWith("iron_and_wyrm:chests/"),
                                label + " chest loot table must be namespaced: " + loot);
                        String lootRel = loot.substring("iron_and_wyrm:".length()) + ".json";
                        assertTrue(Files.isRegularFile(DATA_ROOT.resolve("loot_tables").resolve(lootRel)),
                                label + " missing chest loot table JSON: " + lootRel);
                        totalChests++;
                    }
                }
            }
        }

        // Validate all chest loot tables have explicit minecraft:uniform and valid item IDs
        Path lootDir = DATA_ROOT.resolve("loot_tables/chests");
        try (Stream<Path> s = Files.list(lootDir)) {
            for (Path lf : s.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject obj = readJson(lf);
                for (JsonElement pe : obj.getAsJsonArray("pools")) {
                    JsonObject pool = pe.getAsJsonObject();
                    assertEquals("minecraft:uniform", pool.getAsJsonObject("rolls").get("type").getAsString(),
                            lf.getFileName() + " rolls must specify minecraft:uniform");
                    for (JsonElement ee : pool.getAsJsonArray("entries")) {
                        JsonObject entry = ee.getAsJsonObject();
                        String itemName = entry.get("name").getAsString();
                        if (itemName.startsWith("iron_and_wyrm:")) {
                            String itemPath = itemName.substring("iron_and_wyrm:".length());
                            assertTrue(registeredItems.contains(itemPath),
                                    lf.getFileName() + " references unknown mod item: " + itemName);
                        }
                        if (entry.has("functions")) {
                            for (JsonElement fe : entry.getAsJsonArray("functions")) {
                                JsonObject fn = fe.getAsJsonObject();
                                if ("minecraft:set_count".equals(fn.get("function").getAsString())) {
                                    assertEquals("minecraft:uniform",
                                            fn.getAsJsonObject("count").get("type").getAsString(),
                                            lf.getFileName() + " set_count must specify minecraft:uniform");
                                }
                            }
                        }
                    }
                }
            }
        }

        assertTrue(totalSpawnMarkers >= 50, "Expected rich NPC/boss DATA spawn coverage, got " + totalSpawnMarkers);
        assertTrue(totalChests >= 20, "Expected loot chests across structures, got " + totalChests);
        assertTrue(totalJigsaws >= 50, "Expected Jigsaw connectors across structures, got " + totalJigsaws);
    }

    @Test
    void allWorldgenStructureCrossReferencesAreValid() throws IOException {
        Path structDir = DATA_ROOT.resolve("worldgen/structure");
        List<Path> structFiles;
        try (Stream<Path> s = Files.list(structDir)) {
            structFiles = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        assertEquals(13, structFiles.size(),
                "Expected all 13 structures (3 villages, 3 castles, 3 cities, 1 obelisk, 3 biome-locked dragon lairs)");

        Set<String> declaredStructures = new HashSet<>();
        for (Path f : structFiles) {
            declaredStructures.add("iron_and_wyrm:" + f.getFileName().toString().replace(".json", ""));
            JsonObject obj = readJson(f);
            assertEquals("iron_and_wyrm:terraced_jigsaw", obj.get("type").getAsString(),
                    f.getFileName() + " must use iron_and_wyrm:terraced_jigsaw");
            int size = obj.get("size").getAsInt();
            assertTrue(size >= 1 && size <= MAX_JIGSAW_SIZE,
                    f.getFileName() + " has out-of-range Jigsaw size: " + size);
            int maxDist = obj.get("max_distance_from_center").getAsInt();
            assertTrue(maxDist + 12 <= 128,
                    f.getFileName() + " exceeds terrain_adaptation border safety limit");

            String poolId = obj.get("start_pool").getAsString().replace("iron_and_wyrm:", "");
            assertTrue(Files.isRegularFile(DATA_ROOT.resolve("worldgen/template_pool/" + poolId + ".json")),
                    f.getFileName() + " references missing start_pool: " + poolId);

            String biomeTag = obj.get("biomes").getAsString();
            assertTrue(biomeTag.startsWith("#iron_and_wyrm:"), f.getFileName() + " must reference mod biome tag");
            String tagRel = biomeTag.substring("#iron_and_wyrm:".length()) + ".json";
            assertTrue(Files.isRegularFile(DATA_ROOT.resolve("tags/worldgen/biome/" + tagRel)),
                    f.getFileName() + " missing biome tag: " + tagRel);
        }

        // Validate processor lists
        Path procDir = DATA_ROOT.resolve("worldgen/processor_list");
        try (Stream<Path> s = Files.list(procDir)) {
            for (Path pf : s.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject obj = readJson(pf);
                JsonArray procs = obj.getAsJsonArray("processors");
                assertFalse(procs.isEmpty(), pf.getFileName() + " must have at least one processor");
                for (JsonElement pe : procs) {
                    assertTrue(pe.getAsJsonObject().has("processor_type"),
                            pf.getFileName() + " entry missing processor_type");
                }
            }
        }

        // Validate template pools -> .nbt files + processor lists
        Path poolDir = DATA_ROOT.resolve("worldgen/template_pool");
        try (Stream<Path> s = Files.walk(poolDir)) {
            for (Path f : s.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject obj = readJson(f);
                JsonArray elems = obj.getAsJsonArray("elements");
                assertFalse(elems.isEmpty(), f + " must have at least one element");
                for (JsonElement je : elems) {
                    JsonObject elem = je.getAsJsonObject().getAsJsonObject("element");
                    String loc = elem.get("location").getAsString().replace("iron_and_wyrm:", "");
                    assertTrue(Files.isRegularFile(DATA_ROOT.resolve("structures/" + loc + ".nbt")),
                            f + " references missing .nbt template: " + loc);
                    String proc = elem.get("processors").getAsString().replace("iron_and_wyrm:", "");
                    assertTrue(Files.isRegularFile(DATA_ROOT.resolve("worldgen/processor_list/" + proc + ".json")),
                            f + " references missing processor_list: " + proc);
                }
            }
        }

        // Validate structure sets have unique salts, valid structure references, and valid exclusion_zones
        Path setDir = DATA_ROOT.resolve("worldgen/structure_set");
        Set<String> declaredSets = new HashSet<>();
        List<Path> setFiles;
        try (Stream<Path> s = Files.list(setDir)) {
            setFiles = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        for (Path f : setFiles) {
            declaredSets.add("iron_and_wyrm:" + f.getFileName().toString().replace(".json", ""));
        }

        Set<Integer> salts = new HashSet<>();
        for (Path f : setFiles) {
            JsonObject obj = readJson(f);
            JsonObject placement = obj.getAsJsonObject("placement");
            int salt = placement.get("salt").getAsInt();
            assertTrue(salts.add(salt), "Duplicate structure_set salt: " + salt);
            if (placement.has("exclusion_zone")) {
                JsonObject ez = placement.getAsJsonObject("exclusion_zone");
                String other = ez.get("other_set").getAsString();
                assertTrue(declaredSets.contains(other), f.getFileName() + " exclusion_zone references unknown set: " + other);
                int cc = ez.get("chunk_count").getAsInt();
                assertTrue(cc >= 1 && cc <= 16, f.getFileName() + " exclusion_zone chunk_count out of range 1..16: " + cc);
            }
            for (JsonElement je : obj.getAsJsonArray("structures")) {
                String sid = je.getAsJsonObject().get("structure").getAsString();
                assertTrue(declaredStructures.contains(sid), f.getFileName() + " references unknown structure: " + sid);
            }
        }
    }

    private static JsonObject readJson(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }

    private static Set<String> extractRegexSet(Path file, String regex) throws IOException {
        String content = Files.readString(file);
        Matcher m = Pattern.compile(regex).matcher(content);
        Set<String> result = new HashSet<>();
        while (m.find()) {
            for (int g = 1; g <= m.groupCount(); g++) {
                if (m.group(g) != null) {
                    result.add(m.group(g));
                    break;
                }
            }
        }
        return result;
    }
}
