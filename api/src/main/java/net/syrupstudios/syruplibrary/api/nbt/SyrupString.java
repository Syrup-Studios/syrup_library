package net.syrupstudios.syruplibrary.api.nbt;

import java.util.Objects;

/**
 * An immutable NBT string tag.
 */
public final class SyrupString implements SyrupTag {
    private final String value;

    private SyrupString(String value) {
        this.value = value;
    }

    /**
     * Creates a string tag.
     *
     * @param value the text, not null
     * @return the tag
     */
    public static SyrupString of(String value) {
        return new SyrupString(Objects.requireNonNull(value, "value"));
    }

    /**
     * Returns the text of this tag.
     *
     * @return the text
     */
    public String value() {
        return value;
    }

    @Override
    public int typeId() {
        return 8;
    }

    @Override
    public SyrupString copy() {
        return this;
    }
}
