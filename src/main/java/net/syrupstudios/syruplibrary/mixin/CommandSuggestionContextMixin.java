package net.syrupstudios.syruplibrary.mixin;

//? if >=26.4 {
/*import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.syrupstudios.syruplibrary.command.CommandCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayerSuggestionContext.class)
abstract class CommandSuggestionContextMixin {
    @Redirect(method = "permissions",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;permissions()Lnet/minecraft/server/permissions/PermissionSet;"))
    private PermissionSet syrupLibrary$suggestionPermissions(ServerPlayer player) {
        return CommandCompatibility.withSource(player.createCommandSourceStack());
    }
}
*///?}
