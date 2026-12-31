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

    //? if fabric && <1.21 {
    /*private static RenderResult renderResult;

    public static void beginRender() {
        renderResult = null;
    }
    *///?}

    public enum RenderResult {
        VANILLA,
        HIDDEN,
        DRAWN
    }

    private ArmorBarHook() {}

    public static boolean active() {
        return element != null;
    }

    //? if >=26 {
    /*public static RenderResult render(GuiGraphicsExtractor graphics, int top) {
    *///?} else {
    public static RenderResult render(GuiGraphics graphics, int top) {
    //?}
        if (!active()) return RenderResult.VANILLA;
        //? if fabric && <1.21 {
        /*if (renderResult != null) return renderResult;
        *///?}
        RenderResult result;
        try {
            //? if <1.21.2 {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            //?}
            result = element.render(new GuiImpl(graphics), top) ? RenderResult.DRAWN : RenderResult.HIDDEN;
        } catch (RuntimeException exception) {
            if (loggedErrors.add(exception.getClass())) {
                SyrupLibrary.LOGGER.error("Could not render the armor bar for {}", modId, exception);
            }
            result = RenderResult.VANILLA;
        }
        //? if fabric && <1.21 {
        /*renderResult = result;
        *///?}
        return result;
    }
}
