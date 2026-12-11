package net.syrupstudios.syruplibrary.mixin;

//? if >=26.4 {
/*import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.syrupstudios.syruplibrary.command.CommandCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ParseContext.class)
interface CommandParseContextMixin {
    @Redirect(method = "of(Lnet/minecraft/commands/CommandSourceStack;)Lnet/minecraft/commands/ParseContext;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/CommandSourceStack;permissions()Lnet/minecraft/server/permissions/PermissionSet;"))
    private static PermissionSet syrupLibrary$commandPermissions(CommandSourceStack source) {
        return CommandCompatibility.withSource(source);
    }

    @Redirect(method = "of(Lnet/minecraft/server/level/ServerPlayer;)Lnet/minecraft/commands/ParseContext;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;permissions()Lnet/minecraft/server/permissions/PermissionSet;"))
    private static PermissionSet syrupLibrary$playerPermissions(ServerPlayer player) {
        return CommandCompatibility.withSource(player.createCommandSourceStack());
    }
}
*///?}
