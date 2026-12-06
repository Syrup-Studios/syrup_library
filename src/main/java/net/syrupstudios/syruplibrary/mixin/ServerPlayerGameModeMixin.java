package net.syrupstudios.syruplibrary.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerGameModeMixin {
    @Inject(method = "setGameMode", at = @At("TAIL"))
    private void syrupLibrary$onSetGameMode(CallbackInfoReturnable<Boolean> cir) {
        ApiEvents.playerGameModeChange((ServerPlayer) (Object) this);
    }
}
