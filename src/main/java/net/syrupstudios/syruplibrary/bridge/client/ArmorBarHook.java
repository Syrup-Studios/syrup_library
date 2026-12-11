package net.syrupstudios.syruplibrary.bridge.client;

//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.syrupstudios.syruplibrary.api.client.SyrupHudElement;
import java.util.HashSet;
import java.util.Set;
import net.syrupstudios.syruplibrary.SyrupLibrary;
//? if <1.21.2 {
import com.mojang.blaze3d.systems.RenderSystem;
//?}

public final class ArmorBarHook {
    static String modId;
    static SyrupHudElement element;
    private static final Set<Class<? extends RuntimeException>> loggedErrors = new HashSet<>();

    //? if fabric && <1.20.5 {
    /*private static boolean rendered;

    public static void beginRender() {
        rendered = false;
    }
    *///?}

    private ArmorBarHook() {}

    public static boolean active() {
        return element != null;
    }

    //? if >=26 {
    /*public static boolean render(GuiGraphicsExtractor graphics, int top) {
    *///?} else {
    public static boolean render(GuiGraphics graphics, int top) {
    //?}
        if (!active()) {
            return false;
        }
        //? if fabric && <1.20.5 {
        /*if (rendered) {
            return false;
        }
        rendered = true;
        *///?}
        try {
            //? if <1.21.2 {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            //?}
            return element.render(new GuiImpl(graphics), top);
        } catch (RuntimeException exception) {
            if (loggedErrors.add(exception.getClass())) {
                SyrupLibrary.LOGGER.error("Could not render the armor bar for {}", modId, exception);
            }
            return false;
        }
    }
}
