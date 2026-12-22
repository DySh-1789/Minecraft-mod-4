package com.dysh.ironandwyrm.command;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionManager;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class ModCommands {
    private ModCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("ironandwyrm")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("progress")
                    .then(CommandManager.literal("info").executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        PlayerProgressData data = ProgressManager.getProgress(player);
                        ctx.getSource().sendFeedback(() -> Text.literal(
                            "Tech Level: " + data.getTechLevel()
                                + " | XP: " + data.getTechXp() + "/" + data.getXpForNextLevel()
                                + " | Engram Points: " + data.getEngramPoints()
                                + " | Unlocked: " + data.getUnlockedEngrams().size()
                        ), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("addxp")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 100000))
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                ProgressManager.awardXp(player, amount);
                                ctx.getSource().sendFeedback(() -> Text.literal("Added " + amount + " Tech XP"), false);
                                return 1;
                            })))
                    .then(CommandManager.literal("addpoints")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 500))
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                PlayerProgressData updated = ProgressManager.getProgress(player).addEngramPoints(amount);
                                ProgressManager.setProgress(player, updated);
                                ctx.getSource().sendFeedback(() -> Text.literal("Added " + amount + " Engram Points"), false);
                                return 1;
                            })))
                    .then(CommandManager.literal("reset").executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        ProgressManager.resetEngrams(player);
                        ctx.getSource().sendFeedback(() -> Text.literal("Reset unlocked engrams and refunded points"), false);
                        return 1;
                    }))
                )
                .then(CommandManager.literal("reputation")
                    .then(CommandManager.literal("get").executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        FactionReputationData data = FactionManager.getReputationData(player);
                        StringBuilder sb = new StringBuilder("Reputation -> ");
                        for (FactionId id : FactionId.values()) {
                            sb.append(id.getId()).append(": ")
                                .append(data.getReputation(id))
                                .append(" (").append(data.getRank(id).getId()).append(") ");
                        }
                        ctx.getSource().sendFeedback(() -> Text.literal(sb.toString().trim()), false);
                        return 1;
                    }))
                    .then(CommandManager.literal("add")
                        .then(CommandManager.argument("faction", StringArgumentType.word())
                            .then(CommandManager.argument("delta", IntegerArgumentType.integer(-1000, 1000))
                                .executes(ctx -> {
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    FactionId faction = FactionId.fromId(StringArgumentType.getString(ctx, "faction"));
                                    if (faction == null) {
                                        ctx.getSource().sendError(Text.literal("Unknown faction. Use: humans, elves, orcs"));
                                        return 0;
                                    }
                                    int delta = IntegerArgumentType.getInteger(ctx, "delta");
                                    FactionManager.addReputation(player, faction, delta);
                                    int now = FactionManager.getReputation(player, faction);
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                        "Faction " + faction.getId() + " reputation is now " + now
                                            + " (" + FactionManager.getRank(player, faction).getId() + ")"
                                    ), false);
                                    return 1;
                                }))))
                )
            );
        });
    }
}
