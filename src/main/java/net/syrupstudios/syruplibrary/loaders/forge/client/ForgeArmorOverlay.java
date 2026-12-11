package net.syrupstudios.syruplibrary.loaders.forge.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;

@Mod.EventBusSubscriber(modid = SyrupLibrary.MOD_ID, value = Dist.CLIENT)
public final class ForgeArmorOverlay {
    private ForgeArmorOverlay() {}

    @SubscribeEvent
    public static void renderArmor(RenderGuiOverlayEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!ArmorBarHook.active() || event.getOverlay() != VanillaGuiOverlay.ARMOR_LEVEL.type()
                || minecraft.player == null || minecraft.options.hideGui
                || !(minecraft.gui instanceof ForgeGui gui) || !gui.shouldDrawSurvivalElements()) {
            return;
        }

        event.setCanceled(true);
        gui.setupOverlayRenderState(true, false);
        if (ArmorBarHook.render(event.getGuiGraphics(), event.getWindow().getGuiScaledHeight() - gui.leftHeight)) {
            gui.leftHeight += 10;
        }
    }
}
