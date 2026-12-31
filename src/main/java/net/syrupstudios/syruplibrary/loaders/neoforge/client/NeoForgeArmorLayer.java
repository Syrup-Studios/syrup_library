package net.syrupstudios.syruplibrary.loaders.neoforge.client;

//? if (>=1.21.2 && <1.21.6) || >=1.21.11 {
/*import net.minecraft.client.Minecraft;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
import net.minecraft.client.gui.Gui;
//?}
//? if >=26.4 {
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
//?} else {
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//?}
//? if >=1.21.11 && <26 {
import net.neoforged.neoforge.client.gui.GuiLayer;
import java.lang.reflect.Method;
import java.util.function.UnaryOperator;
//?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;

@EventBusSubscriber(modid = SyrupLibrary.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeArmorLayer {
    private NeoForgeArmorLayer() {}

    @SubscribeEvent
    //? if >=26.4 {
    public static void registerGuiLayers(RegisterHudLayersEvent event) {
        event.wrapLayer(VanillaHudLayers.ARMOR_LEVEL, original -> graphics -> {
    //?} else {
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        //? if >=1.21.11 && <26 {
        wrapArmorLayer(event, original -> (graphics, deltaTracker) -> {
        //?} else {
        event.wrapLayer(VanillaGuiLayers.ARMOR_LEVEL, original -> (graphics, deltaTracker) -> {
        //?}
    //?}
            if (!ArmorBarHook.active()) {
                //? if >=26.4 {
                original.render(graphics);
                //?} else {
                original.render(graphics, deltaTracker);
                //?}
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();
            //? if >=26.2 {
            Hud gui = minecraft.gui.hud;
            //?} else {
            Gui gui = minecraft.gui;
            //?}
            if (minecraft.player == null) return;
            var result = ArmorBarHook.render(graphics, graphics.guiHeight() - gui.leftHeight);
            if (result == ArmorBarHook.RenderResult.DRAWN) {
                gui.leftHeight += 10;
            } else if (result == ArmorBarHook.RenderResult.VANILLA) {
                //? if >=26.4 {
                original.render(graphics);
                //?} else {
                original.render(graphics, deltaTracker);
                //?}
            }
        });
    }

    //? if >=1.21.11 && <26 {
    private static void wrapArmorLayer(RegisterGuiLayersEvent event, UnaryOperator<GuiLayer> wrapper) {
        try {
            var armorLayer = VanillaGuiLayers.class.getField("ARMOR_LEVEL");
            Method wrap = RegisterGuiLayersEvent.class.getMethod("wrapLayer", armorLayer.getType(), UnaryOperator.class);
            wrap.invoke(event, armorLayer.get(null), wrapper);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not register the armor layer", exception);
        }
    }
    //?}
}
*///?}
