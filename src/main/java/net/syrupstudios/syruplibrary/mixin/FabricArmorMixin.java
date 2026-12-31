package net.syrupstudios.syruplibrary.mixin;

//? if fabric && <1.21.11 {
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
*///?}

@Mixin(Gui.class)
abstract class FabricArmorMixin {
    //? if <1.21 {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"))
    private void syrupLibrary$beginArmorRender(GuiGraphics graphics, CallbackInfo ci) {
        ArmorBarHook.beginRender();
    }

    @WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getArmorValue()I"))
    private int syrupLibrary$vanillaArmorValue(Player player, Operation<Integer> original,
                                               @Local(argsOnly = true) GuiGraphics graphics,
                                               @Local(index = 17) int armorTop) {
        //? if >=1.20.2 {
        // Overflowing Bars can wrap the same call and draw its rows here.
        int armorValue = original.call(player);
        return ArmorBarHook.render(graphics, armorTop) == ArmorBarHook.RenderResult.VANILLA ? armorValue : 0;
        //?} else {
        return ArmorBarHook.render(graphics, armorTop) == ArmorBarHook.RenderResult.VANILLA ? original.call(player) : 0;
        //?}
    }
    *///?} else {
    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void syrupLibrary$renderArmor(GuiGraphics graphics, Player player,
                                                int healthTop, int healthRows, int rowSpacing,
                                                int left, CallbackInfo ci) {
        if (ArmorBarHook.render(graphics, healthTop - (healthRows - 1) * rowSpacing - 10)
                != ArmorBarHook.RenderResult.VANILLA) {
            ci.cancel();
        }
    }
    //?}
}
//?}
