package xiao.battleroyale.developer.gm.command.sub.original;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import xiao.battleroyale.api.minecraft.command.CommandArgument;

import static xiao.battleroyale.developer.gm.command.CommandArg.*;

public class GmProtect {

    public static void addServer(LiteralArgumentBuilder<CommandSourceStack> ogCommand, boolean useFullName) {
        // 二次无敌
        // /battleroyale original muteki2
        ogCommand.then(Commands.literal(useFullName ? MUTEKI_2 : MUTEKI_2_SHORT)
                .executes(GmProtect::muteki2));
        // 无摔传送
        // /battleroyale original saveteleport [id / entity / xyz]
        ogCommand.then(Commands.literal(useFullName ? SAVE_TELEPORT : SAVE_TELEPORT_SHORT)
                .then(Commands.argument(SINGLE_ID, CommandArgument._int())
                        .executes(GmProtect::saveTeleportById))
                .then(Commands.argument(ENTITY, CommandArgument._entity())
                        .executes(GmProtect::saveTeleportByEntity))
                .then(Commands.argument(XYZ, CommandArgument._vec3())
                        .executes(context -> saveTeleportByXYZ(context, CommandArgument.getVec3(context, XYZ)))));
    }

    /**
     * 二次无敌
     */
    private static int muteki2(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Executing muteki2"), false);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * 无摔传送
     */
    private static int saveTeleportById(CommandContext<CommandSourceStack> context) {
        final int id = CommandArgument.getInteger(context, SINGLE_ID);
        context.getSource().sendSuccess(() -> Component.literal("Executing saveteleport for ID: " + id), false);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * 无摔传送
     */
    private static int saveTeleportByEntity(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity entity = CommandArgument.getEntity(context, ENTITY);
        context.getSource().sendSuccess(() -> Component.literal("Executing saveteleport for entity: " + entity.getName().getString()), false);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * 无摔传送
     */
    private static int saveTeleportByXYZ(CommandContext<CommandSourceStack> context, Vec3 pos) {
        context.getSource().sendSuccess(() -> Component.literal("Executing saveteleport to XYZ: " + pos.toString()), false);
        return Command.SINGLE_SUCCESS;
    }
}