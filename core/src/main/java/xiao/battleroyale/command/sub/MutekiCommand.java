package xiao.battleroyale.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.minecraft.command.CommandLevel;
import xiao.battleroyale.api.minecraft.command.CommandArgument;

import java.util.Collection;

import static xiao.battleroyale.command.CommandArg.*;

public class MutekiCommand {

    public static final int DEFAULT_TIME = 20 * 5;

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        LiteralArgumentBuilder<CommandSourceStack> mutekiCommand = Commands.literal(MUTEKI);

        RequiredArgumentBuilder<CommandSourceStack, Integer> timeArgument = Commands.argument(TIME, CommandArgument._int(1, BattleRoyale.getEffectManager().getMutekiManager().getMaxMutekiTime()));
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> playerArgument = Commands.argument(PLAYER, CommandArgument._players());

        // muteki <players> <time>
        timeArgument.executes(MutekiCommand::addMutekiWithTimeForPlayers);
        // muteki <players>
        playerArgument.executes(MutekiCommand::addMutekiDefaultTimeForPlayers);
        playerArgument.then(timeArgument);

        // muteki clear
        LiteralArgumentBuilder<CommandSourceStack> clearCommand = Commands.literal(CLEAR)
                .requires(CommandLevel.hasPermission(3));
        clearCommand.executes(MutekiCommand::clearAllMuteki);

        // muteki clear <players>
        clearCommand.then(Commands.argument(PLAYER, CommandArgument._players())
                .executes(MutekiCommand::clearPlayersMuteki));

        mutekiCommand.then(playerArgument);
        mutekiCommand.then(clearCommand);

        return mutekiCommand;
    }

    private static int clearAllMuteki(CommandContext<CommandSourceStack> context) {
        BattleRoyale.getEffectManager().clearMuteki();
        context.getSource().sendSuccess(() -> Component.translatable("battleroyale.message.clear_all_muteki"), true);
        return Command.SINGLE_SUCCESS;
    }
    private static int clearPlayersMuteki(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = CommandArgument.getPlayers(context, PLAYER);
        if (players.isEmpty()) {
            throw EntityArgument.NO_PLAYERS_FOUND.create(); // 与原版相同的提示
        }
        for (ServerPlayer player : players) {
            if (BattleRoyale.getEffectManager().clearMuteki(player.getUUID())) {
                context.getSource().sendSuccess(() -> Component.translatable("battleroyale.message.clear_muteki", player.getName()), false);
            } else {
                context.getSource().sendFailure(Component.translatable("battleroyale.message.player_not_muteki", player.getName()));
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int addMutekiDefaultTimeForPlayers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = CommandArgument.getPlayers(context, PLAYER);
        if (players.isEmpty()) {
            throw EntityArgument.NO_PLAYERS_FOUND.create(); // 与原版相同的提示
        }
        for (ServerPlayer player : players) {
            BattleRoyale.getEffectManager().addMutekiPlayer(context.getSource().getLevel(), player, DEFAULT_TIME);
            context.getSource().sendSuccess(() -> Component.translatable("battleroyale.message.add_player_muteki", player.getName()), false);
        }
        return Command.SINGLE_SUCCESS;
    }
    private static int addMutekiWithTimeForPlayers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = CommandArgument.getPlayers(context, PLAYER);
        int time = CommandArgument.getInteger(context, TIME);
        if (players.isEmpty()) {
            throw EntityArgument.NO_PLAYERS_FOUND.create(); // 与原版相同的提示
        }
        for (ServerPlayer player : players) {
            BattleRoyale.getEffectManager().addMutekiPlayer(context.getSource().getLevel(), player, time);
            context.getSource().sendSuccess(() -> Component.translatable("battleroyale.message.add_player_muteki", player.getName()), false);
        }
        return Command.SINGLE_SUCCESS;
    }
}