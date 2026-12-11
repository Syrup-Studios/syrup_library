package net.syrupstudios.syruplibrary.api.client;

import net.syrupstudios.syruplibrary.api.event.SyrupEvent;

/** Events for client plugins. */
public final class SyrupClientEvents {
    /** After client resources reload. Runs on the render thread. */
    public static final SyrupEvent<Runnable> RESOURCE_RELOAD = new SyrupEvent<>("client resource reload");

    private SyrupClientEvents() {}
}
