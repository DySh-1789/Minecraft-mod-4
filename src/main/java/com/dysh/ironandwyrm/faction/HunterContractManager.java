package com.dysh.ironandwyrm.faction;

import com.dysh.ironandwyrm.attachment.ModAttachments;
import com.dysh.ironandwyrm.progression.ProgressManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * Manages Hunter Guild bounty contracts issued by Human Gunsmiths.
 */
@SuppressWarnings("UnstableApiUsage")
public final class HunterContractManager {
    public record ContractTemplate(String targetId, int count, int rewardXp, int rewardRep, int rewardEmeralds) {}

    public static final List<ContractTemplate> TEMPLATES = List.of(
        new ContractTemplate("iron_and_wyrm:dire_wolf", 4, 180, 90, 6),
        new ContractTemplate("iron_and_wyrm:ogre_brute", 2, 260, 120, 10),
        new ContractTemplate("iron_and_wyrm:orc_grunt", 3, 240, 120, 9),
        new ContractTemplate("iron_and_wyrm:wyvern", 2, 320, 140, 14),
        new ContractTemplate("iron_and_wyrm:mountain_troll", 1, 350, 150, 16),
        new ContractTemplate("iron_and_wyrm:fire_dragon", 1, 750, 260, 32),
        new ContractTemplate("iron_and_wyrm:ice_dragon", 1, 750, 260, 32),
        new ContractTemplate("iron_and_wyrm:storm_dragon", 1, 800, 280, 36),
        new ContractTemplate("iron_and_wyrm:orc_warlord", 1, 680, 250, 28)
    );

    private HunterContractManager() {
    }

    public static HunterContractData getContract(ServerPlayerEntity player) {
        return player.getAttachedOrCreate(ModAttachments.HUNTER_CONTRACT);
    }

    public static void interactWithContractor(ServerPlayerEntity player) {
        FactionRank rank = FactionManager.getRank(player, FactionId.HUMANS);
        if (!FactionDiplomacy.canTradeWithRank(rank)) {
            player.sendMessage(Text.translatable("message.iron_and_wyrm.faction_hostile",
                Text.translatable(FactionId.HUMANS.getTranslationKey())), true);
            return;
        }
        HunterContractData current = getContract(player);
        if (current.active()) {
            if (current.isComplete()) {
                completeContract(player, current);
                return;
            }
            player.sendMessage(Text.translatable(
                "message.iron_and_wyrm.contract_status",
                targetDisplayName(current.targetId()),
                current.progressCount(),
                current.requiredCount()
            ), false);
            return;
        }
        ContractTemplate chosen = TEMPLATES.get(player.getRandom().nextInt(TEMPLATES.size()));
        HunterContractData assigned = new HunterContractData(
            true, chosen.targetId(), chosen.count(), 0,
            chosen.rewardXp(), chosen.rewardRep(), chosen.rewardEmeralds()
        );
        player.setAttached(ModAttachments.HUNTER_CONTRACT, assigned);
        player.sendMessage(Text.translatable(
            "message.iron_and_wyrm.contract_accepted",
            targetDisplayName(chosen.targetId()),
            chosen.count(),
            chosen.rewardEmeralds(),
            chosen.rewardRep()
        ), false);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
            SoundCategory.PLAYERS, 0.7f, 1.25f);
    }

    public static void onEntityKilled(ServerPlayerEntity player, LivingEntity killed) {
        HunterContractData current = getContract(player);
        if (!current.active()) {
            return;
        }
        Identifier killedId = Registries.ENTITY_TYPE.getId(killed.getType());
        if (!current.targetId().equals(killedId.toString())) {
            return;
        }
        HunterContractData next = current.withIncrementedProgress();
        if (next.isComplete()) {
            completeContract(player, next);
        } else {
            player.setAttached(ModAttachments.HUNTER_CONTRACT, next);
            player.sendMessage(Text.translatable(
                "message.iron_and_wyrm.contract_status",
                targetDisplayName(next.targetId()),
                next.progressCount(),
                next.requiredCount()
            ), true);
        }
    }

    private static void completeContract(ServerPlayerEntity player, HunterContractData contract) {
        player.setAttached(ModAttachments.HUNTER_CONTRACT, HunterContractData.none());
        ProgressManager.awardXp(player, contract.rewardXp());
        int elfBonus = contract.rewardReputation() / 3;
        FactionManager.addReputation(player, FactionId.HUMANS, contract.rewardReputation());
        FactionManager.addReputation(player, FactionId.ELVES, elfBonus);
        int remainingEmeralds = contract.rewardEmeralds();
        while (remainingEmeralds > 0) {
            int batch = Math.min(64, remainingEmeralds);
            remainingEmeralds -= batch;
            ItemStack reward = new ItemStack(Items.EMERALD, batch);
            if (!player.getInventory().insertStack(reward)) {
                player.dropItem(reward, false);
            }
        }
        player.sendMessage(Text.translatable(
            "message.iron_and_wyrm.contract_complete",
            targetDisplayName(contract.targetId()),
            contract.rewardEmeralds(),
            contract.rewardReputation(),
            elfBonus
        ), false);
        player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
            SoundCategory.PLAYERS, 0.85f, 1.1f);
    }

    private static Text targetDisplayName(String entityId) {
        Identifier id = Identifier.tryParse(entityId);
        if (id != null && Registries.ENTITY_TYPE.containsId(id)) {
            return Registries.ENTITY_TYPE.get(id).getName();
        }
        return Text.literal(entityId);
    }
}
