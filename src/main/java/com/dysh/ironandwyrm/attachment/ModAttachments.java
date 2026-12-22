package com.dysh.ironandwyrm.attachment;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.Identifier;

@SuppressWarnings("UnstableApiUsage")
public final class ModAttachments {
    public static final AttachmentType<PlayerProgressData> PLAYER_PROGRESS =
        AttachmentRegistry.<PlayerProgressData>builder()
            .initializer(PlayerProgressData::createDefault)
            .persistent(PlayerProgressData.CODEC)
            .copyOnDeath()
            .buildAndRegister(new Identifier(IronAndWyrmMod.MOD_ID, "player_progress"));

    public static final AttachmentType<FactionReputationData> FACTION_REPUTATION =
        AttachmentRegistry.<FactionReputationData>builder()
            .initializer(FactionReputationData::createDefault)
            .persistent(FactionReputationData.CODEC)
            .copyOnDeath()
            .buildAndRegister(new Identifier(IronAndWyrmMod.MOD_ID, "faction_reputation"));

    public static final AttachmentType<com.dysh.ironandwyrm.faction.HunterContractData> HUNTER_CONTRACT =
        AttachmentRegistry.<com.dysh.ironandwyrm.faction.HunterContractData>builder()
            .initializer(com.dysh.ironandwyrm.faction.HunterContractData::none)
            .persistent(com.dysh.ironandwyrm.faction.HunterContractData.CODEC)
            .copyOnDeath()
            .buildAndRegister(new Identifier(IronAndWyrmMod.MOD_ID, "hunter_contract"));

    private ModAttachments() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered persistent copyOnDeath Data Attachments for {}", IronAndWyrmMod.MOD_ID);
    }
}
