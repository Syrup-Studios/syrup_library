package net.syrupstudios.syruplibrary.loaders.fabric.mixin;

import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
//? if >=1.20.2 {
import net.minecraft.server.network.CommonListenerCookie;
//?}
import net.minecraft.server.players.PlayerList;
import net.syrupstudios.syruplibrary.bridge.ApiEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
abstract class PlayerListJoinMixin {
    // The Fabric JOIN callback can run before Minecraft adds the player to the online list.
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void syrupLibrary$afterPlayerJoins(
            Connection connection,
            ServerPlayer player,
            //? if >=1.20.2 {
            CommonListenerCookie cookie,
            //?}
            CallbackInfo ci
    ) {
        ApiEvents.playerJoin(player);
    }
}
