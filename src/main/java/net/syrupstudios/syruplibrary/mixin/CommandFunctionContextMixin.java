package net.syrupstudios.syruplibrary.mixin;

//? if >=26.4 {
/*import net.minecraft.server.ServerFunctionLibrary;
import net.minecraft.server.permissions.PermissionSet;
import net.syrupstudios.syruplibrary.command.CommandCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerFunctionLibrary.class)
abstract class CommandFunctionContextMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static PermissionSet syrupLibrary$functionPermissions(PermissionSet permissions) {
        return CommandCompatibility.forFunctionCompilation(permissions);
    }
}
*///?}
