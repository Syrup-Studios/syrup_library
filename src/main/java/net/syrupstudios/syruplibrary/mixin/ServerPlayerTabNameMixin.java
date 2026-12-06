package net.syrupstudios.syruplibrary.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerTabNameMixin {
    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void syrupLibrary$onGetTabListDisplayName(CallbackInfoReturnable<Component> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!(player.level() instanceof ServerLevel serverLevel) || serverLevel.getServer() == null) {
            return;
        }
        if (!ApiEvents.hasDisplayNameListeners()) {
            return;
        }
        Component tabName = cir.getReturnValue();
        Component base = tabName != null ? tabName : ApiEvents.vanillaDisplayName(player);
        Component modified = ApiEvents.applyDisplayName(player, base, true);
        if (modified != null) {
            cir.setReturnValue(modified);
        }
    }
}
