package xiao.battleroyale.api.minecraft.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;

import java.util.function.Predicate;

public class CommandLevel {

    /**
     * 手动检查是否有足够权限
     */
    public static boolean hasPermission(CommandSourceStack sourceStack, int level) {
        // [1.20.1, 1.21.11)
//        return sourceStack.hasPermission(level);

        // [1.21.11, )
        return sourceStack.permissions()
                .hasPermission(
                        new Permission.HasCommandLevel(PermissionLevel.byId(level))
                );
    }

    /**
     * <ul>
     *     <li>[1.20.1, 26.4) 返回 {@code Predicate<CommandSourceStack>}</li>
     *     <li>[26.4, ) 返回 {@code PermissionProviderCheck<CommandSourceStack>}，裸 lambda 会让建图时的 {@code CommandBox#convertNodePermissionCheck} 抛 {@code Unsupported predicate}</li>
     * </ul>
     */
    public static Predicate<CommandSourceStack> hasPermission(int level) {
        // [1.20.1, 26.4)
        return source -> hasPermission(source, level);

        // [26.4, )
//        return new PermissionProviderCheck<>(
//                new PermissionCheck.Require(
//                        new Permission.HasCommandLevel(PermissionLevel.byId(level))
//                )
//        );
    }

    /**
     * <ul>
     *     <li>[1.20.1, 1.21.11) 返回 {@code int}</li>
     *     <li>[1.21.11, ) 返回 {@code net.minecraft.server.permissions.PermissionSet}</li>
     *     <li>调用方如需左值则使用 {@code var permission} 来跨版本编译期兼容</li>
     * </ul>
     */
    public static PermissionSet permission(int level) {
        // [1.20.1, 1.21.11)
//        return level;

        // [1.21.11, )
        return LevelBasedPermissionSet.forLevel(PermissionLevel.byId(level));
    }
}
