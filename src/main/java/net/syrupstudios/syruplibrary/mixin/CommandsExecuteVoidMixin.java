package net.syrupstudios.syruplibrary.mixin;

//? if fabric && >=1.20.2 && <1.20.5 {
/*import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
abstract class CommandsExecuteVoidMixin {
    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private void syrupLibrary$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        if (ApiEvents.commandExecute(parseResults.getContext().getSource(), command)) {
            ci.cancel();
        }
    }
}
*///?}
