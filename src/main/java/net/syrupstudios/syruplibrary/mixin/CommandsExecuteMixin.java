package net.syrupstudios.syruplibrary.mixin;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=26.4
//import net.minecraft.commands.ParseBox;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=1.20.5 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else {
/*import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(Commands.class)
public abstract class CommandsExecuteMixin {
    //? if >=26.4 {
    /*@Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private static void syrupLibrary$onPerformCommand(CommandSourceStack source, ParseBox.Result result,
                                                     String command, CallbackInfo ci) {
        if (ApiEvents.commandExecute(source, command)) {
            ci.cancel();
        }
    }
    *///?} elif >=1.20.5 {
    @Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private void syrupLibrary$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfo ci) {
        if (ApiEvents.commandExecute(parseResults.getContext().getSource(), command)) {
            ci.cancel();
        }
    }
    //?} else {
    /*@Inject(method = "performCommand", at = @At("HEAD"), cancellable = true)
    private void syrupLibrary$onPerformCommand(ParseResults<CommandSourceStack> parseResults, String command, CallbackInfoReturnable<Integer> cir) {
        if (ApiEvents.commandExecute(parseResults.getContext().getSource(), command)) {
            cir.setReturnValue(0);
        }
    }
    *///?}
}
