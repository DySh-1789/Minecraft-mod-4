package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.item.armor.ModArmorMaterials;
import com.dysh.ironandwyrm.recipe.StationRecipe;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticsMath;
import net.minecraft.item.ArmorItem;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AuditRegressionTest {
    @Test
    void armorMaterialSlotsHaveChestplateStrongerThanLeggingsAndBoots() {
        for (ModArmorMaterials mat : ModArmorMaterials.values()) {
            int helmetProt = mat.getProtection(ArmorItem.Type.HELMET);
            int chestProt = mat.getProtection(ArmorItem.Type.CHESTPLATE);
            int legsProt = mat.getProtection(ArmorItem.Type.LEGGINGS);
            int bootsProt = mat.getProtection(ArmorItem.Type.BOOTS);

            assertTrue(chestProt > legsProt, mat.name() + " chestplate must exceed leggings protection");
            assertTrue(legsProt > helmetProt && legsProt > bootsProt, mat.name() + " leggings must exceed helmet/boots");

            assertTrue(mat.getDurability(ArmorItem.Type.CHESTPLATE) > mat.getDurability(ArmorItem.Type.LEGGINGS));
            assertTrue(mat.getDurability(ArmorItem.Type.LEGGINGS) > mat.getDurability(ArmorItem.Type.BOOTS));
            assertTrue(mat.getDurability(ArmorItem.Type.BOOTS) > mat.getDurability(ArmorItem.Type.HELMET));
        }
    }

    @Test
    void arcaneReplicatorDoesNotRequireManaCell() {
        StationRecipeManager.registerDefaults();
        StationRecipe replicator = StationRecipeManager.get(new Identifier("iron_and_wyrm", "fabricator_arcane_replicator")).orElseThrow();
        boolean usesManaCell = replicator.ingredients().stream()
            .anyMatch(i -> i.itemId().equals(new Identifier("iron_and_wyrm", "mana_cell")));
        assertFalse(usesManaCell, "Arcane Replicator recipe must NOT require mana_cell (softlock cycle)");
    }

    @Test
    void configSanitizesNaNAndOutOfBoundsValues() {
        ModConfig bad = new ModConfig();
        bad.firearmDamageMultiplier = Double.NaN;
        bad.techXpMultiplier = -5.0;
        bad.terrablenderRegionWeight = 999;
        ModConfig.sanitize(bad);

        assertEquals(1.0, bad.firearmDamageMultiplier);
        assertEquals(1.0, bad.techXpMultiplier);
        assertEquals(8, bad.terrablenderRegionWeight);
    }

    @Test
    void ballisticsMathHandlesNaNAndCircularSpread() {
        assertEquals(0.0f, BallisticsMath.computeEffectiveDamage(Float.NaN, 10, 20, 40, 10, 0.5f, false, 1.5f, 1.0f));
        assertEquals(1.0, BallisticsMath.computeFalloff(Double.NaN, 20, 40));

        // Maximum spread at radius=1.0 should match tan(spreadDegrees) regardless of angle (circular cone, not sqrt(2) square)
        double[] corner = BallisticsMath.applySpread(0, 0, 1, 10.0f, 1.0, 0.125); // 45 degrees angle
        double lateral = Math.hypot(corner[0], corner[1]) / corner[2];
        assertEquals(Math.tan(Math.toRadians(10.0)), lateral, 1e-6);
    }

    @Test
    void damageTypeAndEntityTagResourcesExist() {
        assertTrue(Files.exists(Path.of("src/main/resources/data/iron_and_wyrm/damage_type/ballistic.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/minecraft/tags/damage_type/bypasses_armor.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/iron_and_wyrm/tags/entity_types/dragons.json")));
    }

    @Test
    void modPacketsHasNoClientImports() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/network/ModPackets.java"));
        assertFalse(src.contains("ClientPlayNetworking"), "ModPackets must not import ClientPlayNetworking");
        assertFalse(src.contains("com.dysh.ironandwyrm.client"), "ModPackets must not import client package");

        String gunSrc = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/weapon/AbstractFirearmItem.java"));
        assertFalse(gunSrc.contains("FirearmGeoRenderer"), "AbstractFirearmItem must not import FirearmGeoRenderer");
        assertFalse(gunSrc.contains("BuiltinModelItemRenderer"), "AbstractFirearmItem must not import BuiltinModelItemRenderer");
    }

    @Test
    void stationRecipeManagerRejectsNegativeFuelAndZeroOutput() {
        com.google.gson.JsonObject badFuel = com.google.gson.JsonParser.parseString("""
            {"station":"fabricator","fuel_cost":-10,"ingredients":[{"item":"minecraft:iron_ingot","count":1}],"output":{"item":"minecraft:iron_block","count":1}}
            """).getAsJsonObject();
        assertThrows(IllegalArgumentException.class, () ->
            com.dysh.ironandwyrm.recipe.StationRecipeManager.parseJson(new Identifier("iron_and_wyrm", "station_recipes/bad_fuel.json"), badFuel)
        );

        com.google.gson.JsonObject zeroOut = com.google.gson.JsonParser.parseString("""
            {"station":"gunsmith_bench","fuel_cost":0,"ingredients":[{"item":"minecraft:iron_ingot","count":1}],"output":{"item":"minecraft:iron_nugget","count":0}}
            """).getAsJsonObject();
        assertThrows(IllegalArgumentException.class, () ->
            com.dysh.ironandwyrm.recipe.StationRecipeManager.parseJson(new Identifier("iron_and_wyrm", "station_recipes/zero_out.json"), zeroOut)
        );
    }

    @Test
    void stage4AuditGuardsRemainIntact() throws Exception {
        // H-5: no BlockPos.iterate in StormDragonEntity or DragonBreathEntity
        String storm = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/entity/creature/dragon/StormDragonEntity.java"));
        String breath = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/entity/projectile/DragonBreathEntity.java"));
        assertFalse(storm.contains("BlockPos.iterate"), "StormDragonEntity must use loaded-chunk BE scan");
        assertFalse(breath.contains("BlockPos.iterate"), "DragonBreathEntity must use loaded-chunk BE scan");

        // C-1 / H-1: shield excludes DoT & guards reentrancy
        String exo = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/item/armor/ArcaneExoArmorItem.java"));
        assertTrue(exo.contains("shouldShieldAbsorb"), "ArcaneExoArmorItem must filter non-shieldable damage");
        assertTrue(exo.contains("REENTRANT_REMAINDER"), "ArcaneExoArmorItem must guard reentrant remainder damage");

        // H-2: ModDamageTypes must not call unsafe entryOf(BALLISTIC)
        String dmgTypes = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/registry/ModDamageTypes.java"));
        assertFalse(dmgTypes.contains("entryOf(BALLISTIC)"), "ModDamageTypes must use safe getEntry fallback");

        // M-11: DragonGeoRenderer must not override jaw bone against animation JSON
        String renderer = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/client/render/DragonGeoRenderer.java"));
        assertFalse(renderer.contains("getBone(\"jaw\")"), "DragonGeoRenderer must not conflict with dragon.animation.json jaw rotation");

        // Low: BallisticsMath NaN range & >= 90 deg spread clamp
        assertEquals(1.0, BallisticsMath.computeFalloff(15.0, Double.NaN, 40.0));
        double[] spread = BallisticsMath.applySpread(0, 0, 1, 130.0f, 1.0, 0.0);
        assertTrue(spread[2] > 0.0, "Clamped spread must never flip ray backward");
    }

    @Test
    void ballisticDeathMessagesExistInBothLocales() throws Exception {
        for (String locale : java.util.List.of("en_us.json", "ru_ru.json")) {
            com.google.gson.JsonObject lang = com.google.gson.JsonParser.parseString(
                Files.readString(Path.of("src/main/resources/assets/iron_and_wyrm/lang/" + locale))
            ).getAsJsonObject();
            assertTrue(lang.has("death.attack.iron_and_wyrm.ballistic"), locale + " missing ballistic death message");
            assertTrue(lang.has("death.attack.iron_and_wyrm.ballistic.player"), locale + " missing ballistic.player death message");
            assertTrue(lang.has("death.attack.iron_and_wyrm.ballistic.item"), locale + " missing ballistic.item death message");
        }
    }

    @Test
    void stage5AuditGuardsAndBehavioralChecks() throws Exception {
        // Behavioral: StationRecipe compact constructor rejects bad args directly
        assertThrows(IllegalArgumentException.class, () ->
            new StationRecipe(new Identifier("iron_and_wyrm", "t"), com.dysh.ironandwyrm.recipe.StationType.FABRICATOR,
                null, -1, java.util.List.of(new StationRecipe.IngredientEntry(new Identifier("minecraft", "iron_ingot"), 1)),
                new Identifier("minecraft", "iron_block"), 1)
        );
        assertThrows(IllegalArgumentException.class, () ->
            new StationRecipe(new Identifier("iron_and_wyrm", "t2"), com.dysh.ironandwyrm.recipe.StationType.FABRICATOR,
                null, 0, java.util.List.of(), new Identifier("minecraft", "iron_block"), 1)
        );

        // Behavioral: BallisticsMath returns 0.0f when bonusMult == 0.0f
        assertEquals(0.0f, BallisticsMath.computeEffectiveDamage(20.0f, 10.0, 20.0, 40.0, 0.0, 0.0f, false, 1.5f, 0.0f));
        assertEquals(0.0f, BallisticsMath.computePartDamage(20.0f, 10.0, 20.0, 40.0, 0.0, 0.0f, 2.0f, 0.0f));

        // Behavioral: contract_complete carries %4$s Elves bonus in both locales
        for (String locale : java.util.List.of("en_us.json", "ru_ru.json")) {
            com.google.gson.JsonObject lang = com.google.gson.JsonParser.parseString(
                Files.readString(Path.of("src/main/resources/assets/iron_and_wyrm/lang/" + locale))
            ).getAsJsonObject();
            assertTrue(lang.get("message.iron_and_wyrm.contract_complete").getAsString().contains("%4$s"),
                locale + " contract_complete must include Elves bonus %4$s");
        }

        // H-5: ClientTracerManager dispatches addParticle onto main client thread
        String tracer = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/client/ClientTracerManager.java"));
        assertTrue(tracer.contains("client.execute("), "ClientTracerManager must dispatch addParticle on main client thread");

        // M-4: C2S Identifier packets use bounded readString + tryParse
        String craftPkt = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/network/packet/CraftStationRecipePacket.java"));
        String unlockPkt = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/network/packet/UnlockEngramPacket.java"));
        assertFalse(craftPkt.contains("readIdentifier()"));
        assertFalse(unlockPkt.contains("readIdentifier()"));

        // H-2 & M-7: FactionBoltEntity handles DamageTargetPart and persists BoltFaction
        String bolt = Files.readString(Path.of("src/main/java/com/dysh/ironandwyrm/entity/projectile/FactionBoltEntity.java"));
        assertTrue(bolt.contains("DamageTargetPart"));
        assertTrue(bolt.contains("BoltFaction"));
    }
}
