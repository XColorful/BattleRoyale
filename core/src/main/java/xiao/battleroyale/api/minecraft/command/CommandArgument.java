package xiao.battleroyale.api.minecraft.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.commands.arguments.NbtTagArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ObjectiveCriteriaArgument;
import net.minecraft.commands.arguments.OperationArgument;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.commands.arguments.RangeArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.commands.arguments.ScoreboardSlotArgument;
import net.minecraft.commands.arguments.SlotArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.commands.arguments.TeamArgument;
import net.minecraft.commands.arguments.TemplateMirrorArgument;
import net.minecraft.commands.arguments.TemplateRotationArgument;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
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

    public static BoolArgumentType _bool() {
        return BoolArgumentType.bool();
    }

    public static IntegerArgumentType _int() {
        return IntegerArgumentType.integer();
    }
    public static IntegerArgumentType _int(int min) {
        return IntegerArgumentType.integer(min);
    }
    public static IntegerArgumentType _int(int min, int max) {
        return IntegerArgumentType.integer(min, max);
    }

    public static LongArgumentType _long() {
        return LongArgumentType.longArg();
    }
    public static LongArgumentType _long(long min) {
        return LongArgumentType.longArg(min);
    }
    public static LongArgumentType _long(long min, long max) {
        return LongArgumentType.longArg(min, max);
    }

    public static DoubleArgumentType _double() {
        return DoubleArgumentType.doubleArg();
    }
    public static DoubleArgumentType _double(double min) {
        return DoubleArgumentType.doubleArg(min);
    }
    public static DoubleArgumentType _double(double min, double max) {
        return DoubleArgumentType.doubleArg(min, max);
    }

    public static FloatArgumentType _float() {
        return FloatArgumentType.floatArg();
    }
    public static FloatArgumentType _float(float min) {
        return FloatArgumentType.floatArg(min);
    }
    public static FloatArgumentType _float(float min, float max) {
        return FloatArgumentType.floatArg(min, max);
    }

    public static StringArgumentType _word() {
        return StringArgumentType.word();
    }
    public static StringArgumentType _string() {
        return StringArgumentType.string();
    }
    public static StringArgumentType _greedyString() {
        return StringArgumentType.greedyString();
    }

    public static EntityArgument _entity() {
        return EntityArgument.entity();
    }
    public static EntityArgument _entities() {
        return EntityArgument.entities();
    }
    public static EntityArgument _player() {
        return EntityArgument.player();
    }
    public static EntityArgument _players() {
        return EntityArgument.players();
    }

    public static ResourceLocationArgument _location() {
        return ResourceLocationArgument.id();
    }

    public static NbtPathArgument _nbtPath() {
        return NbtPathArgument.nbtPath();
    }

    public static RotationArgument _rotation() {
        return RotationArgument.rotation();
    }

    public static Vec2Argument _vec2() {
        return Vec2Argument.vec2();
    }
    public static Vec2Argument _vec2(boolean centerCorrect) {
        return Vec2Argument.vec2(centerCorrect);
    }

    public static Vec3Argument _vec3() {
        return Vec3Argument.vec3();
    }
    public static Vec3Argument _vec3(boolean centerCorrect) {
        return Vec3Argument.vec3(centerCorrect);
    }

    public static AngleArgument _angle() {
        return AngleArgument.angle();
    }

    public static ComponentArgument _textComponent() {
        return ComponentArgument.textComponent();
    }

    public static CompoundTagArgument _compoundTag() {
        return CompoundTagArgument.compoundTag();
    }

    public static NbtTagArgument _nbtTag() {
        return NbtTagArgument.nbtTag();
    }

    public static DimensionArgument _dimension() {
        return DimensionArgument.dimension();
    }

    public static EntityAnchorArgument _anchor() {
        return EntityAnchorArgument.anchor();
    }

    public static GameModeArgument _gameMode() {
        return GameModeArgument.gameMode();
    }

    public static GameProfileArgument _gameProfile() {
        return GameProfileArgument.gameProfile();
    }

    public static HeightmapTypeArgument _heightmap() {
        return HeightmapTypeArgument.heightmap();
    }

    public static MessageArgument _message() {
        return MessageArgument.message();
    }

    public static ObjectiveArgument _objective() {
        return ObjectiveArgument.objective();
    }

    public static ObjectiveCriteriaArgument _criteria() {
        return ObjectiveCriteriaArgument.criteria();
    }

    public static OperationArgument _operation() {
        return OperationArgument.operation();
    }

    public static ParticleArgument _particle(CommandBuildContext context) {
        return ParticleArgument.particle(context);
    }

    public static RangeArgument.Ints _intRange() {
        return RangeArgument.intRange();
    }
    public static RangeArgument.Floats _floatRange() {
        return RangeArgument.floatRange();
    }

    public static <T> ResourceArgument<T> _resource(CommandBuildContext context, ResourceKey<? extends Registry<T>> key) {
        return ResourceArgument.resource(context, key);
    }

    public static <T> ResourceOrTagArgument<T> _resourceOrTag(CommandBuildContext context, ResourceKey<? extends Registry<T>> key) {
        return ResourceOrTagArgument.resourceOrTag(context, key);
    }

    public static ScoreHolderArgument _scoreHolder() {
        return ScoreHolderArgument.scoreHolder();
    }
    public static ScoreHolderArgument _scoreHolders() {
        return ScoreHolderArgument.scoreHolders();
    }

    public static ScoreboardSlotArgument _displaySlot() {
        return ScoreboardSlotArgument.displaySlot();
    }

    public static SlotArgument _slot() {
        return SlotArgument.slot();
    }

    public static TeamArgument _team() {
        return TeamArgument.team();
    }

    public static StringRepresentableArgument<Mirror> _templateMirror() {
        return TemplateMirrorArgument.templateMirror();
    }

    public static TemplateRotationArgument _templateRotation() {
        return TemplateRotationArgument.templateRotation();
    }

    public static TimeArgument _time() {
        return TimeArgument.time();
    }
    public static TimeArgument _time(int min) {
        return TimeArgument.time(min);
    }

    public static UuidArgument _uuid() {
        return UuidArgument.uuid();
    }

    public static BlockPredicateArgument _blockPredicate(CommandBuildContext context) {
        return BlockPredicateArgument.blockPredicate(context);
    }

    public static BlockStateArgument _block(CommandBuildContext context) {
        return BlockStateArgument.block(context);
    }

    public static BlockPosArgument _blockPos() {
        return BlockPosArgument.blockPos();
    }

    public static ColumnPosArgument _columnPos() {
        return ColumnPosArgument.columnPos();
    }

    public static SwizzleArgument _swizzle() {
        return SwizzleArgument.swizzle();
    }

    public static FunctionArgument _functions() {
        return FunctionArgument.functions();
    }

    public static ItemArgument _item(CommandBuildContext context) {
        return ItemArgument.item(context);
    }

    public static ItemPredicateArgument _itemPredicate(CommandBuildContext context) {
        return ItemPredicateArgument.itemPredicate(context);
    }

    public static boolean getBool(CommandContext<CommandSourceStack> context, String name) {
        return BoolArgumentType.getBool(context, name);
    }

    public static int getInteger(CommandContext<CommandSourceStack> context, String name) {
        return IntegerArgumentType.getInteger(context, name);
    }

    public static long getLong(CommandContext<CommandSourceStack> context, String name) {
        return LongArgumentType.getLong(context, name);
    }

    public static double getDouble(CommandContext<CommandSourceStack> context, String name) {
        return DoubleArgumentType.getDouble(context, name);
    }

    public static float getFloat(CommandContext<CommandSourceStack> context, String name) {
        return FloatArgumentType.getFloat(context, name);
    }

    public static String getString(CommandContext<CommandSourceStack> context, String name) {
        return StringArgumentType.getString(context, name);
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

    public static ResourceLocation getLocation(CommandContext<CommandSourceStack> context, String name) {
        return ResourceLocationArgument.getId(context, name);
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
        return ComponentArgument.getComponent(context, name);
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

    public static Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return FunctionArgument.getFunctions(context, name);
    }

    public static <S> ItemInput getItem(CommandContext<S> context, String name) {
        return ItemArgument.getItem(context, name);
    }
}
