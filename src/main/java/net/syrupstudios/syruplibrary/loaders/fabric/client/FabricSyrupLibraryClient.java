package net.syrupstudios.syruplibrary.loaders.fabric.client;

import net.fabricmc.api.ClientModInitializer;
//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
//? if >=26.4 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.Minecraft;
import net.syrupstudios.syruplibrary.bridge.client.ArmorBarHook;
*///?}
import net.minecraft.server.packs.PackType;
import net.syrupstudios.syruplibrary.api.client.SyrupClientEvents;
import net.syrupstudios.syruplibrary.api.internal.SyrupPluginLoader;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
//? if >=26 {
/*import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
*///?} else {
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
//?}

public final class FabricSyrupLibraryClient implements ClientModInitializer {
    //? if >=1.21.11 {
    /*private ArmorBarHook.RenderResult armorResult = ArmorBarHook.RenderResult.VANILLA;
    *///?}

    @Override
    public void onInitializeClient() {
        SyrupPluginLoader.loadClientPlugins();
        //? if >=1.21.11 {
        /*registerArmorBar();
        *///?}
        //? if >=26 {
        /*ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.parse("syrup_library:client_reload"),
                (ResourceManagerReloadListener) manager -> SyrupClientEvents.RESOURCE_RELOAD.fire(Runnable::run));
        *///?} else {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new ReloadListener());
        //?}
    }

    //? if >=1.21.11 {
    /*private void registerArmorBar() {
        //? if >=26.4 {
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, original -> new HudElement() {
            @Override
            public void update(DeltaTracker deltaTracker) {
                original.update(deltaTracker);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor graphics) {
                if (!renderArmorBar(graphics)) {
                    original.extractRenderState(graphics);
                }
            }
        });
        //?} else {
        HudElementRegistry.replaceElement(VanillaHudElements.ARMOR_BAR, original -> (graphics, deltaTracker) -> {
            if (!renderArmorBar(graphics)) {
                //? if >=26 {
                original.extractRenderState(graphics, deltaTracker);
                //?} else {
                original.render(graphics, deltaTracker);
                //?}
            }
        });
        //?}
        HudStatusBarHeightRegistry.addLeft(VanillaHudElements.ARMOR_BAR, player -> {
            if (ArmorBarHook.active() && armorResult != ArmorBarHook.RenderResult.VANILLA) {
                return armorResult == ArmorBarHook.RenderResult.DRAWN ? 10 : 0;
            }
            return player.getArmorValue() > 0 ? 10 : 0;
        });
    }

    //? if >=26 {
    private boolean renderArmorBar(GuiGraphicsExtractor graphics) {
    //?} else {
    private boolean renderArmorBar(GuiGraphics graphics) {
    //?}
        armorResult = ArmorBarHook.RenderResult.VANILLA;
        if (!ArmorBarHook.active()) {
            return false;
        }
        if (Minecraft.getInstance().player != null) {
            // Report no height for this row while the code measures the rows below it.
            armorResult = ArmorBarHook.RenderResult.HIDDEN;
            int top = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(VanillaHudElements.ARMOR_BAR);
            //? if >=26.3 {
            // From 26.3, the Fabric API height includes the height that this row reports, which is zero here.
            top -= 10;
            //?}
            armorResult = ArmorBarHook.render(graphics, top);
        }
        return armorResult != ArmorBarHook.RenderResult.VANILLA;
    }
    *///?}

    //? if <26 {
    private static final class ReloadListener implements SimpleSynchronousResourceReloadListener {
        @Override
        //? if >=1.21.11 {
        /*public Identifier getFabricId() {
            return Identifier.parse("syrup_library:client_reload");
        *///?} elif >=1.21 {
        public ResourceLocation getFabricId() {
            return ResourceLocation.tryParse("syrup_library:client_reload");
        //?} else {
        /*public ResourceLocation getFabricId() {
            return new ResourceLocation("syrup_library:client_reload");
        *///?}
        }

        @Override
        public void onResourceManagerReload(ResourceManager manager) {
            SyrupClientEvents.RESOURCE_RELOAD.fire(Runnable::run);
        }
    }
    //?}
}
