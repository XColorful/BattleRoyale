package xiao.battleroyale.developer.gm.command.sub.original;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import xiao.battleroyale.api.minecraft.command.CommandArgument;

import static xiao.battleroyale.developer.gm.command.CommandArg.*;

public class GmManager {

    public static void addServer(LiteralArgumentBuilder<CommandSourceStack> ogCommand, boolean useFullName) {
        // 授权GM
        // /battleroyale original accept gm [entity]
        ogCommand.then(Commands.literal(useFullName ? ACCEPT : ACCEPT_SHORT)
                .then(Commands.literal(useFullName ? GAME_MASTER : GAME_MASTER_SHORT)
                        .then(Commands.argument(ENTITY, CommandArgument._entity())
                                .executes(GmManager::acceptGm))));
        // 移除GM
        // /battleroyale original delete gm [entity]
        ogCommand.then(Commands.literal(useFullName ? DELETE : DELETE_SHORT)
                .then(Commands.literal(useFullName ? GAME_MASTER : GAME_MASTER_SHORT)
                        .then(Commands.argument(ENTITY, CommandArgument._entity())
                                .executes(GmManager::removeGm))));
    }

    /**
     * 授权GM
     */
    private static int acceptGm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = CommandArgument.getEntity(context, ENTITY);
        context.getSource().sendSuccess(() -> Component.literal("Executing accept gm for entity: " + entity.getName().getString()), false);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * 移除GM
     */
    private static int removeGm(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = CommandArgument.getEntity(context, ENTITY);
        context.getSource().sendSuccess(() -> Component.literal("Executing delete gm for entity: " + entity.getName().getString()), false);
        return Command.SINGLE_SUCCESS;
    }
}