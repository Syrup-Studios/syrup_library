package net.syrupstudios.syruplibrary.api.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** A list of listeners for one event. Listeners run in registration order. */
public final class SyrupEvent<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger("syrup_library");

    private final String name;
    private final List<T> listeners = new CopyOnWriteArrayList<>();

    /** Creates an event with a name for listener error logs. */
    public SyrupEvent(String name) {
        this.name = name;
    }

    /** Adds a listener. */
    public void register(T listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /** Returns true when at least one listener is registered. */
    public boolean hasListeners() {
        return !listeners.isEmpty();
    }

    /**
     * Runs the action for each listener. Called by Syrup Library. An exception in one listener is logged, and
     * the other listeners still run.
     */
    public void fire(Consumer<T> action) {
        for (T listener : listeners) {
            try {
                action.accept(listener);
            } catch (RuntimeException exception) {
                LOGGER.error("Listener for {} failed", name, exception);
            }
        }
    }
}
