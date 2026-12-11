package xiao.battleroyale.api.minecraft.command;

import com.mojang.brigadier.arguments.*;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
//import net.minecraft.advancements.critereon.MinMaxBounds; // [1.20.1, 1.21.11)
//import net.minecraft.advancements.criterion.MinMaxBounds; // [1.21.11, 26.2)
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.*;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import java.util.Collection;
import java.util.EnumSet;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * <ul>
 *     <li>ojang小时候贪玩，在 26.4 对玩具乱改名；所以一次性量大管饱，力大砖飞</li>
 *     <li>传参取 1.20.1/26.4 并集，即使 26.4 用不到，来覆盖外部（调用方）编译期免移植</li>
 *     <li>对于getter返回类型跨版本不一致的则不在该封装内</li>
 * </ul>
 */
public class CommandArgument {

    /**
     * <ul>
     *     <li>[1.20.1, 26.4) 返回 {@code SuggestionProvider<CommandSourceStack>}</li>
     *     <li>[26.4, ) 返回 {@code SuggestionProvider<CommandSourceStack>}，裸 brigadier provider 会让 SuggestionBox 转换失败</li>
     * </ul>
     */
    public static SuggestionProvider<CommandSourceStack> _suggests(String[] names) {
        // [1.20.1, 26.4)
//        return (context, builder) -> SharedSuggestionProvider.suggest(names, builder);

        // [26.4, )
        return SuggestLiteralString.suggestLiteral(names);
    }

    public static ArgumentType<Boolean> _bool() {
//        return BoolArgumentType.bool();
        return BooleanArgument.bool();
    }

    public static ArgumentType<Integer> _int() {
//        return IntegerArgumentType.integer();
        return IntegerArgument.integer();
    }
    public static ArgumentType<Integer> _int(int min) {
//        return IntegerArgumentType.integer(min);
        return IntegerArgument.integer(min);
    }
    public static ArgumentType<Integer> _int(int min, int max) {
//        return IntegerArgumentType.integer(min, max);
        return IntegerArgument.integer(min, max);
    }

    public static ArgumentType<Long> _long() {
//        return LongArgumentType.longArg();
        return LongArgument.longArg();
    }
    public static ArgumentType<Long> _long(long min) {
//        return LongArgumentType.longArg(min);
        return LongArgument.longArg(min);
    }
    public static ArgumentType<Long> _long(long min, long max) {
//        return LongArgumentType.longArg(min, max);
        return LongArgument.longArg(min, max);
    }

    public static ArgumentType<Double> _double() {
//        return DoubleArgumentType.doubleArg();
        return DoubleArgument.doubleArg();
    }
    public static ArgumentType<Double> _double(double min) {
//        return DoubleArgumentType.doubleArg(min);
        return DoubleArgument.doubleArg(min);
    }
    public static ArgumentType<Double> _double(double min, double max) {
//        return DoubleArgumentType.doubleArg(min, max);
        return DoubleArgument.doubleArg(min, max);
    }

    public static ArgumentType<Float> _float() {
//        return FloatArgumentType.floatArg();
        return FloatArgument.floatArg();
    }
    public static ArgumentType<Float> _float(float min) {
//        return FloatArgumentType.floatArg(min);
        return FloatArgument.floatArg(min);
    }
    public static ArgumentType<Float> _float(float min, float max) {
//        return FloatArgumentType.floatArg(min, max);
        return FloatArgument.floatArg(min, max);
    }

    public static ArgumentType<String> _word() {
//        return StringArgumentType.word();
        return StringArgument.word();
    }
    public static ArgumentType<String> _string() {
//        return StringArgumentType.string();
        return StringArgument.string();
    }
    public static ArgumentType<String> _greedyString() {
//        return StringArgumentType.greedyString();
        return StringArgument.greedyString();
    }

    public static ArgumentType<EntitySelector> _entity() {
        return EntityArgument.entity();
    }
    public static ArgumentType<EntitySelector> _entities() {
        return EntityArgument.entities();
    }
    public static ArgumentType<EntitySelector> _player() {
        return EntityArgument.player();
    }
    public static ArgumentType<EntitySelector> _players() {
        return EntityArgument.players();
    }

    public static ArgumentType<Identifier> _location() {
        return IdentifierArgument.id();
    }

    public static ArgumentType<NbtPathArgument.NbtPath> _nbtPath() {
        return NbtPathArgument.nbtPath();
    }

    public static ArgumentType<Coordinates> _rotation() {
        return RotationArgument.rotation();
    }

    public static ArgumentType<Coordinates> _vec2() {
        return Vec2Argument.vec2();
    }
    public static ArgumentType<Coordinates> _vec2(boolean centerCorrect) {
        return Vec2Argument.vec2(centerCorrect);
    }

    public static ArgumentType<Coordinates> _vec3() {
        return Vec3Argument.vec3();
    }
    public static ArgumentType<Coordinates> _vec3(boolean centerCorrect) {
        return Vec3Argument.vec3(centerCorrect);
    }

    public static ArgumentType<AngleArgument.SingleAngle> _angle() {
        return AngleArgument.angle();
    }

    public static ArgumentType<Component> _textComponent(CommandBuildContext context) {
//        return ComponentArgument.textComponent();
//        return ComponentArgument.textComponent(context);
        return ComponentArgument.textComponent();
    }

    public static ArgumentType<CompoundTag> _compoundTag() {
        return CompoundTagArgument.compoundTag();
    }

    public static ArgumentType<Tag> _nbtTag() {
        return NbtTagArgument.nbtTag();
    }

    public static ArgumentType<ResourceKey<Level>> _dimension() {
        return DimensionArgument.dimension();
    }

    public static ArgumentType<EntityAnchorArgument.Anchor> _anchor() {
        return EntityAnchorArgument.anchor();
    }

    public static ArgumentType<GameType> _gameMode() {
        return GameModeArgument.gameMode();
    }

    public static ArgumentType<GameProfileArgument.Result> _gameProfile() {
        return GameProfileArgument.gameProfile();
    }

    public static ArgumentType<Heightmap.Types> _heightmap() {
        return HeightmapTypeArgument.heightmap();
    }

    public static ArgumentType<MessageArgument.Message> _message() {
        return MessageArgument.message();
    }

    public static ArgumentType<String> _objective() {
        return ObjectiveArgument.objective();
    }

    public static ArgumentType<ObjectiveCriteria> _criteria() {
        return ObjectiveCriteriaArgument.criteria();
    }

    public static ArgumentType<OperationArgument.Operation> _operation() {
        return OperationArgument.operation();
    }

    public static ArgumentType<ParticleOptions> _particle(CommandBuildContext context) {
//        return ParticleArgument.particle(context);
        return ParticleArgument.particle();
    }

    public static ArgumentType<MinMaxBounds.Ints> _intRange() {
        return RangeArgument.intRange();
    }
    public static ArgumentType<MinMaxBounds.Doubles> _floatRange() {
        return RangeArgument.floatRange();
    }

    public static <T> ArgumentType<Holder.Reference<?>> _resource(CommandBuildContext context, ResourceKey<? extends Registry<T>> key) {
//        return ResourceArgument.resource(context, key);
        return ResourceArgument.resource(key);
    }

    public static <T> ArgumentType<ResourceOrTagArgument.Result<?>> _resourceOrTag(CommandBuildContext context, ResourceKey<? extends Registry<T>> key) {
//        return ResourceOrTagArgument.resourceOrTag(context, key);
        return ResourceOrTagArgument.resourceOrTag(key);
    }

    public static ArgumentType<ScoreHolderArgument.Result> _scoreHolder() {
        return ScoreHolderArgument.scoreHolder();
    }
    public static ArgumentType<ScoreHolderArgument.Result> _scoreHolders() {
        return ScoreHolderArgument.scoreHolders();
    }

    public static ArgumentType<DisplaySlot> _displaySlot() {
        return ScoreboardSlotArgument.displaySlot();
    }

    public static ArgumentType<Integer> _slot() {
        return SlotArgument.slot();
    }

    public static ArgumentType<String> _team() {
        return TeamArgument.team();
    }

    public static ArgumentType<Mirror> _templateMirror() {
        return TemplateMirrorArgument.templateMirror();
    }

    public static ArgumentType<Rotation> _templateRotation() {
        return TemplateRotationArgument.templateRotation();
    }

    public static ArgumentType<Integer> _time() {
//        return TimeArgument.time();
        return TimeArgument.unboundedTime();
    }
    public static ArgumentType<Integer> _time(int min) {
        return TimeArgument.time(min);
    }

    public static ArgumentType<UUID> _uuid() {
        return UuidArgument.uuid();
    }

    public static ArgumentType<BlockPredicateArgument.Result> _blockPredicate(CommandBuildContext context) {
//        return BlockPredicateArgument.blockPredicate(context);
        return BlockPredicateArgument.blockPredicate();
    }

    public static ArgumentType<BlockInput> _block(CommandBuildContext context) {
//        return BlockStateArgument.block(context);
        return BlockStateArgument.block();
    }

    public static ArgumentType<Coordinates> _blockPos() {
        return BlockPosArgument.blockPos();
    }

    public static ArgumentType<Coordinates> _columnPos() {
        return ColumnPosArgument.columnPos();
    }

    public static ArgumentType<EnumSet<Direction.Axis>> _swizzle() {
        return SwizzleArgument.swizzle();
    }

    /**
     * {@link #getFunctions} 各版本返回值不同
     */
    public static ArgumentType<FunctionArgument.Result> _functions() {
        return FunctionArgument.functions();
    }

    public static ArgumentType<ItemInput> _item(CommandBuildContext context) {
//        return ItemArgument.item(context);
        return ItemArgument.item();
    }

    public static ArgumentType<ItemPredicateArgument.Result> _itemPredicate(CommandBuildContext context) {
//        return ItemPredicateArgument.itemPredicate(context);
        return ItemPredicateArgument.itemPredicate();
    }

    public static boolean getBool(CommandContext<CommandSourceStack> context, String name) {
//        return BoolArgumentType.getBool(context, name);
        return BooleanArgument.getBool(context, name);
    }

    public static int getInteger(CommandContext<CommandSourceStack> context, String name) {
//        return IntegerArgumentType.getInteger(context, name);
        return IntegerArgument.getInteger(context, name);
    }

    public static long getLong(CommandContext<CommandSourceStack> context, String name) {
//        return LongArgumentType.getLong(context, name);
        return LongArgument.getLong(context, name);
    }

    public static double getDouble(CommandContext<CommandSourceStack> context, String name) {
//        return DoubleArgumentType.getDouble(context, name);
        return DoubleArgument.getDouble(context, name);
    }

    public static float getFloat(CommandContext<CommandSourceStack> context, String name) {
//        return FloatArgumentType.getFloat(context, name);
        return FloatArgument.getFloat(context, name);
    }

    public static String getString(CommandContext<CommandSourceStack> context, String name) {
//        return StringArgumentType.getString(context, name);
        return StringArgument.getString(context, name);
    }

    public static Entity getEntity(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getEntity(context, name);
    }
    public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getEntities(context, name);
    }
    public static ServerPlayer getPlayer(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayer(context, name);
    }
    public static Collection<ServerPlayer> getPlayers(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return EntityArgument.getPlayers(context, name);
    }

    public static Identifier getLocation(CommandContext<CommandSourceStack> context, String name) {
        return IdentifierArgument.getId(context, name);
    }

    public static NbtPathArgument.NbtPath getNbtPath(CommandContext<CommandSourceStack> context, String name) {
        return NbtPathArgument.getPath(context, name);
    }

    public static Coordinates getRotation(CommandContext<CommandSourceStack> context, String name) {
        return RotationArgument.getRotation(context, name);
    }

    public static Vec2 getVec2(CommandContext<CommandSourceStack> context, String name) {
        return Vec2Argument.getVec2(context, name);
    }

    public static Vec3 getVec3(CommandContext<CommandSourceStack> context, String name) {
        return Vec3Argument.getVec3(context, name);
    }

    public static float getAngle(CommandContext<CommandSourceStack> context, String name) {
        return AngleArgument.getAngle(context, name);
    }

    public static Component getComponent(CommandContext<CommandSourceStack> context, String name) {
//        return ComponentArgument.getComponent(context, name);
        return ComponentArgument.getRawComponent(context, name);
    }

    public static CompoundTag getCompoundTag(CommandContext<CommandSourceStack> context, String name) {
        return CompoundTagArgument.getCompoundTag(context, name);
    }

    public static Tag getNbtTag(CommandContext<CommandSourceStack> context, String name) {
        return NbtTagArgument.getNbtTag(context, name);
    }

    public static ServerLevel getDimension(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return DimensionArgument.getDimension(context, name);
    }

    public static EntityAnchorArgument.Anchor getAnchor(CommandContext<CommandSourceStack> context, String name) {
        return EntityAnchorArgument.getAnchor(context, name);
    }

    public static GameType getGameMode(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return GameModeArgument.getGameMode(context, name);
    }

    public static Heightmap.Types getHeightmap(CommandContext<CommandSourceStack> context, String name) {
        return HeightmapTypeArgument.getHeightmap(context, name);
    }

    public static Component getMessage(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return MessageArgument.getMessage(context, name);
    }
    public static void resolveChatMessage(CommandContext<CommandSourceStack> context, String name, Consumer<PlayerChatMessage> task) throws CommandSyntaxException {
        MessageArgument.resolveChatMessage(context, name, task);
    }

    public static Objective getObjective(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ObjectiveArgument.getObjective(context, name);
    }
    public static Objective getWritableObjective(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ObjectiveArgument.getWritableObjective(context, name);
    }

    public static ObjectiveCriteria getCriteria(CommandContext<CommandSourceStack> context, String name) {
        return ObjectiveCriteriaArgument.getCriteria(context, name);
    }

    public static OperationArgument.Operation getOperation(CommandContext<CommandSourceStack> context, String name) {
        return OperationArgument.getOperation(context, name);
    }

    public static ParticleOptions getParticle(CommandContext<CommandSourceStack> context, String name) {
        return ParticleArgument.getParticle(context, name);
    }

    /**
     * 如需左值建议用 {@code var}
     * <ul>
     *     <li>[1.20.1, 1.21.11) {@code net.minecraft.advancements.critereon.MinMaxBounds}</li>
     *     <li>[1.21.11, 26.2) {@code net.minecraft.advancements.criterion.MinMaxBounds}</li>
     *     <li>[26.2, ) {@code net.minecraft.advancements.predicates.MinMaxBounds}</li>
     * </ul>
     */
    public static MinMaxBounds.Ints getIntRange(CommandContext<CommandSourceStack> context, String name) {
        return RangeArgument.Ints.getRange(context, name);
    }
    public static MinMaxBounds.Doubles getFloatRange(CommandContext<CommandSourceStack> context, String name) {
        return RangeArgument.Floats.getRange(context, name);
    }

    public static <T> Holder.Reference<T> getResource(CommandContext<CommandSourceStack> context, String name, ResourceKey<Registry<T>> key) throws CommandSyntaxException {
        return ResourceArgument.getResource(context, name, key);
    }
    public static Holder.Reference<Attribute> getAttribute(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ResourceArgument.getAttribute(context, name);
    }
    public static Holder.Reference<Structure> getStructure(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
//        return ResourceArgument.getStructure(context, name);
//        return ResourceKeyArgument.getStructure(context, name);
        return ResourceArgument.getStructure(context, name);
    }
    public static Holder.Reference<EntityType<?>> getSummonableEntityType(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ResourceArgument.getSummonableEntityType(context, name);
    }
    public static Holder.Reference<Enchantment> getEnchantment(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return ResourceArgument.getEnchantment(context, name);
    }

    public static <T> ResourceOrTagArgument.Result<T> getResourceOrTag(CommandContext<CommandSourceStack> context, String name, ResourceKey<Registry<T>> key) throws CommandSyntaxException {
        return ResourceOrTagArgument.getResourceOrTag(context, name, key);
    }

    public static int getSlot(CommandContext<CommandSourceStack> context, String name) {
        return SlotArgument.getSlot(context, name);
    }

    public static PlayerTeam getTeam(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return TeamArgument.getTeam(context, name);
    }

    public static Mirror getMirror(CommandContext<CommandSourceStack> context, String name) {
        return TemplateMirrorArgument.getMirror(context, name);
    }

    public static Rotation getTemplateRotation(CommandContext<CommandSourceStack> context, String name) {
        return TemplateRotationArgument.getRotation(context, name);
    }

    public static UUID getUuid(CommandContext<CommandSourceStack> context, String name) {
        return UuidArgument.getUuid(context, name);
    }

    public static Predicate<BlockInWorld> getBlockPredicate(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return BlockPredicateArgument.getBlockPredicate(context, name);
    }

    public static BlockInput getBlock(CommandContext<CommandSourceStack> context, String name) {
        return BlockStateArgument.getBlock(context, name);
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return BlockPosArgument.getLoadedBlockPos(context, name);
    }
    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> context, ServerLevel level, String name) throws CommandSyntaxException {
        return BlockPosArgument.getLoadedBlockPos(context, level, name);
    }
    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> context, String name) {
        return BlockPosArgument.getBlockPos(context, name);
    }
    public static BlockPos getSpawnablePos(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return BlockPosArgument.getSpawnablePos(context, name);
    }

    public static ColumnPos getColumnPos(CommandContext<CommandSourceStack> context, String name) {
        return ColumnPosArgument.getColumnPos(context, name);
    }

    public static EnumSet<Direction.Axis> getSwizzle(CommandContext<CommandSourceStack> context, String name) {
        return SwizzleArgument.getSwizzle(context, name);
    }

    /**
     * <ul>
     *     <li>[1.20.1, 1.21.1) 返回 {@code net.minecraft.commands.CommandFunction}</li>
     *     <li>[1.21.1, ) 返回 {@code net.minecraft.commands.functions.CommandFunction<CommandSourceStack>}</li>
     * </ul>
     */
    public static Collection<CommandFunction<CommandSourceStack>> getFunctions(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return FunctionArgument.getFunctions(context, name);
    }

    public static <S> ItemInput getItem(CommandContext<S> context, String name) {
        return ItemArgument.getItem(context, name);
    }
}
