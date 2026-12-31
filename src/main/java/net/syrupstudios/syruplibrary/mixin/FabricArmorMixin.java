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
/*import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
*///?}

@Mixin(Gui.class)
abstract class FabricArmorMixin {
    //? if <1.21 {
    /*@Inject(method = "renderPlayerHealth", at = @At("HEAD"))
    private void syrupLibrary$beginArmorRender(GuiGraphics graphics, CallbackInfo ci) {
        ArmorBarHook.beginRender();
    }

    // Overflowing Bars changes the armor value and can draw its row before this point.
    @Inject(method = "renderPlayerHealth", at = @At(value = "INVOKE_STRING",
            target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", args = "ldc=armor"))
    private void syrupLibrary$renderArmor(GuiGraphics graphics, CallbackInfo ci, @Local(index = 17) int armorTop,
                                          @Local(index = 19) LocalIntRef armorValue) {
        if (ArmorBarHook.render(graphics, armorTop) != ArmorBarHook.RenderResult.VANILLA) {
            armorValue.set(0);
        }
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
