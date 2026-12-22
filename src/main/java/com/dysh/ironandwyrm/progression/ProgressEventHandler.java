package com.dysh.ironandwyrm.progression;

import com.dysh.ironandwyrm.entity.creature.ArcaneGolemEntity;
import com.dysh.ironandwyrm.entity.creature.DireWolfEntity;
import com.dysh.ironandwyrm.entity.creature.GriffinEntity;
import com.dysh.ironandwyrm.entity.creature.MountainTrollEntity;
import com.dysh.ironandwyrm.entity.creature.OgreBruteEntity;
import com.dysh.ironandwyrm.entity.creature.WyvernEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity;
import com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity;
import com.dysh.ironandwyrm.entity.npc.ElfArcherEntity;
import com.dysh.ironandwyrm.entity.npc.ElfMageEntity;
import com.dysh.ironandwyrm.entity.npc.HumanGuardEntity;
import com.dysh.ironandwyrm.entity.npc.OrcBerserkerEntity;
import com.dysh.ironandwyrm.entity.npc.OrcGruntEntity;
import com.dysh.ironandwyrm.entity.npc.OrcShamanEntity;
import com.dysh.ironandwyrm.entity.npc.OrcWarlordEntity;
import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionManager;
import com.dysh.ironandwyrm.faction.HunterContractManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ProgressEventHandler {
    private ProgressEventHandler() {
    }

    public static void register() {
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
            if (entity instanceof ServerPlayerEntity player) {
                int xp = computeKillXp(killedEntity);
                if (xp > 0) {
                    ProgressManager.awardXp(player, xp);
                }
                applyKillReputation(player, killedEntity);
                HunterContractManager.onEntityKilled(player, killedEntity);
            }
        });

        // Persistent friendly-fire guard for Elf Archer arrows (survives chunk reload unlike anonymous ArrowEntity).
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof AbstractFactionNpcEntity victim
                && source.getSource() instanceof net.minecraft.entity.projectile.ArrowEntity arrow
                && arrow.getOwner() instanceof ElfArcherEntity
                && !FactionDiplomacy.areEnemies(FactionId.ELVES, victim.getFaction())) {
                return false;
            }
            return true;
        });
    }

    private static void applyKillReputation(ServerPlayerEntity player, LivingEntity killedEntity) {
        if (killedEntity instanceof AbstractDragonEntity) {
            FactionManager.addReputation(player, FactionId.HUMANS, 120);
            FactionManager.addReputation(player, FactionId.ELVES, 120);
            return;
        }
        if (killedEntity instanceof AbstractFactionNpcEntity npc) {
            boolean isBoss = npc instanceof OrcWarlordEntity;
            FactionId victim = npc.getFaction();
            for (FactionId other : FactionId.values()) {
                int delta = FactionDiplomacy.getKillDelta(victim, other, isBoss);
                if (delta != 0) {
                    FactionManager.addReputation(player, other, delta);
                }
            }
        }
    }

    public static int computeKillXp(LivingEntity killedEntity) {
        if (killedEntity instanceof AbstractDragonEntity) {
            return 600;
        }
        if (killedEntity instanceof OrcWarlordEntity) {
            return 450;
        }
        if (killedEntity instanceof EnderDragonEntity || killedEntity instanceof WitherEntity) {
            return 500;
        }
        if (killedEntity instanceof WardenEntity) {
            return 350;
        }
        if (killedEntity instanceof ArcaneGolemEntity || killedEntity instanceof MountainTrollEntity) {
            return 180;
        }
        if (killedEntity instanceof OgreBruteEntity || killedEntity instanceof WyvernEntity) {
            return 120;
        }
        if (killedEntity instanceof GriffinEntity) {
            return 90;
        }
        if (killedEntity instanceof OrcShamanEntity || killedEntity instanceof OrcBerserkerEntity || killedEntity instanceof ElfMageEntity) {
            return 80;
        }
        if (killedEntity instanceof OrcGruntEntity || killedEntity instanceof ElfArcherEntity || killedEntity instanceof HumanGuardEntity) {
            return 55;
        }
        if (killedEntity instanceof AbstractFactionNpcEntity) {
            return 25;
        }
        if (killedEntity instanceof DireWolfEntity) {
            return 45;
        }
        if (killedEntity instanceof HostileEntity) {
            return Math.max(15, Math.min(120, (int) (killedEntity.getMaxHealth() * 0.9f)));
        }
        return 0;
    }
}
