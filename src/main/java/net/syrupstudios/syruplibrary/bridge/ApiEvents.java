package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.syrupstudios.syruplibrary.api.event.SyrupChatEvent;
import net.syrupstudios.syruplibrary.api.event.SyrupCommandEvent;
import net.syrupstudios.syruplibrary.api.event.SyrupDisplayNameEvent;
import net.syrupstudios.syruplibrary.api.event.SyrupEvents;

import java.util.List;

/** Receives loader lifecycle, tick, and player callbacks and forwards them to {@link SyrupEvents}. */
public final class ApiEvents {
    private static final ThreadLocal<Boolean> IN_DISPLAY_NAME = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private ApiEvents() {}

    public static void serverStarting(MinecraftServer server) {
        ServerHolder.set(server);
    }

    public static void serverStarted(MinecraftServer server) {
        ServerHolder.set(server);
        ApiServer api = new ApiServer(server);
        SyrupEvents.SERVER_STARTED.fire(listener -> listener.accept(api));
    }

    public static void serverStopping(MinecraftServer server) {
        ServerHolder.set(server);
        ApiServer api = new ApiServer(server);
        SyrupEvents.SERVER_STOPPING.fire(listener -> listener.accept(api));
    }

    public static void serverStopped(MinecraftServer server) {
        ServerHolder.clear();
    }

    public static void serverTick(MinecraftServer server) {
        ServerHolder.set(server);
        ApiServer api = new ApiServer(server);
        SyrupEvents.SERVER_TICK.fire(listener -> listener.accept(api));
    }

    public static void playerJoin(ServerPlayer player) {
        ApiPlayer api = ApiPlayer.of(player);
        SyrupEvents.PLAYER_JOIN.fire(listener -> listener.accept(api));
    }

    public static void playerLeave(ServerPlayer player) {
        ApiPlayer api = ApiPlayer.of(player);
        api.leavingPlayer = player;
        try {
            SyrupEvents.PLAYER_LEAVE.fire(listener -> listener.accept(api));
        } finally {
            api.leavingPlayer = null;
        }
    }

    public static void playerDeath(ServerPlayer player) {
        ApiPlayer api = ApiPlayer.of(player);
        SyrupEvents.PLAYER_DEATH.fire(listener -> listener.accept(api));
    }

    public static void playerRespawn(ServerPlayer player) {
        ApiPlayer api = ApiPlayer.of(player);
        SyrupEvents.PLAYER_RESPAWN.fire(listener -> listener.accept(api));
    }

    public static void playerGameModeChange(ServerPlayer player) {
        ApiPlayer api = ApiPlayer.of(player);
        SyrupEvents.PLAYER_GAME_MODE_CHANGE.fire(listener -> listener.accept(api));
    }

    public static void playerVanillaTeleport(ServerPlayer player) {
        if (ServerHolder.get() == null || !SyrupEvents.PLAYER_VANILLA_TELEPORT.hasListeners()) {
            return;
        }
        ApiPlayer api = ApiPlayer.of(player);
        SyrupEvents.PLAYER_VANILLA_TELEPORT.fire(listener -> listener.accept(api));
    }

    public static boolean playerChat(ServerPlayer player, String message) {
        if (ServerHolder.get() == null || !SyrupEvents.PLAYER_CHAT.hasListeners()) {
            return false;
        }
        SyrupChatEvent event = new SyrupChatEvent(ApiPlayer.of(player), message);
        SyrupEvents.PLAYER_CHAT.fire(listener -> listener.accept(event));
        return event.isCancelled();
    }

    public static boolean commandExecute(CommandSourceStack source, String command) {
        if (ServerHolder.get() == null || !SyrupEvents.COMMAND_EXECUTE.hasListeners()) {
            return false;
        }
        SyrupCommandEvent event = new SyrupCommandEvent(new ApiCommandSource(source), command);
        SyrupEvents.COMMAND_EXECUTE.fire(listener -> listener.accept(event));
        return event.isCancelled();
    }

    public static boolean hasDisplayNameListeners() {
        return ServerHolder.get() != null && SyrupEvents.PLAYER_DISPLAY_NAME.hasListeners();
    }

    public static Component vanillaDisplayName(ServerPlayer player) {
        boolean prev = IN_DISPLAY_NAME.get();
        IN_DISPLAY_NAME.set(Boolean.TRUE);
        try {
            return player.getDisplayName();
        } finally {
            IN_DISPLAY_NAME.set(prev);
        }
    }

    public static Component applyDisplayName(ServerPlayer player, Component original, boolean tabList) {
        if (ServerHolder.get() == null || !SyrupEvents.PLAYER_DISPLAY_NAME.hasListeners() || original == null || IN_DISPLAY_NAME.get()) {
            return null;
        }
        SyrupDisplayNameEvent event = new SyrupDisplayNameEvent(ApiPlayer.of(player), tabList);
        IN_DISPLAY_NAME.set(Boolean.TRUE);
        try {
            SyrupEvents.PLAYER_DISPLAY_NAME.fire(listener -> listener.accept(event));
        } finally {
            IN_DISPLAY_NAME.set(Boolean.FALSE);
        }
        if (!event.isModified()) {
            return null;
        }

        Component base = event.nickname()
                .map(nick -> (Component) Component.empty().withStyle(original.getStyle()).append(TextConverter.toMinecraft(nick)))
                .orElse(original);

        List<net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component> prefixes = event.prefixes();
        List<net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component> suffixes = event.suffixes();
        if (prefixes.isEmpty() && suffixes.isEmpty()) {
            return base;
        }

        MutableComponent result = Component.empty();
        for (var prefix : prefixes) {
            result.append(TextConverter.toMinecraft(prefix));
        }
        result.append(base);
        for (var suffix : suffixes) {
            result.append(TextConverter.toMinecraft(suffix));
        }
        return result;
    }
}
