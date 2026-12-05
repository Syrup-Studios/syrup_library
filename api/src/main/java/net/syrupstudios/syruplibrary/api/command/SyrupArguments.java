package net.syrupstudios.syruplibrary.api.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.internal.SyrupBridge;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;

import java.util.List;
import java.util.UUID;

/** Minecraft argument types that work on every version. */
public final class SyrupArguments {
    private static final SyrupArgumentType<SyrupPlayer> PLAYER =
            new SyrupArgumentType<>(SyrupArgumentType.Kind.PLAYER, List.of("Player", "@s", "@p"));
    private static final SyrupArgumentType<List<SyrupPlayer>> PLAYERS =
            new SyrupArgumentType<>(SyrupArgumentType.Kind.PLAYERS, List.of("Player", "@a", "@p"));
    private static final SyrupArgumentType<UUID> UUID_TYPE =
            new SyrupArgumentType<>(SyrupArgumentType.Kind.UUID, List.of("dd12be42-52a9-4a91-a8a1-11c01849e498"));
    private static final SyrupArgumentType<String> DIMENSION =
            new SyrupArgumentType<>(SyrupArgumentType.Kind.DIMENSION, List.of("minecraft:overworld", "the_nether"));
    private static final SyrupArgumentType<SyrupLocation> POSITION =
            new SyrupArgumentType<>(SyrupArgumentType.Kind.POSITION, List.of("0 0 0", "~ ~ ~", "~1 ~ ~-1"));

    private SyrupArguments() {}

    public static SyrupArgumentType<SyrupPlayer> player() { return PLAYER; }

    public static SyrupArgumentType<List<SyrupPlayer>> players() { return PLAYERS; }

    public static SyrupArgumentType<UUID> uuid() { return UUID_TYPE; }

    public static SyrupArgumentType<String> dimension() { return DIMENSION; }

    public static SyrupArgumentType<SyrupLocation> position() { return POSITION; }

    public static SyrupPlayer getPlayer(CommandContext<SyrupCommandSource> context, String name)
            throws CommandSyntaxException {
        return SyrupBridge.get().argument(context, name, PLAYER);
    }

    public static List<SyrupPlayer> getPlayers(CommandContext<SyrupCommandSource> context, String name)
            throws CommandSyntaxException {
        return SyrupBridge.get().argument(context, name, PLAYERS);
    }

    public static UUID getUuid(CommandContext<SyrupCommandSource> context, String name)
            throws CommandSyntaxException {
        return SyrupBridge.get().argument(context, name, UUID_TYPE);
    }

    /** Returns the dimension ID. The command fails if the dimension does not exist. */
    public static String getDimension(CommandContext<SyrupCommandSource> context, String name)
            throws CommandSyntaxException {
        return SyrupBridge.get().argument(context, name, DIMENSION);
    }

    /** Returns the position, resolved against the source, in the source's dimension and rotation. */
    public static SyrupLocation getPosition(CommandContext<SyrupCommandSource> context, String name)
            throws CommandSyntaxException {
        return SyrupBridge.get().argument(context, name, POSITION);
    }
}
