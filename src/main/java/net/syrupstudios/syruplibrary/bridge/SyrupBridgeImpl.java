package net.syrupstudios.syruplibrary.bridge;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.syrupstudios.syruplibrary.api.command.SyrupArgumentType;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandRegistrar;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;
import net.syrupstudios.syruplibrary.api.internal.SyrupBridge;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.command.SyrupCommands;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;

/** Implements the version-free API for the running Minecraft version and loader. Loaded by ServiceLoader. */
public final class SyrupBridgeImpl implements SyrupBridge {
    @Override
    public String loader() {
        return Platform.INSTANCE.loader();
    }

    @Override
    public String minecraftVersion() {
        return Platform.INSTANCE.minecraftVersion();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return Platform.INSTANCE.isModLoaded(modId);
    }

    @Override
    public Path configDirectory() {
        return Platform.INSTANCE.configDirectory();
    }

    @Override
    public Optional<SyrupServer> server() {
        return Optional.ofNullable(ServerHolder.get()).map(ApiServer::new);
    }

    @Override
    public void registerCommands(String modId, String namespace, boolean namespaced, boolean aliases,
                                 Consumer<SyrupCommandRegistrar> registrar) {
        SyrupCommands.register(modId, namespace, namespaced, aliases,
                handle -> registrar.accept(new ApiRegistrar(handle)));
    }

    @Override
    public <T> T argument(CommandContext<SyrupCommandSource> context, String name, SyrupArgumentType<T> type)
            throws CommandSyntaxException {
        return ArgumentBridge.get(context, name, type);
    }
}
