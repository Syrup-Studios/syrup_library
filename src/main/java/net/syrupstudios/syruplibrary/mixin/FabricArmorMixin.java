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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

@Mixin(Gui.class)
abstract class FabricArmorMixin {
    //? if <1.21 {
    /*@Unique private int syrupLibrary$armorTop;
    @Unique private boolean syrupLibrary$hasArmorTop;

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"))
    private void syrupLibrary$beginArmorRender(GuiGraphics graphics, CallbackInfo ci) {
        syrupLibrary$hasArmorTop = false;
        //? if <1.20.5 {
        ArmorBarHook.beginRender();
        //?}
    }

    @WrapOperation(method = "renderPlayerHealth", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getArmorValue()I"))
    private int syrupLibrary$vanillaArmorValue(Player player, Operation<Integer> original) {
        //? if >=1.20.2 {
        // Overflowing Bars can wrap the same call and draw its rows here.
        int armorValue = original.call(player);
        return ArmorBarHook.active() ? 0 : armorValue;
        //?} else {
        return ArmorBarHook.active() ? 0 : original.call(player);
        //?}
    }

    @ModifyVariable(method = "renderPlayerHealth", at = @At("STORE"), ordinal = 9)
    private int syrupLibrary$recordArmorTop(int armorTop) {
        syrupLibrary$armorTop = armorTop;
        syrupLibrary$hasArmorTop = true;
        return armorTop;
    }

    @Inject(method = "renderPlayerHealth", at = @At("TAIL"))
    private void syrupLibrary$renderArmor(GuiGraphics graphics, CallbackInfo ci) {
        if (ArmorBarHook.active() && syrupLibrary$hasArmorTop) {
            ArmorBarHook.render(graphics, syrupLibrary$armorTop);
        }
    }
    *///?} else {
    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private static void syrupLibrary$renderArmor(GuiGraphics graphics, Player player,
                                                int healthTop, int healthRows, int rowSpacing,
                                                int left, CallbackInfo ci) {
        if (ArmorBarHook.active()) {
            ArmorBarHook.render(graphics, healthTop - (healthRows - 1) * rowSpacing - 10);
            ci.cancel();
        }
    }
    //?}
}
//?}
