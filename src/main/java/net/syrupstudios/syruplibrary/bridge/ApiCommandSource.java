package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandRegistrar;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;
import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.server.SyrupServer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;
import net.syrupstudios.syruplibrary.command.PermissionLevels;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component;
import net.syrupstudios.syruplibrary.loaders.Platform;

import java.util.Objects;
import java.util.Optional;

/** Command source that wraps a Minecraft {@link CommandSourceStack}. */
final class ApiCommandSource implements SyrupCommandSource {
    private final CommandSourceStack handle;

    ApiCommandSource(CommandSourceStack handle) {
        this.handle = Objects.requireNonNull(handle, "handle");
    }

    CommandSourceStack handle() {
        return handle;
    }

    @Override
    public Optional<SyrupPlayer> player() {
        if (handle.getEntity() instanceof ServerPlayer player) {
            return Optional.of(ApiPlayer.of(player));
        }
        return Optional.empty();
    }

    @Override
    public SyrupServer server() {
        return new ApiServer(handle.getServer());
    }

    @Override
    public String name() {
        return handle.getTextName();
    }

    @Override
    public SyrupLocation location() {
        Vec3 position = handle.getPosition();
        Vec2 rotation = handle.getRotation();
        return new SyrupLocation(Dimensions.id(handle.getLevel().dimension()),
                position.x, position.y, position.z, rotation.y, rotation.x);
    }

    @Override
    public boolean isOperator() {
        return PermissionLevels.hasLevel(handle, 2);
    }

    @Override
    public boolean hasPermission(String node, SyrupCommandRegistrar.Access fallback) {
        Objects.requireNonNull(node, "node");
        Objects.requireNonNull(fallback, "fallback");
        if (node.isBlank()) {
            throw new IllegalArgumentException("node must not be blank");
        }
        int dot = node.indexOf('.');
        String modId;
        String subNode;
        if (dot > 0 && dot < node.length() - 1) {
            modId = node.substring(0, dot);
            subNode = node.substring(dot + 1);
        } else {
            modId = "syrup_library";
            subNode = node;
        }
        return Platform.INSTANCE.commandPermission(modId, subNode,
                fallback == SyrupCommandRegistrar.Access.EVERYONE).test(handle);
    }

    @Override
    public void sendSuccess(Component message, boolean broadcastToOperators) {
        handle.sendSuccess(() -> TextConverter.toMinecraft(message), broadcastToOperators);
    }

    @Override
    public void sendFailure(Component message) {
        handle.sendFailure(TextConverter.toMinecraft(message));
    }
}
