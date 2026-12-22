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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validates all Stage 6 .nbt templates, worldgen JSON cross-references, loot tables,
 * DATA-mode NPC spawn markers, foundations, slope math, and absence of baked raw entities.
 */
class StructureNbtValidationTest {
    private static final Path DATA_ROOT = Path.of("src/main/resources/data/iron_and_wyrm");
    private static final Path MOD_BLOCKS_JAVA = Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModBlocks.java");
    private static final Path MOD_ENTITIES_JAVA = Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModEntities.java");
    private static final int EXPECTED_DATA_VERSION = 3700; // Minecraft 1.20.4
    private static final int MAX_JIGSAW_SIZE = 7;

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
    }

    @Test
    void allNbtTemplatesAreValidHaveFoundationsAndNoBakedEntities() throws IOException {
        Set<String> registeredBlocks = extractRegexSet(MOD_BLOCKS_JAVA, "register\\(\"([^\"]+)\"");
        Set<String> registeredEntities = extractRegexSet(MOD_ENTITIES_JAVA,
                "(?:new Identifier\\(IronAndWyrmMod\\.MOD_ID,\\s*\"([^\"]+)\"\\)|registerNpc\\(\"([^\"]+)\")");

        Path structuresDir = DATA_ROOT.resolve("structures");
        assertTrue(Files.isDirectory(structuresDir), "structures directory must exist");

        List<Path> nbts;
        try (Stream<Path> s = Files.walk(structuresDir)) {
            nbts = s.filter(p -> p.toString().endsWith(".nbt")).sorted().toList();
        }
        assertTrue(nbts.size() >= 30, "Expected at least 30 .nbt structure templates, got " + nbts.size());

        int totalSpawnMarkers = 0;
        int totalChests = 0;

        for (Path nbtPath : nbts) {
            NbtCompound root = NbtIo.readCompressed(nbtPath, NbtSizeTracker.ofUnlimitedBytes());
            String label = structuresDir.relativize(nbtPath).toString();

            assertEquals(EXPECTED_DATA_VERSION, root.getInt("DataVersion"),
                    label + " must target Minecraft 1.20.4 (DataVersion 3700)");

            NbtList size = root.getList("size", NbtElement.INT_TYPE);
            assertEquals(3, size.size(), label + " must have 3D size");
            assertTrue(size.getInt(0) > 0 && size.getInt(1) > 0 && size.getInt(2) > 0,
                    label + " must have positive dimensions");

            // Crucial rule: zero baked raw entities in .nbt files
            NbtList entities = root.getList("entities", NbtElement.COMPOUND_TYPE);
            assertEquals(0, entities.size(), label + " must NOT contain baked raw entities");

            // Validate palette references
            NbtList palette = root.getList("palette", NbtElement.COMPOUND_TYPE);
            assertFalse(palette.isEmpty(), label + " must have a non-empty palette");
            for (int i = 0; i < palette.size(); i++) {
                String blockName = palette.getCompound(i).getString("Name");
                if (blockName.startsWith("iron_and_wyrm:")) {
                    String path = blockName.substring("iron_and_wyrm:".length());
                    assertTrue(registeredBlocks.contains(path),
                            label + " references unknown block " + blockName);
                }
            }

            // Validate foundation depth (y = 0, 1, 2, 3 must all be populated), DATA spawn blocks, and chest loot tables
            NbtList blocks = root.getList("blocks", NbtElement.COMPOUND_TYPE);
            boolean[] hasY = new boolean[4];
            for (int i = 0; i < blocks.size(); i++) {
                NbtCompound b = blocks.getCompound(i);
                NbtList pos = b.getList("pos", NbtElement.INT_TYPE);
                int y = pos.getInt(1);
                if (y >= 0 && y < 4) {
                    hasY[y] = true;
                }
                if (b.contains("nbt", NbtElement.COMPOUND_TYPE)) {
                    NbtCompound tileNbt = b.getCompound("nbt");
                    String tileId = tileNbt.getString("id");
                    if ("minecraft:structure_block".equals(tileId) && "DATA".equals(tileNbt.getString("mode"))) {
                        String metadata = tileNbt.getString("metadata");
                        Optional<String> parsed = StructureValidationMath.parseSpawnEntityPath(metadata);
                        assertTrue(parsed.isPresent(), label + " has invalid DATA marker: " + metadata);
                        assertTrue(registeredEntities.contains(parsed.get()),
                                label + " DATA marker references unknown entity: " + parsed.get());
                        totalSpawnMarkers++;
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
            for (int y = 0; y < 4; y++) {
                assertTrue(hasY[y], label + " is missing foundation layer at y=" + y);
            }
        }

        assertTrue(totalSpawnMarkers >= 50, "Expected rich NPC/boss DATA spawn coverage, got " + totalSpawnMarkers);
        assertTrue(totalChests >= 20, "Expected loot chests across structures, got " + totalChests);
    }

    @Test
    void allWorldgenStructureCrossReferencesAreValid() throws IOException {
        Path structDir = DATA_ROOT.resolve("worldgen/structure");
        List<Path> structFiles;
        try (Stream<Path> s = Files.list(structDir)) {
            structFiles = s.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
        assertEquals(11, structFiles.size(), "Expected all 11 structures (3 villages, 3 castles, 3 cities, 2 POIs)");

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

        // Validate structure sets have unique salts & valid structure references
        Path setDir = DATA_ROOT.resolve("worldgen/structure_set");
        Set<Integer> salts = new HashSet<>();
        try (Stream<Path> s = Files.list(setDir)) {
            for (Path f : s.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject obj = readJson(f);
                int salt = obj.getAsJsonObject("placement").get("salt").getAsInt();
                assertTrue(salts.add(salt), "Duplicate structure_set salt: " + salt);
                for (JsonElement je : obj.getAsJsonArray("structures")) {
                    String sid = je.getAsJsonObject().get("structure").getAsString();
                    assertTrue(declaredStructures.contains(sid), f.getFileName() + " references unknown structure: " + sid);
                }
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
