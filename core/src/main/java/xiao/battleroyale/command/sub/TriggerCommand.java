package xiao.battleroyale.command.sub;

import com.mojang.brigadier.Command;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.event.special.TriggerEvent;

import static xiao.battleroyale.command.CommandArg.*;

public class TriggerCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(TRIGGER)
                .then(Commands.argument(PROTOCOL, StringArgument.string())
                        .executes(TriggerCommand::trigger)
                        .then(Commands.argument(POS, Vec3Argument.vec3())
                                .then(Commands.argument(INT, IntegerArgument.integer())
                                        .then(Commands.argument(DOUBLE, DoubleArgument.doubleArg())
                                                .then(Commands.argument(BOOL, BooleanArgument.bool())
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
                        StringArgument.getString(context, PROTOCOL)
                )
        ) ? Command.SINGLE_SUCCESS : 0;
    }

    public static int triggerFull(CommandContext<CommandSourceStack> context) {
        return BattleRoyale.getEventPoster().postCustomEvent(
                new TriggerEvent(
                        context.getSource(),
                        StringArgument.getString(context, PROTOCOL),
                        Vec3Argument.getVec3(context, POS),
                        IntegerArgument.getInteger(context, INT),
                        DoubleArgument.getDouble(context, DOUBLE),
                        BooleanArgument.getBool(context, BOOL)
                )
        ) ? Command.SINGLE_SUCCESS : 0;
    }
}
