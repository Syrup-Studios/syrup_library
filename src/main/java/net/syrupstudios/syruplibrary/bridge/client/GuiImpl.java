package net.syrupstudios.syruplibrary.bridge.client;

//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
//? if neoforge && >=1.21.11 && <26 {
/*import net.syrupstudios.syruplibrary.bridge.client.ClientAccess.ResourceLookup;
*///?} elif >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.syrupstudios.syruplibrary.api.client.SyrupGui;
import net.syrupstudios.syruplibrary.api.client.SyrupHudSprite;
//? if <1.21.2 {
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
//?} elif <1.21.6 {
/*import net.minecraft.client.renderer.RenderType;
*///?} else {
/*import com.mojang.blaze3d.vertex.DefaultVertexFormat;
//? if <26.3 {
import com.mojang.blaze3d.pipeline.BlendFunction;
//?} else {
import com.mojang.renderpearl.api.pipeline.BlendFunction;
//?}
//? if >=26.3 && <26.4 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?} else {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?}
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else {
import net.minecraft.client.renderer.RenderPipelines;
//?}
//? if <26.2 {
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.VertexFormat;
//?} elif <26.3 {
import com.mojang.blaze3d.PrimitiveTopology;
//?} else {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
//?}
//? if <26 {
import com.mojang.blaze3d.platform.DepthTestFunction;
//?} elif <26.3 {
import com.mojang.blaze3d.pipeline.ColorTargetState;
//?} else {
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
//?}
//? if >=26.2 {
import net.minecraft.client.renderer.BindGroupLayouts;
//?}
*///?}

final class GuiImpl implements SyrupGui {
    //? if neoforge && >=1.21.11 && <26 {
    /*private static final Object GLINT = ResourceLookup.parse("minecraft:textures/misc/enchanted_glint_item.png");
    *///?} elif >=1.21.11 {
    /*private static final Identifier GLINT = Identifier.parse("minecraft:textures/misc/enchanted_glint_item.png");
    *///?} else {
    private static final ResourceLocation GLINT = ResourceLocation.tryParse("minecraft:textures/misc/enchanted_glint_item.png");
    //?}
    //? if <1.20.2 {
    /*private static final ResourceLocation ICONS = ResourceLocation.tryParse("minecraft:textures/gui/icons.png");
    *///?}

    //? if >=1.21.6 {
    /*//? if >=26.4 {
    private static final GuiPipeline GLINT_PIPELINE = GuiPipeline.of(() -> RenderPipeline.builder()
    //?} else {
    private static final RenderPipeline GLINT_PIPELINE = RenderPipeline.builder()
    //?}
            .withLocation("pipeline/syrup_library/gui_glint")
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            //? if <26.2 {
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
            //?} else {
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            //? if <26.3 {
            .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
            //?} else {
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            //?}
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            //?}
            //? if <26 {
            .withBlend(BlendFunction.GLINT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            //?} else {
            .withColorTargetState(new ColorTargetState(BlendFunction.GLINT))
            //?}
            //? if >=26.4 {
            .build());
            //?} else {
            .build();
            //?}
    *///?}

    //? if >=26 {
    /*private final GuiGraphicsExtractor graphics;

    GuiImpl(GuiGraphicsExtractor graphics) {
    *///?} else {
    private final GuiGraphics graphics;

    GuiImpl(GuiGraphics graphics) {
    //?}
        this.graphics = graphics;
    }

    @Override
    public int guiWidth() {
        return graphics.guiWidth();
    }

    @Override
    public int guiHeight() {
        return graphics.guiHeight();
    }

    @Override
    public void blit(String texture, int x, int y, float u, float v, int width, int height,
                     int textureWidth, int textureHeight, int argb) {
        //? if >=26.4 {
        /*graphics.blit(GuiPipeline.TEXTURED, Identifier.tryParse(texture), x, y, u, v, width, height,
                textureWidth, textureHeight, argb);
        *///?} elif neoforge && >=1.21.11 && <26 {
        /*ResourceLookup.blit(graphics, RenderPipelines.GUI_TEXTURED, ResourceLookup.parse(texture), x, y, u, v,
                width, height, width, height, textureWidth, textureHeight, argb);
        *///?} elif >=1.21.11 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, Identifier.tryParse(texture), x, y, u, v, width, height,
                textureWidth, textureHeight, argb);
        *///?} else {
        blit(ResourceLocation.tryParse(texture), x, y, u, v, width, height, width, height,
                textureWidth, textureHeight, argb);
        //?}
    }

    @Override
    public void blitSprite(SyrupHudSprite sprite, int x, int y) {
        //? if <1.20.2 {
        /*int u = switch (sprite) {
            case ARMOR_EMPTY -> 16;
            case ARMOR_HALF -> 25;
            case ARMOR_FULL -> 34;
        };
        graphics.blit(ICONS, x, y, u, 9, 9, 9);
        *///?} else {
        String id = switch (sprite) {
            case ARMOR_EMPTY -> "minecraft:hud/armor_empty";
            case ARMOR_HALF -> "minecraft:hud/armor_half";
            case ARMOR_FULL -> "minecraft:hud/armor_full";
        };
        //? if <1.21.2 {
        graphics.blitSprite(ResourceLocation.tryParse(id), x, y, 9, 9);
        //?} elif <1.21.6 {
        /*graphics.blitSprite(RenderType::guiTextured, ResourceLocation.tryParse(id), x, y, 9, 9);
        *///?} elif <1.21.11 {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ResourceLocation.tryParse(id), x, y, 9, 9);
        *///?} elif neoforge && <26 {
        /*ResourceLookup.blitSprite(graphics, RenderPipelines.GUI_TEXTURED, id, x, y);
        *///?} elif >=26.4 {
        /*graphics.blitSprite(GuiPipeline.TEXTURED, Identifier.parse(id), x, y, 9, 9);
        *///?} else {
        /*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.parse(id), x, y, 9, 9);
        *///?}
        //?}
    }

    @Override
    public void blitGlint(int x, int y, float u, float v, int width, int height,
                          int regionWidth, int regionHeight, int textureWidth, int textureHeight, int argb) {
        //? if <1.21.2 {
        graphics.flush();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE,
                GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        try {
            blit(GLINT, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, argb);
        } finally {
            RenderSystem.defaultBlendFunc();
        }
        //?} elif <1.21.6 {
        /*// Keep the icon visible under the translucent GUI glint.
        int alpha = (argb >>> 24) * 0x30 / 0xFF;
        int glintColor = (alpha << 24) | (argb & 0x00FFFFFF);
        blit(GLINT, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, glintColor);
        *///?} elif neoforge && >=1.21.11 && <26 {
        /*ResourceLookup.blit(graphics, GLINT_PIPELINE, GLINT, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
        *///?} else {
        /*graphics.blit(GLINT_PIPELINE, GLINT, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
        *///?}
    }

    //? if <1.21.11 {
    private void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height,
                      int regionWidth, int regionHeight, int textureWidth, int textureHeight, int argb) {
        //? if <1.21.2 {
        graphics.flush();
        RenderSystem.enableBlend();
        graphics.setColor((argb >> 16 & 255) / 255.0F, (argb >> 8 & 255) / 255.0F,
                (argb & 255) / 255.0F, (argb >>> 24) / 255.0F);
        try {
            graphics.blit(texture, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
            graphics.flush();
        } finally {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        //?} elif <1.21.6 {
        /*graphics.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
        *///?} else {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight,
                textureWidth, textureHeight, argb);
        *///?}
    }

    //?}

    @Override
    public void fill(int x1, int y1, int x2, int y2, int argb) {
        graphics.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void enableScissor(int x1, int y1, int x2, int y2) {
        graphics.enableScissor(x1, y1, x2, y2);
    }

    @Override
    public void disableScissor() {
        graphics.disableScissor();
    }
}
