package net.syrupstudios.syruplibrary.loaders.neoforge;

//? if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.4.1
//import net.minecraft.server.permissions.PermissionSetSupplier;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import net.syrupstudios.syruplibrary.command.PermissionLevels;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import java.util.function.Predicate;

/^* NeoForge implementation of shared loader services. ^/
public final class NeoForgePlatformImpl implements Platform {
    private static final Map<String, PermissionNode<Boolean>> PERMISSION_NODES = new LinkedHashMap<>();
    private static final Map<String, Predicate<CommandSourceStack>> FALLBACKS = new ConcurrentHashMap<>();
    private static final Set<PermissionNode<?>> REGISTERED_NODES = ConcurrentHashMap.newKeySet();

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isClientSide() {
        //? if >=1.21.11 {
        /^return FMLEnvironment.getDist() == Dist.CLIENT;
        ^///?} else
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public boolean isServerSide() {
        //? if >=1.21.11 {
        /^return FMLEnvironment.getDist() == Dist.DEDICATED_SERVER;
        ^///?} else
        return FMLEnvironment.dist == Dist.DEDICATED_SERVER;
    }

    @Override
    public Path configDirectory() {
        return FMLPaths.CONFIGDIR.get().toAbsolutePath().normalize();
    }

    @Override
    public String loader() {
        return "neoforge";
    }

    @Override
    public String minecraftVersion() {
        return ModList.get().getModContainerById("minecraft")
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("unknown");
    }

    @Override
    public Predicate<CommandSourceStack> commandPermission(String modId, String node, boolean allowByDefault) {
        PermissionNode<Boolean> permission = PERMISSION_NODES.computeIfAbsent(modId + "." + node, key ->
                new PermissionNode<>(modId, node, PermissionTypes.BOOLEAN,
                        (target, uuid, context) -> allowByDefault || vanillaFallback(playerOf(target))
                ));
        return source -> source.getEntity() instanceof ServerPlayer player && REGISTERED_NODES.contains(permission)
                ? PermissionAPI.getPermission(player, permission)
                : allowByDefault || vanillaFallback(source);
    }

    @Override
    public Predicate<CommandSourceStack> commandPermission(String modId, String node,
                                                           Predicate<CommandSourceStack> fallback) {
        String key = modId + "." + node;
        // The resolver reads the newest fallback, because a reload rebuilds the command tree.
        FALLBACKS.put(key, fallback);
        PermissionNode<Boolean> permission = PERMISSION_NODES.computeIfAbsent(key, ignored ->
                new PermissionNode<>(modId, node, PermissionTypes.BOOLEAN, (target, uuid, context) -> {
                    ServerPlayer player = playerOf(target);
                    return player != null && FALLBACKS.get(key).test(player.createCommandSourceStack());
                }));
        return source -> source.getEntity() instanceof ServerPlayer player && REGISTERED_NODES.contains(permission)
                ? PermissionAPI.getPermission(player, permission)
                : fallback.test(source);
    }

    /^* Returns the player of a permission check, or null for an offline player or a source without a player. ^/
    //? if >=26.4.1 {
    /^private static ServerPlayer playerOf(PermissionSetSupplier target) {
        return target == null ? null : target.player();
    }
    ^///?} else {
    private static ServerPlayer playerOf(ServerPlayer target) {
        return target;
    }
    //?}

    private static boolean vanillaFallback(ServerPlayer player) {
        return player != null && PermissionLevels.hasLevel(player, 2);
    }

    private static boolean vanillaFallback(CommandSourceStack source) {
        return PermissionLevels.hasLevel(source, 2);
    }

    static Collection<PermissionNode<?>> permissionNodes() {
        return new ArrayList<>(PERMISSION_NODES.values());
    }

    public static void registerPermissionNodes(PermissionGatherEvent.Nodes event) {
        Collection<PermissionNode<?>> nodes = permissionNodes();
        REGISTERED_NODES.clear();
        REGISTERED_NODES.addAll(nodes);
        event.addNodes(nodes);
    }
}
*///?}
