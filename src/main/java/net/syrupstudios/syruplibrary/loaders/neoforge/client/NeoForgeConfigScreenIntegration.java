package net.syrupstudios.syruplibrary.loaders.neoforge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.syrupstudios.syruplibrary.SyrupLibrary;
import net.syrupstudios.syruplibrary.client.config.SyrupConfigScreen;
import net.syrupstudios.syruplibrary.config.SyrupConfigManager;

/** Registers a filtered config screen for the owning mod after client setup. */
//? if >=1.21.2 {
/*@EventBusSubscriber(modid = SyrupLibrary.MOD_ID, value = Dist.CLIENT)
*///?} else
@EventBusSubscriber(modid = SyrupLibrary.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NeoForgeConfigScreenIntegration {
    private NeoForgeConfigScreenIntegration() {}

    @SubscribeEvent
    public static void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> SyrupConfigManager.getInstance().registeredConfigs().values().stream()
                .map(config -> config.spec().ownerId()).distinct()
                .forEach(owner -> ModList.get().getModContainerById(owner).ifPresent(container -> {
                    if (container.getCustomExtension(IConfigScreenFactory.class).isEmpty()) {
                        java.util.function.Supplier<IConfigScreenFactory> factory =
                                () -> new ConfigScreenFactory(owner);
                        container.registerExtensionPoint(IConfigScreenFactory.class, factory);
                    }
                })));
    }

    /** Implements both NeoForge 1.20.6 (Minecraft, Screen) and 1.21+ (ModContainer, Screen) signatures. */
    private static final class ConfigScreenFactory implements IConfigScreenFactory {
        private final String owner;

        private ConfigScreenFactory(String owner) {
            this.owner = owner;
        }

        @Override
        public Screen createScreen(ModContainer container, Screen parent) {
            return SyrupConfigScreen.createForMod(parent, owner);
        }

        @SuppressWarnings("unused")
        public Screen createScreen(Minecraft minecraft, Screen parent) {
            return SyrupConfigScreen.createForMod(parent, owner);
        }
    }
}
