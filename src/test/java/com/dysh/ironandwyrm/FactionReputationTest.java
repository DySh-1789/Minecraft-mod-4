package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionRank;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactionReputationTest {
    @Test
    void defaultsMatchDesignSpec() {
        FactionReputationData data = FactionReputationData.createDefault();
        assertEquals(100, data.getReputation(FactionId.HUMANS));
        assertEquals(FactionRank.NEUTRAL, data.getRank(FactionId.HUMANS));

        assertEquals(0, data.getReputation(FactionId.ELVES));
        assertEquals(FactionRank.NEUTRAL, data.getRank(FactionId.ELVES));

        assertEquals(-500, data.getReputation(FactionId.ORCS));
        assertEquals(FactionRank.HOSTILE, data.getRank(FactionId.ORCS));
    }

    @Test
    void rankTransitionsAndClampingWork() {
        FactionReputationData data = FactionReputationData.createDefault();

        // Humans: 100 -> 250 (ALLY) -> 700 (HERO) -> clamped at 1000
        data = data.withDelta(FactionId.HUMANS, 150);
        assertEquals(FactionRank.ALLY, data.getRank(FactionId.HUMANS));

        data = data.withDelta(FactionId.HUMANS, 450);
        assertEquals(FactionRank.HERO, data.getRank(FactionId.HUMANS));

        data = data.withDelta(FactionId.HUMANS, 9999);
        assertEquals(FactionReputationData.MAX_REPUTATION, data.getReputation(FactionId.HUMANS));

        // Orcs: -500 -> clamped at -1000
        data = data.withDelta(FactionId.ORCS, -9999);
        assertEquals(FactionReputationData.MIN_REPUTATION, data.getReputation(FactionId.ORCS));
        assertEquals(FactionRank.HOSTILE, data.getRank(FactionId.ORCS));

        // Boundary checks: -201 HOSTILE, -200 NEUTRAL, 199 NEUTRAL, 200 ALLY, 599 ALLY, 600 HERO
        assertEquals(FactionRank.HOSTILE, FactionRank.fromReputation(-201));
        assertEquals(FactionRank.NEUTRAL, FactionRank.fromReputation(-200));
        assertEquals(FactionRank.NEUTRAL, FactionRank.fromReputation(199));
        assertEquals(FactionRank.ALLY, FactionRank.fromReputation(200));
        assertEquals(FactionRank.ALLY, FactionRank.fromReputation(599));
        assertEquals(FactionRank.HERO, FactionRank.fromReputation(600));
    }
}
