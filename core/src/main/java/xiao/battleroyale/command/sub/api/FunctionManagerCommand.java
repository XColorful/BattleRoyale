package xiao.battleroyale.command.sub.api;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.event.CustomEventType;
import xiao.battleroyale.api.event.EventPriority;
import xiao.battleroyale.api.event.EventType;
import xiao.battleroyale.api.minecraft.command.CommandArgument;
import xiao.battleroyale.api.server.function.IFunctionRegisterApi;

import static xiao.battleroyale.command.CommandArg.*;

public class FunctionManagerCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(FUNCTION_MANAGER)
                // IFunctionManager
                .then(Commands.literal(CLEAR_CONFIG_FUNCTION).executes(FunctionManagerCommand::clearConfigFunction))
                .then(Commands.literal(CLEAR_API_FUNCTION).executes(FunctionManagerCommand::clearApiFunction))
                // IFunctionRegisterApi
                .then(Commands.literal(REGISTER_EVENT)
                        .then(Commands.argument(RESOURCE_LOCATION, CommandArgument._location())
                                .then(Commands.argument(IS_TAG, CommandArgument._bool())
                                        .then(Commands.literal(EVENT_TYPE)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .suggests(EventType.EVENT_TYPE_SUGGESTS)
                                                        .then(Commands.argument(EVENT_PRIORITY, CommandArgument._string())
                                                                .suggests(EventPriority.EVENT_PRIORITY_SUGGESTS)
                                                                .then(Commands.argument(RECEIVE_CANCELED, CommandArgument._bool())
                                                                        .executes(FunctionManagerCommand::registerFunctionToEvent)
                                                                )
                                                        )
                                                )
                                        )
                                        .then(Commands.literal(CUSTOM_EVENT_TYPE)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .suggests(CustomEventType.CUSTOM_EVENT_TYPE_SUGGESTS)
                                                        .then(Commands.argument(EVENT_PRIORITY, CommandArgument._string())
                                                                .suggests(EventPriority.EVENT_PRIORITY_SUGGESTS)
                                                                .then(Commands.argument(RECEIVE_CANCELED, CommandArgument._bool())
                                                                        .executes(FunctionManagerCommand::registerFunctionToCustomEvent)
                                                                )
                                                        )
                                                )
                                        )
                                        .then(Commands.literal(EVENT_CLASS)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .then(Commands.argument(EVENT_PRIORITY, CommandArgument._string())
                                                                .suggests(EventPriority.EVENT_PRIORITY_SUGGESTS)
                                                                .then(Commands.argument(RECEIVE_CANCELED, CommandArgument._bool())
                                                                        .executes(FunctionManagerCommand::registerFunctionToEventClass)
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
                .then(Commands.literal(UNREGISTER_EVENT)
                        .then(Commands.argument(RESOURCE_LOCATION, CommandArgument._location())
                                .then(Commands.argument(IS_TAG, CommandArgument._bool())
                                        .then(Commands.literal(EVENT_TYPE)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .suggests(EventType.EVENT_TYPE_SUGGESTS)
                                                        .executes(FunctionManagerCommand::unregisterFunctionToEvent)
                                                )
                                        )
                                        .then(Commands.literal(CUSTOM_EVENT_TYPE)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .suggests(CustomEventType.CUSTOM_EVENT_TYPE_SUGGESTS)
                                                        .executes(FunctionManagerCommand::unregisterFunctionToCustomEvent)
                                                )
                                        )
                                        .then(Commands.literal(EVENT_CLASS)
                                                .then(Commands.argument(EVENT_NAME, CommandArgument._string())
                                                        .executes(FunctionManagerCommand::unregisterFunctionToEventClass)
                                                )
                                        )
                                )
                        )
                );
    }

    // --------IFunctionManager--------

    private static int clearConfigFunction(CommandContext<CommandSourceStack> context) {
        BattleRoyale.getServerManager().getFunctionManager().clearConfigFunction();
        return Command.SINGLE_SUCCESS;
    }
    private static int clearApiFunction(CommandContext<CommandSourceStack> context) {
        BattleRoyale.getServerManager().getFunctionManager().clearApiFunction();
        return Command.SINGLE_SUCCESS;
    }

    // --------IFunctionRegisterApi--------

    private static int registerFunctionToEvent(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.registerFunctionToEvent(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME),
                CommandArgument.getString(context, EVENT_PRIORITY),
                CommandArgument.getBool(context, RECEIVE_CANCELED)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
    private static int registerFunctionToCustomEvent(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.registerFunctionToCustomEvent(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME),
                CommandArgument.getString(context, EVENT_PRIORITY),
                CommandArgument.getBool(context, RECEIVE_CANCELED)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
    private static int registerFunctionToEventClass(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.registerFunctionToEventClass(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME),
                CommandArgument.getString(context, EVENT_PRIORITY),
                CommandArgument.getBool(context, RECEIVE_CANCELED)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
    private static int unregisterFunctionToEvent(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.unregisterFunctionToEvent(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
    private static int unregisterFunctionToCustomEvent(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.unregisterFunctionToCustomEvent(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
    private static int unregisterFunctionToEventClass(CommandContext<CommandSourceStack> context) {
        IFunctionRegisterApi functionManager = BattleRoyale.getServerManager().getFunctionManager();
        return functionManager.unregisterFunctionToEventClass(CommandArgument.getLocation(context, RESOURCE_LOCATION),
                CommandArgument.getBool(context, IS_TAG),
                CommandArgument.getString(context, EVENT_NAME)
        ) ? Command.SINGLE_SUCCESS : 0;
    }
}
