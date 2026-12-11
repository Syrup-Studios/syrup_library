package net.syrupstudios.syruplibrary.bridge.client;

import net.syrupstudios.syruplibrary.api.client.SyrupClientPlayer;
import net.syrupstudios.syruplibrary.api.client.SyrupHudElement;
import net.syrupstudios.syruplibrary.api.internal.SyrupClientBridge;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public final class SyrupClientBridgeImpl implements SyrupClientBridge {
    @Override
    public Optional<SyrupClientPlayer> player() {
        return Platform.INSTANCE.isClientSide() ? ClientAccess.player() : Optional.empty();
    }

    @Override
    public double glintStrength() {
        return Platform.INSTANCE.isClientSide() ? ClientAccess.glintStrength() : 1.0;
    }

    @Override
    public double glintSpeed() {
        return Platform.INSTANCE.isClientSide() ? ClientAccess.glintSpeed() : 0.5;
    }

    @Override
    public boolean resourceExists(String id) {
        return Platform.INSTANCE.isClientSide() && ClientAccess.resource(id).isPresent();
    }

    @Override
    public Optional<InputStream> openResource(String id) throws IOException {
        if (!Platform.INSTANCE.isClientSide()) return Optional.empty();
        var resource = ClientAccess.resource(id);
        if (resource.isEmpty()) return Optional.empty();
        return Optional.of(resource.get().open());
    }

    @Override
    public boolean replaceArmorBar(String modId, SyrupHudElement element) {
        if (!Platform.INSTANCE.isClientSide()) return false;
        ArmorBarHook.modId = modId;
        ArmorBarHook.element = element;
        return true;
    }
}
