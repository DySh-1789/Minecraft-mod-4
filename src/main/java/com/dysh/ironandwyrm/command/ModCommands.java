package com.dysh.ironandwyrm.command;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionManager;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;

public final class ModCommands {
    private static final SuggestionProvider<ServerCommandSource> FACTION_SUGGESTIONS =
        (ctx, builder) -> CommandSource.suggestMatching(
            Arrays.stream(FactionId.values()).map(FactionId::getId),
            builder
        );

    private ModCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("ironandwyrm")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("progress")
                    .then(CommandManager.literal("info")
                        .executes(ctx -> info(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                            .executes(ctx -> info(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))))
                    .then(CommandManager.literal("addxp")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 100000))
                            .executes(ctx -> addXp(ctx.getSource(), ctx.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(ctx, "amount")))
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(ctx -> addXp(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target"), IntegerArgumentType.getInteger(ctx, "amount"))))))
                    .then(CommandManager.literal("addpoints")
                        .then(CommandManager.argument("amount", IntegerArgumentType.integer(1, 500))
                            .executes(ctx -> addPoints(ctx.getSource(), ctx.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(ctx, "amount")))
                            .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(ctx -> addPoints(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target"), IntegerArgumentType.getInteger(ctx, "amount"))))))
                    .then(CommandManager.literal("reset")
                        .executes(ctx -> reset(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                            .executes(ctx -> reset(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))))
                )
                .then(CommandManager.literal("reputation")
                    .then(CommandManager.literal("get")
                        .executes(ctx -> repGet(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                            .executes(ctx -> repGet(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target")))))
                    .then(CommandManager.literal("add")
                        .then(CommandManager.argument("faction", StringArgumentType.word()).suggests(FACTION_SUGGESTIONS)
                            .then(CommandManager.argument("delta", IntegerArgumentType.integer(-1000, 1000))
                                .executes(ctx -> repAdd(ctx.getSource(), ctx.getSource().getPlayerOrThrow(),
                                    StringArgumentType.getString(ctx, "faction"),
                                    IntegerArgumentType.getInteger(ctx, "delta")))
                                .then(CommandManager.argument("target", EntityArgumentType.player())
                                    .executes(ctx -> repAdd(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "target"),
                                        StringArgumentType.getString(ctx, "faction"),
                                        IntegerArgumentType.getInteger(ctx, "delta")))))))
                )
            );
        });
    }

    private static int info(ServerCommandSource src, ServerPlayerEntity player) {
        PlayerProgressData data = ProgressManager.getProgress(player);
        src.sendFeedback(() -> Text.literal(
            player.getName().getString() + " -> Tech Level: " + data.getTechLevel()
                + " | XP: " + data.getTechXp() + "/" + data.getXpForNextLevel()
                + " | Engram Points: " + data.getEngramPoints()
                + " | Unlocked: " + data.getUnlockedEngrams().size()
        ), false);
        return 1;
    }

    private static int addXp(ServerCommandSource src, ServerPlayerEntity player, int amount) {
        int scaled = (int) Math.min(Integer.MAX_VALUE, Math.max(0L, Math.round((double) amount * ModConfig.get().techXpMultiplier)));
        ProgressManager.awardXp(player, amount);
        src.sendFeedback(() -> Text.literal("Added " + scaled + " scaled Tech XP (base " + amount + ") to " + player.getName().getString()), false);
        return 1;
    }

    private static int addPoints(ServerCommandSource src, ServerPlayerEntity player, int amount) {
        PlayerProgressData updated = ProgressManager.getProgress(player).addEngramPoints(amount);
        ProgressManager.setProgress(player, updated);
        src.sendFeedback(() -> Text.literal("Added " + amount + " Engram Points to " + player.getName().getString()), false);
        return 1;
    }

    private static int reset(ServerCommandSource src, ServerPlayerEntity player) {
        ProgressManager.resetEngrams(player);
        src.sendFeedback(() -> Text.literal("Reset unlocked engrams and refunded points for " + player.getName().getString()), false);
        return 1;
    }

    private static int repGet(ServerCommandSource src, ServerPlayerEntity player) {
        FactionReputationData data = FactionManager.getReputationData(player);
        StringBuilder sb = new StringBuilder(player.getName().getString() + " reputation -> ");
        for (FactionId id : FactionId.values()) {
            sb.append(id.getId()).append(": ")
                .append(data.getReputation(id))
                .append(" (").append(data.getRank(id).getId()).append(") ");
        }
        src.sendFeedback(() -> Text.literal(sb.toString().trim()), false);
        return 1;
    }

    private static int repAdd(ServerCommandSource src, ServerPlayerEntity player, String rawFaction, int delta) {
        FactionId faction = FactionId.fromId(rawFaction);
        if (faction == null) {
            src.sendError(Text.literal("Unknown faction. Use: humans, elves, orcs"));
            return 0;
        }
        FactionManager.addReputation(player, faction, delta);
        int now = FactionManager.getReputation(player, faction);
        src.sendFeedback(() -> Text.literal(
            player.getName().getString() + " faction " + faction.getId() + " reputation is now " + now
                + " (" + FactionManager.getRank(player, faction).getId() + ")"
        ), false);
        return 1;
    }
}
