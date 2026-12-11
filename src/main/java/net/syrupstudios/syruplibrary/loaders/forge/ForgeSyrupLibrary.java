package net.syrupstudios.syruplibrary.loaders.forge;

//? if forge {
/*import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.api.internal.SyrupPluginLoader;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import net.syrupstudios.syruplibrary.loaders.Platform;
import net.syrupstudios.syruplibrary.command.SyrupCommands;
import net.syrupstudios.syruplibrary.loaders.forge.ForgePlatformImpl;

/^* Forge entrypoint for Syrup Library. ^/
@Mod(SyrupLibrary.MOD_ID)
public final class ForgeSyrupLibrary {
    public ForgeSyrupLibrary() {
        SyrupLibrary.initialize();
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(ForgePlatformImpl::registerPermissionNodes);
        SyrupPluginLoader.loadPlugins();
        if (Platform.INSTANCE.isClientSide()) {
            SyrupPluginLoader.loadClientPlugins();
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
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) ApiEvents.serverTick(event.getServer());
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
