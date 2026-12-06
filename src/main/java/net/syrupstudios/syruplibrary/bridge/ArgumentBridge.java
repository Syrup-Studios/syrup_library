package net.syrupstudios.syruplibrary.bridge;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.syrupstudios.syruplibrary.api.command.SyrupArgumentType;
import net.syrupstudios.syruplibrary.api.command.SyrupCommandSource;
import net.syrupstudios.syruplibrary.api.entity.SyrupPlayer;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;

/** Reads Syrup argument values from a command context. */
final class ArgumentBridge {
    private ArgumentBridge() {}

    @SuppressWarnings("unchecked")
    static <T> T get(CommandContext<SyrupCommandSource> context, String name, SyrupArgumentType<T> type)
            throws CommandSyntaxException {
        CommandContext<CommandSourceStack> vanilla = CommandConverter.vanilla(context);
        Object value = switch (type.kind()) {
            case PLAYER -> ApiPlayer.of(EntityArgument.getPlayer(vanilla, name));
            case PLAYERS -> EntityArgument.getPlayers(vanilla, name).stream()
                    .<SyrupPlayer>map(ApiPlayer::of)
                    .toList();
            case UUID -> UuidArgument.getUuid(vanilla, name);
            case DIMENSION -> Dimensions.id(DimensionArgument.getDimension(vanilla, name).dimension());
            case POSITION -> position(vanilla, name);
        };
        return (T) value;
    }

    /** Resolves the position in the source's dimension and rotation. */
    private static SyrupLocation position(CommandContext<CommandSourceStack> context, String name)
            throws CommandSyntaxException {
        SyrupLocation here = new ApiCommandSource(context.getSource()).location();
        Vec3 target = Vec3Argument.getVec3(context, name);
        return new SyrupLocation(here.dimension(), target.x, target.y, target.z, here.yaw(), here.pitch());
    }
}
