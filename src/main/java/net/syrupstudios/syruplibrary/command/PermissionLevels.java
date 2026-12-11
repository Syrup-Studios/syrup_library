package net.syrupstudios.syruplibrary.command;

import net.minecraft.commands.CommandSourceStack;
//? if >=26.4 {
/*import net.minecraft.commands.CommandPermissionLevels;
*///?} elif >=1.21.11
//import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.21.11 && <26.1 {
/*import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
*///?}

/** Version-safe command permission level checks across Minecraft 1.20.1 to 26.x. */
public final class PermissionLevels {
    private PermissionLevels() {}

    //? if >=26.1 {
    /*public static boolean hasLevel(CommandSourceStack source, int level) {
        //? if >=26.4 {
        /^return (level >= 4 ? CommandPermissionLevels.LEVEL_OWNERS : CommandPermissionLevels.LEVEL_GAMEMASTERS)
                .check(source.permissions());
        ^///?} else
        return Commands.hasPermission(level >= 4 ? Commands.LEVEL_OWNERS : Commands.LEVEL_GAMEMASTERS).test(source);
    }

    public static boolean hasLevel(ServerPlayer player, int level) {
        return hasLevel(player.createCommandSourceStack(), level);
    }
    *///?} elif >=1.21.11 {
    /*private static final Method LEGACY_HAS_PERMISSION = findLegacyHasPermission();

    public static boolean hasLevel(CommandSourceStack source, int level) {
        if (LEGACY_HAS_PERMISSION != null) {
            try {
                return (boolean) LEGACY_HAS_PERMISSION.invoke(source, level);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Failed to check command permission level", exception);
            }
        }
        return Modern.hasLevel(source, level);
    }

    public static boolean hasLevel(ServerPlayer player, int level) {
        return hasLevel(player.createCommandSourceStack(), level);
    }

    private static Method findLegacyHasPermission() {
        for (Method method : CommandSourceStack.class.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers())
                    && method.getReturnType() == boolean.class
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == int.class) {
                return method;
            }
        }
        return null;
    }

    private static final class Modern {
        private static boolean hasLevel(CommandSourceStack source, int level) {
            return Commands.hasPermission(level >= 4 ? Commands.LEVEL_OWNERS : Commands.LEVEL_GAMEMASTERS).test(source);
        }
    }
    *///?} else {
    public static boolean hasLevel(CommandSourceStack source, int level) {
        return source.hasPermission(level);
    }

    public static boolean hasLevel(ServerPlayer player, int level) {
        return player.hasPermissions(level);
    }
    //?}
}
