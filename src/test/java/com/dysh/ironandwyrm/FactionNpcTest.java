package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionRank;
import com.dysh.ironandwyrm.faction.HunterContractData;
import com.dysh.ironandwyrm.faction.HunterContractManager;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactionNpcTest {
    private static final List<String> ALL_NPCS = List.of(
        "elf_citizen", "elf_archer", "elf_mage",
        "human_citizen", "human_guard", "human_gunsmith",
        "orc_grunt", "orc_berserker", "orc_shaman", "orc_warlord"
    );

    @Test
    void diplomacyMatrixMatchesSpec() {
        assertFalse(FactionDiplomacy.areEnemies(FactionId.HUMANS, FactionId.ELVES));
        assertFalse(FactionDiplomacy.areEnemies(FactionId.HUMANS, FactionId.HUMANS));
        assertTrue(FactionDiplomacy.areEnemies(FactionId.HUMANS, FactionId.ORCS));
        assertTrue(FactionDiplomacy.areEnemies(FactionId.ELVES, FactionId.ORCS));
        assertFalse(FactionDiplomacy.areEnemies(FactionId.ORCS, FactionId.ORCS));
    }

    @Test
    void tradeDiscountsAndKillDeltasWork() {
        assertFalse(FactionDiplomacy.canTradeWithRank(FactionRank.HOSTILE));
        assertTrue(FactionDiplomacy.canTradeWithRank(FactionRank.NEUTRAL));
        assertTrue(FactionDiplomacy.getPriceMultiplier(FactionRank.HERO) < FactionDiplomacy.getPriceMultiplier(FactionRank.ALLY));
        assertTrue(FactionDiplomacy.getPriceMultiplier(FactionRank.ALLY) < FactionDiplomacy.getPriceMultiplier(FactionRank.NEUTRAL));

        assertTrue(FactionDiplomacy.getKillDelta(FactionId.ORCS, FactionId.HUMANS, false) > 0);
        assertTrue(FactionDiplomacy.getKillDelta(FactionId.ORCS, FactionId.HUMANS, true) > FactionDiplomacy.getKillDelta(FactionId.ORCS, FactionId.HUMANS, false));
        assertTrue(FactionDiplomacy.getKillDelta(FactionId.HUMANS, FactionId.HUMANS, false) < 0);
        assertTrue(FactionDiplomacy.getKillDelta(FactionId.HUMANS, FactionId.ORCS, false) > 0);
    }

    @Test
    void hunterContractsProgressAndComplete() {
        assertFalse(HunterContractManager.TEMPLATES.isEmpty());
        for (HunterContractManager.ContractTemplate t : HunterContractManager.TEMPLATES) {
            assertTrue(t.count() > 0 && t.rewardXp() > 0 && t.rewardRep() > 0 && t.rewardEmeralds() > 0);
            assertTrue(t.targetId().startsWith("iron_and_wyrm:"));
        }
        HunterContractData c = new HunterContractData(true, "iron_and_wyrm:orc_grunt", 2, 0, 100, 50, 5);
        assertFalse(c.isComplete());
        c = c.withIncrementedProgress();
        assertFalse(c.isComplete());
        c = c.withIncrementedProgress();
        assertTrue(c.isComplete());
        assertEquals(2, c.withIncrementedProgress().progressCount(), "Progress must clamp to requiredCount");
    }

    @Test
    void allTenNpcAssetsAndLocalesExist() throws Exception {
        Path assets = Path.of("src/main/resources/assets/iron_and_wyrm");
        JsonObject geo = JsonParser.parseString(Files.readString(assets.resolve("geo/entity/npc_humanoid.geo.json"))).getAsJsonObject();
        JsonArray bones = geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        assertTrue(bones.size() >= 6);

        JsonObject anim = JsonParser.parseString(Files.readString(assets.resolve("animations/entity/npc_humanoid.animation.json"))).getAsJsonObject();
        assertTrue(anim.getAsJsonObject("animations").has("idle"));
        assertTrue(anim.getAsJsonObject("animations").has("walk"));
        assertTrue(anim.getAsJsonObject("animations").has("attack"));

        JsonObject en = JsonParser.parseString(Files.readString(assets.resolve("lang/en_us.json"))).getAsJsonObject();
        JsonObject ru = JsonParser.parseString(Files.readString(assets.resolve("lang/ru_ru.json"))).getAsJsonObject();

        for (String npc : ALL_NPCS) {
            Path tex = assets.resolve("textures/entity/npc/" + npc + ".png");
            assertTrue(Files.exists(tex) && Files.size(tex) > 64, "Missing texture: " + tex);
            assertTrue(en.has("entity.iron_and_wyrm." + npc), "en_us missing entity " + npc);
            assertTrue(ru.has("entity.iron_and_wyrm." + npc), "ru_ru missing entity " + npc);
            assertTrue(en.has("item.iron_and_wyrm." + npc + "_spawn_egg"), "en_us missing egg " + npc);
            assertTrue(ru.has("item.iron_and_wyrm." + npc + "_spawn_egg"), "ru_ru missing egg " + npc);
        }
        assertTrue(en.has("message.iron_and_wyrm.contract_complete"));
        assertTrue(ru.has("message.iron_and_wyrm.contract_complete"));
    }
}
