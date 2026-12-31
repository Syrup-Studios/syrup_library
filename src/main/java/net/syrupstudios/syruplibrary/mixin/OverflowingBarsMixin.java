package net.syrupstudios.syruplibrary.mixin;

//? if <1.21.6 {
import net.minecraft.client.Minecraft;
//?} else {
/*import net.minecraft.world.entity.player.Player;
*///?}
//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
//? if <1.21 {
@Mixin(targets = "fuzs.overflowingbars.client.handler.BarOverlayRenderer", remap = false)
//?} elif <26 {
/*@Mixin(targets = "fuzs.overflowingbars.client.gui.BarOverlayRenderer", remap = false)
*///?} else {
/*@Mixin(targets = "fuzs.overflowingbars.common.client.gui.BarOverlayRenderer", remap = false)
*///?}
abstract class OverflowingBarsMixin {
    @Inject(method = "renderArmorLevelBar", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    //? if <1.21 {
    private static void syrupLibrary$renderArmor(GuiGraphics graphics, int width, int height, Minecraft minecraft,
                                                int leftHeight, boolean rowCount, boolean unmodified, CallbackInfo ci) {
        int top = height - leftHeight;
    //?} elif <1.21.6 {
    /*private static void syrupLibrary$renderArmor(Minecraft minecraft, GuiGraphics graphics, int leftHeight,
                                                boolean rowCount, boolean unmodified, CallbackInfo ci) {
        int top = graphics.guiHeight() - leftHeight;
    *///?} elif <26 {
    /*private static void syrupLibrary$renderArmor(GuiGraphics graphics, Player player, int leftHeight,
                                                boolean rowCount, CallbackInfo ci) {
        int top = graphics.guiHeight() - leftHeight;
    *///?} else {
    /*private static void syrupLibrary$renderArmor(GuiGraphicsExtractor graphics, Player player, int leftHeight,
                                                boolean rowCount, CallbackInfo ci) {
        int top = graphics.guiHeight() - leftHeight;
    *///?}
        if (ArmorBarHook.render(graphics, top) != ArmorBarHook.RenderResult.VANILLA) {
            ci.cancel();
        }
    }
}
