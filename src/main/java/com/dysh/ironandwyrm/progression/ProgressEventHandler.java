package com.dysh.ironandwyrm.progression;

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
            }
        });
    }

    public static int computeKillXp(LivingEntity killedEntity) {
        if (killedEntity instanceof com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity) {
            return 600;
        }
        if (killedEntity instanceof EnderDragonEntity || killedEntity instanceof WitherEntity) {
            return 500;
        }
        if (killedEntity instanceof WardenEntity) {
            return 350;
        }
        if (killedEntity instanceof com.dysh.ironandwyrm.entity.creature.ArcaneGolemEntity
            || killedEntity instanceof com.dysh.ironandwyrm.entity.creature.MountainTrollEntity) {
            return 180;
        }
        if (killedEntity instanceof com.dysh.ironandwyrm.entity.creature.OgreBruteEntity
            || killedEntity instanceof com.dysh.ironandwyrm.entity.creature.WyvernEntity) {
            return 120;
        }
        if (killedEntity instanceof com.dysh.ironandwyrm.entity.creature.GriffinEntity) {
            return 90;
        }
        if (killedEntity instanceof com.dysh.ironandwyrm.entity.creature.DireWolfEntity) {
            return 45;
        }
        if (killedEntity instanceof HostileEntity) {
            return Math.max(15, Math.min(120, (int) (killedEntity.getMaxHealth() * 0.9f)));
        }
        return 0;
    }
}
