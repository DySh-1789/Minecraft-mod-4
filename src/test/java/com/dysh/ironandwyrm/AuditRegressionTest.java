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
}
