package net.syrupstudios.syruplibrary.api.client;

/** Draws a replacement armor row. */
@FunctionalInterface
public interface SyrupHudElement {
    /**
     * Runs once per frame when the survival HUD is visible and the player is present.
     * The armor row starts at {@code top} and is nine pixels high.
     * Return true if a row was drawn to reserve its height in the HUD.
     * Return false to hide the original row. A runtime exception restores the original renderer.
     */
    boolean render(SyrupGui gui, int top);
}
