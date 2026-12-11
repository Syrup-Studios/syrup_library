package net.syrupstudios.syruplibrary.bridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.syrupstudios.syruplibrary.api.client.SyrupClientPlayer;
//? if neoforge && >=1.21.11 && <26 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import java.lang.reflect.Method;
*///?} elif >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

import java.util.Optional;

final class ClientAccess {
    private static ClientPlayer cachedPlayer;

    private ClientAccess() {}

    static synchronized Optional<SyrupClientPlayer> player() {
        var minecraft = Minecraft.getInstance();
        var player = minecraft == null ? null : minecraft.player;
        if (player == null) {
            cachedPlayer = null;
            return Optional.empty();
        }
        if (cachedPlayer == null || cachedPlayer.player.get() != player) {
            cachedPlayer = new ClientPlayer(player);
        }
        return Optional.of(cachedPlayer);
    }

    static double glintStrength() {
        var minecraft = Minecraft.getInstance();
        return minecraft == null || minecraft.options == null ? 1.0 : minecraft.options.glintStrength().get();
    }

    static double glintSpeed() {
        var minecraft = Minecraft.getInstance();
        return minecraft == null || minecraft.options == null ? 0.5 : minecraft.options.glintSpeed().get();
    }

    static Optional<Resource> resource(String id) {
        var minecraft = Minecraft.getInstance();
        if (minecraft == null || id == null) return Optional.empty();
        var manager = minecraft.getResourceManager();
        if (manager == null) return Optional.empty();
        //? if neoforge && >=1.21.11 && <26 {
        /*return ResourceLookup.get(manager, id);
        *///?} elif >=1.21.11 {
        /*var location = Identifier.tryParse(id);
        return location == null ? Optional.empty() : manager.getResource(location);
        *///?} else {
        var location = ResourceLocation.tryParse(id);
        return location == null ? Optional.empty() : manager.getResource(location);
        //?}
    }

    //? if neoforge && >=1.21.11 && <26 {
    /*static String trimPatternId(TrimPattern pattern) {
        return ResourceLookup.invoke(ResourceLookup.PATTERN_ID, pattern).toString();
    }

    // The resource ID type changed within this node's Minecraft range.
    static final class ResourceLookup {
        private static final Method PATTERN_ID = method(TrimPattern.class, "assetId");
        private static final Class<?> ID_TYPE = PATTERN_ID.getReturnType();
        private static final Method PARSE = method(ID_TYPE, "tryParse", String.class);
        private static final Method GET_RESOURCE = method(ResourceProvider.class, "getResource", ID_TYPE);

        static Object parse(String id) {
            return invoke(PARSE, null, id);
        }

        static void blit(GuiGraphics graphics, RenderPipeline pipeline, Object id, int x, int y, float u, float v,
                         int width, int height, int regionWidth, int regionHeight,
                         int textureWidth, int textureHeight, int argb) {
            invoke(GuiMethods.BLIT, graphics, pipeline, id, x, y, u, v, width, height, regionWidth, regionHeight,
                    textureWidth, textureHeight, argb);
        }

        static void blitSprite(GuiGraphics graphics, RenderPipeline pipeline, String id, int x, int y) {
            invoke(GuiMethods.BLIT_SPRITE, graphics, pipeline, parse(id), x, y, 9, 9);
        }

        private static final class GuiMethods {
            private static final Method BLIT = method(GuiGraphics.class, "blit", RenderPipeline.class, ID_TYPE,
                    int.class, int.class, float.class, float.class, int.class, int.class,
                    int.class, int.class, int.class, int.class, int.class);
            private static final Method BLIT_SPRITE = method(GuiGraphics.class, "blitSprite", RenderPipeline.class,
                    ID_TYPE, int.class, int.class, int.class, int.class);
        }

        @SuppressWarnings("unchecked")
        static Optional<Resource> get(ResourceProvider provider, String id) {
            Object location = parse(id);
            return location == null ? Optional.empty() : (Optional<Resource>) invoke(GET_RESOURCE, provider, location);
        }

        private static Method method(Class<?> owner, String name, Class<?>... parameters) {
            try {
                return owner.getMethod(name, parameters);
            } catch (NoSuchMethodException exception) {
                throw new IllegalStateException(exception);
            }
        }

        private static Object invoke(Method method, Object target, Object... args) {
            try {
                return method.invoke(target, args);
            } catch (java.lang.reflect.InvocationTargetException exception) {
                if (exception.getCause() instanceof RuntimeException cause) throw cause;
                throw new IllegalStateException(exception.getCause());
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }
    *///?}
}
