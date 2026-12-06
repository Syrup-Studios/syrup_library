package net.syrupstudios.syruplibrary.loaders.fabric;

//? if fabric {
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.commands.CommandSourceStack;
import net.syrupstudios.syruplibrary.command.PermissionLevels;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.nio.file.Path;
import java.util.function.Predicate;

/** Fabric implementation of shared loader services. */
public final class FabricPlatformImpl implements Platform {
    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isClientSide() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public boolean isServerSide() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
    }

    @Override
    public Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir().toAbsolutePath().normalize();
    }

    @Override
    public String loader() {
        return "fabric";
    }

    @Override
    public String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    @Override
    public Predicate<CommandSourceStack> commandPermission(String modId, String node, boolean allowByDefault) {
        return commandPermission(modId, node, vanillaFallback(allowByDefault));
    }

    @Override
    public Predicate<CommandSourceStack> commandPermission(String modId, String node,
                                                           Predicate<CommandSourceStack> fallback) {
        // The Fabric Permissions API is used on every version, so node names match the other loaders.
        // It is not bundled. Permission mods such as LuckPerms provide it.
        if (!FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0")) return fallback;
        String key = modId + "." + node;
        return source -> luckoPermission(source, key, fallback);
    }

    private static boolean luckoPermission(CommandSourceStack source, String key,
                                           Predicate<CommandSourceStack> fallback) {
        TriState value = Permissions.getPermissionValue(source, key);
        return value == TriState.DEFAULT ? fallback.test(source) : value.get();
    }

    private static Predicate<CommandSourceStack> vanillaFallback(boolean allowByDefault) {
        return source -> allowByDefault || PermissionLevels.hasLevel(source, 2);
    }
}
//?}
