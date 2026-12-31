package net.syrupstudios.syruplibrary.api.client;

/** Draw calls for one HUD frame. Colors are ARGB. Draw calls use the default GUI blend unless specified. */
public interface SyrupGui {
    int guiWidth();

    int guiHeight();

    void blit(String texture, int x, int y, float u, float v, int width, int height,
              int textureWidth, int textureHeight, int argb);

    void blitSprite(SyrupHudSprite sprite, int x, int y);

    /**
     * Draws the enchanted item glint texture.
     * Minecraft 1.21.2 through 1.21.5 use a translucent overlay.
     * All other supported releases use additive blending.
     */
    void blitGlint(int x, int y, float u, float v, int width, int height,
                   int regionWidth, int regionHeight, int textureWidth, int textureHeight, int argb);

    void fill(int x1, int y1, int x2, int y2, int argb);

    void enableScissor(int x1, int y1, int x2, int y2);

    void disableScissor();
}
