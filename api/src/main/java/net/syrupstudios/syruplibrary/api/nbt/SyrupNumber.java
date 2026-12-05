package net.syrupstudios.syruplibrary.api.nbt;

/**
 * An immutable numeric NBT tag. The {@link Kind} selects the NBT type.
 *
 * <p>Integer kinds keep an exact {@code long} value. Floating point kinds keep a {@code double}
 * value. A float is stored as the double with the same value. SNBT text cannot express NaN or
 * infinity, so {@link SyrupSnbt#write(SyrupCompound, boolean)} rejects them.
 */
public final class SyrupNumber implements SyrupTag {

    /**
     * The numeric kinds, each with its NBT type ID.
     */
    public enum Kind {
        BYTE(1),
        SHORT(2),
        INT(3),
        LONG(4),
        FLOAT(5),
        DOUBLE(6);

        private final int typeId;

        Kind(int typeId) {
            this.typeId = typeId;
        }

        /**
         * Returns the NBT type ID of this kind.
         *
         * @return the type ID
         */
        public int typeId() {
            return typeId;
        }

        /**
         * Returns whether this kind stores a floating point value.
         *
         * @return true for {@link #FLOAT} and {@link #DOUBLE}
         */
        public boolean isFloating() {
            return this == FLOAT || this == DOUBLE;
        }
    }

    private final Kind kind;
    private final long integral;
    private final double floating;

    private SyrupNumber(Kind kind, long integral, double floating) {
        this.kind = kind;
        this.integral = integral;
        this.floating = floating;
    }

    /**
     * Creates a byte tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofByte(byte value) {
        return new SyrupNumber(Kind.BYTE, value, 0.0D);
    }

    /**
     * Creates a short tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofShort(short value) {
        return new SyrupNumber(Kind.SHORT, value, 0.0D);
    }

    /**
     * Creates an int tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofInt(int value) {
        return new SyrupNumber(Kind.INT, value, 0.0D);
    }

    /**
     * Creates a long tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofLong(long value) {
        return new SyrupNumber(Kind.LONG, value, 0.0D);
    }

    /**
     * Creates a float tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofFloat(float value) {
        return new SyrupNumber(Kind.FLOAT, 0L, value);
    }

    /**
     * Creates a double tag.
     *
     * @param value the value
     * @return the tag
     */
    public static SyrupNumber ofDouble(double value) {
        return new SyrupNumber(Kind.DOUBLE, 0L, value);
    }

    /**
     * Returns the kind of this number.
     *
     * @return the kind
     */
    public Kind kind() {
        return kind;
    }

    /**
     * Returns the integer value.
     *
     * @return the value
     * @throws IllegalStateException if the kind is {@link Kind#FLOAT} or {@link Kind#DOUBLE}
     */
    public long longValue() {
        if (kind.isFloating()) {
            throw new IllegalStateException("A " + kind + " tag has no integer value");
        }
        return integral;
    }

    /**
     * Returns the value as a double. Integer values convert exactly up to 2^53.
     *
     * @return the value
     */
    public double doubleValue() {
        return kind.isFloating() ? floating : integral;
    }

    @Override
    public int typeId() {
        return kind.typeId();
    }

    @Override
    public SyrupNumber copy() {
        return this;
    }
}
