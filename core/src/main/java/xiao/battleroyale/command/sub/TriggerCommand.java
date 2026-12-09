package xiao.battleroyale.command.sub;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.event.special.TriggerEvent;
import xiao.battleroyale.api.minecraft.command.CommandArgument;

import static xiao.battleroyale.command.CommandArg.*;

public class TriggerCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(TRIGGER)
                .then(Commands.argument(PROTOCOL, CommandArgument._string())
                        .executes(TriggerCommand::trigger)
                        .then(Commands.argument(POS, CommandArgument._vec3())
                                .then(Commands.argument(INT, CommandArgument._int())
                                        .then(Commands.argument(DOUBLE, CommandArgument._double())
                                                .then(Commands.argument(BOOL, CommandArgument._bool())
                                                        .executes(TriggerCommand::triggerFull)
                                                )
                                        )
                                )
                        )
                );
    }

    public static int trigger(CommandContext<CommandSourceStack> context) {
        return BattleRoyale.getEventPoster().postCustomEvent(
                new TriggerEvent(
                        context.getSource(),
                        CommandArgument.getString(context, PROTOCOL)
                )
        ) ? Command.SINGLE_SUCCESS : 0;
    }

    public static int triggerFull(CommandContext<CommandSourceStack> context) {
        return BattleRoyale.getEventPoster().postCustomEvent(
                new TriggerEvent(
                        context.getSource(),
                        CommandArgument.getString(context, PROTOCOL),
                        CommandArgument.getVec3(context, POS),
                        CommandArgument.getInteger(context, INT),
                        CommandArgument.getDouble(context, DOUBLE),
                        CommandArgument.getBool(context, BOOL)
                )
        ) ? Command.SINGLE_SUCCESS : 0;
    }
}
