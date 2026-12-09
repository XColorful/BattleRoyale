package xiao.battleroyale.command.sub.api;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.algorithm.ICircleGrid;
import xiao.battleroyale.api.algorithm.IGoldenSpiral;
import xiao.battleroyale.api.algorithm.IRectangleGrid;
import xiao.battleroyale.api.minecraft.command.CommandArgument;
import xiao.battleroyale.common.game.team.GamePlayer;
import xiao.battleroyale.util.ListUtils;
import xiao.battleroyale.util.Vec3Utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static xiao.battleroyale.command.CommandArg.*;

public class AlgorithmCommand {

    public static final int MAX_DISTRIBUTED_COUNT = 10000;
    public static @NotNull List<Vec3> LAST_RECTANGLE_GRID = new ArrayList<>();
    public static @NotNull List<Vec3> LAST_GOLDEN_SPIRAL = new ArrayList<>();
    public static @NotNull List<Vec3> LAST_CIRCLE_GRID = new ArrayList<>();

    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(ALGORITHM)
                // IDistribution
                .then(getDistributionNode(RECTANGLE_GRID,
                        // IRectangleGrid
                        AlgorithmCommand::rectangleGrid,
                        AlgorithmCommand::rectangleGridAtExecute,
                        AlgorithmCommand::rectangleGridShuffle,
                        AlgorithmCommand::rectangleGridBound,
                        AlgorithmCommand::rectangleGridRandomRange,
                        AlgorithmCommand::rectangleGridTeleportGamePlayers,
                        AlgorithmCommand::rectangleGridTeleportPlayers))
                .then(getDistributionNode(GOLDEN_SPIRAL,
                        // IGoldenSpiral
                        AlgorithmCommand::goldenSpiral,
                        AlgorithmCommand::goldenSpiralAtExecute,
                        AlgorithmCommand::goldenSpiralShuffle,
                        AlgorithmCommand::goldenSpiralBound,
                        AlgorithmCommand::goldenSpiralRandomRange,
                        AlgorithmCommand::goldenSpiralTeleportGamePlayers,
                        AlgorithmCommand::goldenSpiralTeleportPlayers))
                .then(getDistributionNode(CIRCLE_GRID,
                        // ICircleGrid
                        AlgorithmCommand::circleGrid,
                        AlgorithmCommand::circleGridAtExecute,
                        AlgorithmCommand::circleGridShuffle,
                        AlgorithmCommand::circleGridBound,
                        AlgorithmCommand::circleGridRandomRange,
                        AlgorithmCommand::circleGridTeleportGamePlayers,
                        AlgorithmCommand::circleGridTeleportPlayers));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> getDistributionNode(
            String name,
            Command<CommandSourceStack> distribute,
            Command<CommandSourceStack> distributeAt,
            Command<CommandSourceStack> shuffle,
            Command<CommandSourceStack> bound,
            Command<CommandSourceStack> randomRange,
            Command<CommandSourceStack> teleportGamePlayers,
            Command<CommandSourceStack> teleportPlayers) {

        return Commands.literal(name)
                // 生成点位
                .then(Commands.argument(POS, CommandArgument._vec3())
                        .then(Commands.argument(XYZ, CommandArgument._vec3())
                                .then(Commands.argument(COUNT, CommandArgument._int(1, MAX_DISTRIBUTED_COUNT))
                                        .then(Commands.argument(ALLOW_ON_BORDER, CommandArgument._bool())
                                                .then(Commands.argument(GLOBAL_SHRINK_RATIO, CommandArgument._double())
                                                        .executes(distribute)
                                                )
                                        )
                                )
                        )
                )
                .then(Commands.argument(XYZ, CommandArgument._vec3())
                        .then(Commands.argument(COUNT, CommandArgument._int(1, MAX_DISTRIBUTED_COUNT))
                                .then(Commands.argument(ALLOW_ON_BORDER, CommandArgument._bool())
                                        .then(Commands.argument(GLOBAL_SHRINK_RATIO, CommandArgument._double())
                                                .executes(distributeAt)
                                        )
                                )
                        )
                )
                // 操作点位
                .then(Commands.literal(SHUFFLE).executes(shuffle))
                .then(Commands.literal(BOUND)
                        .then(Commands.argument(MIN_POINT, CommandArgument._int(1))
                                .then(Commands.argument(MAX_POINT, CommandArgument._int(MAX_DISTRIBUTED_COUNT))
                                        .executes(bound)
                                )
                        )
                )
                .then(Commands.literal(RANDOM_RANGE)
                        .then(Commands.argument(XYZ, CommandArgument._vec3())
                                .then(Commands.argument(RANGE_TYPE, CommandArgument._word())
                                        .suggests(RANGE_TYPE_SUGGESTS)
                                        .executes(randomRange)
                                )
                        )
                )

                // TeleportScheduler
                .then(Commands.literal(TELEPORT)
                        .then(Commands.argument(FIND_GROUND, CommandArgument._bool())
                                .then(Commands.argument(MAX_HANG_TIME, CommandArgument._int(0))
                                        .then(Commands.literal(GAME_PLAYER)
                                                .then(Commands.argument(TYPE, CommandArgument._word())
                                                        .suggests((context, builder) -> {
                                                            builder.suggest(GAME_PLAYERS);
                                                            builder.suggest(STANDING_GAME_PLAYERS);
                                                            return builder.buildFuture();
                                                        })
                                                        .executes(teleportGamePlayers)
                                                )
                                        )
                                        .then(Commands.literal(PLAYER)
                                                .then(Commands.argument(ALL, CommandArgument._entities())
                                                        .executes(teleportPlayers)
                                                )
                                        )
                                )
                        )
                );
    }

    private static final SuggestionProvider<CommandSourceStack> RANGE_TYPE_SUGGESTS = (context, builder) ->
            SharedSuggestionProvider.suggest(new String[]{
                    RANDOM_ADJUST_XYZ,
                    RANDOM_ADJUST_XZ_EXPAND_Y,
                    SCALE_XYZ,
                    RANDOM_CIRCLE_XZ_EXPAND_Y,
                    RANDOM_SPHERE_XYZ
            }, builder);

    private static void applyRandomRange(List<Vec3> vec3List, Vec3 xyz, String rangeType) {
        switch (rangeType) {
            case RANDOM_ADJUST_XYZ -> vec3List.replaceAll(vec3 -> Vec3Utils.randomAdjustXYZ(vec3, xyz, BattleRoyale.COMMON_RANDOM::nextFloat));
            case RANDOM_ADJUST_XZ_EXPAND_Y -> vec3List.replaceAll(vec3 -> Vec3Utils.randomAdjustXZExpandY(vec3, xyz, BattleRoyale.COMMON_RANDOM::nextFloat));
            case SCALE_XYZ -> vec3List.replaceAll(vec3 -> Vec3Utils.scaleXYZ(vec3, xyz.x, xyz.y, xyz.z));
            case RANDOM_CIRCLE_XZ_EXPAND_Y -> vec3List.replaceAll(vec3 -> Vec3Utils.randomCircleXZExpandY(vec3, xyz, BattleRoyale.COMMON_RANDOM::nextFloat));
            case RANDOM_SPHERE_XYZ -> vec3List.replaceAll(vec3 -> Vec3Utils.randomSphereXYZ(vec3, xyz, BattleRoyale.COMMON_RANDOM::nextFloat));
        }
    }

    // --------IRectangleGrid--------

    private static int rectangleGridShuffle(CommandContext<CommandSourceStack> context) {
        Collections.shuffle(LAST_RECTANGLE_GRID, BattleRoyale.COMMON_RANDOM);
        return LAST_RECTANGLE_GRID.size();
    }
    private static int rectangleGridBound(CommandContext<CommandSourceStack> context) {
        int minIndex = CommandArgument.getInteger(context, MIN_POINT) - 1;
        int maxIndex = CommandArgument.getInteger(context, MAX_POINT) - 1;
        LAST_RECTANGLE_GRID = ListUtils.getSubListSafely(LAST_RECTANGLE_GRID, minIndex, maxIndex);
        return LAST_RECTANGLE_GRID.size();
    }
    private static int rectangleGridRandomRange(CommandContext<CommandSourceStack> context) {
        if (LAST_RECTANGLE_GRID.isEmpty()) return -1;
        applyRandomRange(LAST_RECTANGLE_GRID, CommandArgument.getVec3(context, XYZ), CommandArgument.getString(context, RANGE_TYPE));
        return LAST_RECTANGLE_GRID.size();
    }
    private static int rectangleGrid(CommandContext<CommandSourceStack> context) {
        IRectangleGrid rectangleGrid = BattleRoyale.getAlgorithmApi().rectangleGrid();
        LAST_RECTANGLE_GRID = rectangleGrid.distributed(CommandArgument.getVec3(context, POS),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_RECTANGLE_GRID.size();
    }
    private static int rectangleGridAtExecute(CommandContext<CommandSourceStack> context) {
        IRectangleGrid rectangleGrid = BattleRoyale.getAlgorithmApi().rectangleGrid();
        LAST_RECTANGLE_GRID = rectangleGrid.distributed(context.getSource().getPosition(),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_RECTANGLE_GRID.size();
    }
    // TeleportScheduler
    private static int rectangleGridTeleportGamePlayers(CommandContext<CommandSourceStack> context) {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        List<GamePlayer> gamePlayers = switch (CommandArgument.getString(context, TYPE)) {
            case GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getGamePlayers();
            case STANDING_GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getStandingGamePlayers();
            default -> new ArrayList<>();
        };
        if (gamePlayers.isEmpty() || LAST_RECTANGLE_GRID.isEmpty()) return 0;
        return TeleportScheduler.createWithGamePlayers(LAST_RECTANGLE_GRID, findGround, maxHangTime, gamePlayers)
                ? Command.SINGLE_SUCCESS : 0;
    }
    private static int rectangleGridTeleportPlayers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        Collection<? extends Entity> players = CommandArgument.getEntities(context, ALL);
        if (players.isEmpty() || LAST_RECTANGLE_GRID.isEmpty()) return 0;
        return TeleportScheduler.createWithPlayers(context.getSource().getLevel().dimension(), LAST_RECTANGLE_GRID, findGround, maxHangTime, players)
                ? Command.SINGLE_SUCCESS : 0;
    }

    // --------IGoldenSpiral--------

    private static int goldenSpiralShuffle(CommandContext<CommandSourceStack> context) {
        Collections.shuffle(LAST_GOLDEN_SPIRAL, BattleRoyale.COMMON_RANDOM);
        return LAST_GOLDEN_SPIRAL.size();
    }
    private static int goldenSpiralBound(CommandContext<CommandSourceStack> context) {
        int minIndex = CommandArgument.getInteger(context, MIN_POINT) - 1;
        int maxIndex = CommandArgument.getInteger(context, MAX_POINT) - 1;
        LAST_GOLDEN_SPIRAL = ListUtils.getSubListSafely(LAST_GOLDEN_SPIRAL, minIndex, maxIndex);
        return LAST_GOLDEN_SPIRAL.size();
    }
    private static int goldenSpiralRandomRange(CommandContext<CommandSourceStack> context) {
        if (LAST_GOLDEN_SPIRAL.isEmpty()) return -1;
        applyRandomRange(LAST_GOLDEN_SPIRAL, CommandArgument.getVec3(context, XYZ), CommandArgument.getString(context, RANGE_TYPE));
        return LAST_GOLDEN_SPIRAL.size();
    }
    private static int goldenSpiral(CommandContext<CommandSourceStack> context) {
        IGoldenSpiral algorithm = BattleRoyale.getAlgorithmApi().goldenSpiral();
        LAST_GOLDEN_SPIRAL = algorithm.distributed(CommandArgument.getVec3(context, POS),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_GOLDEN_SPIRAL.size();
    }
    private static int goldenSpiralAtExecute(CommandContext<CommandSourceStack> context) {
        IGoldenSpiral algorithm = BattleRoyale.getAlgorithmApi().goldenSpiral();
        LAST_GOLDEN_SPIRAL = algorithm.distributed(context.getSource().getPosition(),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_GOLDEN_SPIRAL.size();
    }
    // TeleportScheduler
    private static int goldenSpiralTeleportGamePlayers(CommandContext<CommandSourceStack> context) {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        List<GamePlayer> gamePlayers = switch (CommandArgument.getString(context, TYPE)) {
            case GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getGamePlayers();
            case STANDING_GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getStandingGamePlayers();
            default -> new ArrayList<>();
        };
        if (gamePlayers.isEmpty() || LAST_GOLDEN_SPIRAL.isEmpty()) return 0;
        return TeleportScheduler.createWithGamePlayers(LAST_GOLDEN_SPIRAL, findGround, maxHangTime, gamePlayers)
                ? Command.SINGLE_SUCCESS : 0;
    }
    private static int goldenSpiralTeleportPlayers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        Collection<? extends Entity> players = CommandArgument.getEntities(context, ALL);
        if (players.isEmpty() || LAST_GOLDEN_SPIRAL.isEmpty()) return 0;
        return TeleportScheduler.createWithPlayers(context.getSource().getLevel().dimension(), LAST_GOLDEN_SPIRAL, findGround, maxHangTime, players)
                ? Command.SINGLE_SUCCESS : 0;
    }

    // --------ICircleGrid--------

    private static int circleGridShuffle(CommandContext<CommandSourceStack> context) {
        Collections.shuffle(LAST_CIRCLE_GRID, BattleRoyale.COMMON_RANDOM);
        return LAST_CIRCLE_GRID.size();
    }
    private static int circleGridBound(CommandContext<CommandSourceStack> context) {
        int minIndex = CommandArgument.getInteger(context, MIN_POINT) - 1;
        int maxIndex = CommandArgument.getInteger(context, MAX_POINT) - 1;
        LAST_CIRCLE_GRID = ListUtils.getSubListSafely(LAST_CIRCLE_GRID, minIndex, maxIndex);
        return LAST_CIRCLE_GRID.size();
    }
    private static int circleGridRandomRange(CommandContext<CommandSourceStack> context) {
        if (LAST_CIRCLE_GRID.isEmpty()) return -1;
        applyRandomRange(LAST_CIRCLE_GRID, CommandArgument.getVec3(context, XYZ), CommandArgument.getString(context, RANGE_TYPE));
        return LAST_CIRCLE_GRID.size();
    }
    private static int circleGrid(CommandContext<CommandSourceStack> context) {
        ICircleGrid algorithm = BattleRoyale.getAlgorithmApi().circleGrid();
        LAST_CIRCLE_GRID = algorithm.distributed(CommandArgument.getVec3(context, POS),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_CIRCLE_GRID.size();
    }
    private static int circleGridAtExecute(CommandContext<CommandSourceStack> context) {
        ICircleGrid algorithm = BattleRoyale.getAlgorithmApi().circleGrid();
        LAST_CIRCLE_GRID = algorithm.distributed(context.getSource().getPosition(),
                CommandArgument.getVec3(context, XYZ),
                CommandArgument.getInteger(context, COUNT),
                CommandArgument.getBool(context, ALLOW_ON_BORDER),
                CommandArgument.getDouble(context, GLOBAL_SHRINK_RATIO)
        );
        return LAST_CIRCLE_GRID.size();
    }
    // TeleportScheduler
    private static int circleGridTeleportGamePlayers(CommandContext<CommandSourceStack> context) {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        List<GamePlayer> gamePlayers = switch (CommandArgument.getString(context, TYPE)) {
            case GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getGamePlayers();
            case STANDING_GAME_PLAYERS -> BattleRoyale.getGameManager().getTeamManager().getStandingGamePlayers();
            default -> new ArrayList<>();
        };
        if (gamePlayers.isEmpty() || LAST_CIRCLE_GRID.isEmpty()) return 0;
        return TeleportScheduler.createWithGamePlayers(LAST_CIRCLE_GRID, findGround, maxHangTime, gamePlayers)
                ? Command.SINGLE_SUCCESS : 0;
    }
    private static int circleGridTeleportPlayers(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        boolean findGround = CommandArgument.getBool(context, FIND_GROUND);
        int maxHangTime = CommandArgument.getInteger(context, MAX_HANG_TIME);
        Collection<? extends Entity> players = CommandArgument.getEntities(context, ALL);
        if (players.isEmpty() || LAST_CIRCLE_GRID.isEmpty()) return 0;
        return TeleportScheduler.createWithPlayers(context.getSource().getLevel().dimension(), LAST_CIRCLE_GRID, findGround, maxHangTime, players)
                ? Command.SINGLE_SUCCESS : 0;
    }
}
