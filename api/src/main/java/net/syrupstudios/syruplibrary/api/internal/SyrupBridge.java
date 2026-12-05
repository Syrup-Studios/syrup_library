package net.syrupstudios.syruplibrary.api.internal;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.syrupstudios.syruplibrary.api.command.SyrupArgumentType;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandRegistrar;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;

import java.nio.file.Path;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Consumer;

/**
 * Connects the API to the Syrup Library build for the running version. Not for use by plugins.
 *
 * <p>Each library jar lists its implementation in {@code META-INF/services}.
 */
public interface SyrupBridge {
    static SyrupBridge get() { return Holder.INSTANCE; }

    String loader();

    String minecraftVersion();

    boolean isModLoaded(String modId);

    Path configDirectory();

    Optional<SyrupServer> server();

    void registerCommands(String modId, String namespace, boolean namespaced, boolean aliases,
                          Consumer<SyrupCommandRegistrar> registrar);

    <T> T argument(CommandContext<SyrupCommandSource> context, String name, SyrupArgumentType<T> type)
            throws CommandSyntaxException;

    final class Holder {
        private static final SyrupBridge INSTANCE = ServiceLoader.load(SyrupBridge.class,
                SyrupBridge.class.getClassLoader()).findFirst().orElseThrow(() -> new IllegalStateException(
                "No Syrup Library implementation for this Minecraft version and loader is installed"));

        private Holder() {}
    }
}
