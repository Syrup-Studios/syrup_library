package net.syrupstudios.syruplibrary.loaders.neoforge;

//? if neoforge {
/*import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.syrupstudios.syruplibrary.loaders.neoforge.client.NeoForgeClientReload;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.api.internal.SyrupPluginLoader;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import net.syrupstudios.syruplibrary.loaders.Platform;
import net.syrupstudios.syruplibrary.command.SyrupCommands;
import net.syrupstudios.syruplibrary.loaders.neoforge.NeoForgePlatformImpl;

/^* NeoForge entrypoint for Syrup Library. ^/
@Mod(SyrupLibrary.MOD_ID)
public final class NeoForgeSyrupLibrary {
    public NeoForgeSyrupLibrary(IEventBus modBus) {
        SyrupLibrary.initialize();
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(NeoForgePlatformImpl::registerPermissionNodes);
        SyrupPluginLoader.loadPlugins();
        if (Platform.INSTANCE.isClientSide()) {
            SyrupPluginLoader.loadClientPlugins();
            NeoForgeClientReload.register(modBus);
        }
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        SyrupCommands.dispatch(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        ApiEvents.serverStarting(event.getServer());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        ApiEvents.serverStarted(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        ApiEvents.serverStopping(event.getServer());
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        ApiEvents.serverStopped(event.getServer());
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Pre event) {
        ApiEvents.serverTick(event.getServer());
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ApiEvents.playerJoin(player);
    }

    @SubscribeEvent
    public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ApiEvents.playerLeave(player);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ApiEvents.playerDeath(player);
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ApiEvents.playerRespawn(player);
    }
}
*///?}
