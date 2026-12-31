package net.syrupstudios.syruplibrary.mixin;

//? if neoforge && (<1.21.2 || (>=1.21.6 && <1.21.11)) {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class NeoForgeArmorMixin {
    @Shadow public int leftHeight;

    @Inject(method = "renderArmorLevel", at = @At("HEAD"), cancellable = true)
    private void syrupLibrary$renderArmor(GuiGraphics graphics, CallbackInfo ci) {
        if (ArmorBarHook.active() && Minecraft.getInstance().player != null) {
            var result = ArmorBarHook.render(graphics, graphics.guiHeight() - leftHeight);
            if (result == ArmorBarHook.RenderResult.DRAWN) {
                leftHeight += 10;
            }
            if (result != ArmorBarHook.RenderResult.VANILLA) ci.cancel();
        }
    }
}
*///?}
