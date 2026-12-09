package xiao.battleroyale.api.minecraft;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;

/**
 * 历史遗留的原因，这个位置留一个代理类
 * 26.4 ojang 这么改 command 那得提高警戒加大力度防御了
 */
@Deprecated(forRemoval = false)
public class CommandLevel {

    public static boolean hasPermission(CommandSourceStack sourceStack, int level) {
        return xiao.battleroyale.api.minecraft.command.CommandLevel.hasPermission(sourceStack, level);
    }

    public static Predicate<CommandSourceStack> hasPermission(int level) {
        return xiao.battleroyale.api.minecraft.command.CommandLevel.hasPermission(level);
    }

    public static int permission(int level) {
        return xiao.battleroyale.api.minecraft.command.CommandLevel.permission(level);
    }
}