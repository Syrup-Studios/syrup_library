package net.syrupstudios.syruplibrary.loaders.neoforge.client;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.syrupstudios.syruplibrary.api.client.SyrupClientEvents;
//? if >=26 {
/*import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
*///?} elif >=1.21.2 {
/*import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.neoforged.bus.api.Event;
import java.lang.reflect.Method;
*///?} else {
/*import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
*///?}

public final class NeoForgeClientReload {
    private NeoForgeClientReload() {}

    public static void register(IEventBus bus) {
        ResourceManagerReloadListener listener = manager -> SyrupClientEvents.RESOURCE_RELOAD.fire(Runnable::run);
        //? if >=26 {
        /*bus.addListener((AddClientReloadListenersEvent event) ->
                event.addListener(Identifier.parse("syrup_library:client_reload"), listener));
        *///?} elif >=1.21.2 {
        /*registerCompatible(bus, listener);
        *///?} else {
        /*bus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener(listener));
        *///?}
    }

    //? if >=1.21.2 && <26 {
    /*private static void registerCompatible(IEventBus bus, ResourceManagerReloadListener listener) {
        try {
            Class<? extends Event> eventType;
            try {
                eventType = reloadEvent("AddClientReloadListenersEvent");
            } catch (ClassNotFoundException exception) {
                eventType = reloadEvent("RegisterClientReloadListenersEvent");
                Method register = eventType.getMethod("registerReloadListener", PreparableReloadListener.class);
                bus.addListener(eventType, event -> invoke(register, event, listener));
                return;
            }

            // The keyed event spans the resource ID rename.
            Class<?> idType = TrimPattern.class.getMethod("assetId").getReturnType();
            Object id = idType.getMethod("parse", String.class).invoke(null, "syrup_library:client_reload");
            Method add = eventType.getMethod("addListener", idType, PreparableReloadListener.class);
            bus.addListener(eventType, event -> invoke(add, event, id, listener));
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot register the client resource reload listener", exception);
        }
    }

    private static Class<? extends Event> reloadEvent(String name) throws ClassNotFoundException {
        return Class.forName("net.neoforged.neoforge.client.event." + name).asSubclass(Event.class);
    }

    private static void invoke(Method method, Event event, Object... args) {
        try {
            method.invoke(event, args);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Cannot register the client resource reload listener", exception);
        }
    }
    *///?}
}
