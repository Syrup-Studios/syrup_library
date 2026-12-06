package net.syrupstudios.syruplibrary.loaders.fabric;

//? if fabric {
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.api.internal.SyrupPluginLoader;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import net.syrupstudios.syruplibrary.command.SyrupCommands;

/** Fabric entrypoint for Syrup Library. */
public final class FabricSyrupLibrary implements ModInitializer {
    @Override
    public void onInitialize() {
        SyrupLibrary.initialize();
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
                SyrupCommands.dispatch(dispatcher));

        ServerLifecycleEvents.SERVER_STARTING.register(ApiEvents::serverStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(ApiEvents::serverStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(ApiEvents::serverStopping);
        ServerLifecycleEvents.SERVER_STOPPED.register(ApiEvents::serverStopped);
        ServerTickEvents.START_SERVER_TICK.register(ApiEvents::serverTick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ApiEvents.playerJoin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                ApiEvents.playerLeave(handler.getPlayer()));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) ApiEvents.playerDeath(player);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                ApiEvents.playerRespawn(newPlayer));

        SyrupPluginLoader.loadPlugins();
    }
}
//?}
