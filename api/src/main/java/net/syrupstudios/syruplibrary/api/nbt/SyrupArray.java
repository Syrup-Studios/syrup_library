package net.syrupstudios.syruplibrary.api.nbt;

import java.util.Objects;

/**
 * An immutable array tag of bytes, ints, or longs. The {@link Kind} selects the NBT type.
 *
 * <p>The arrays are copied when the tag is created and when a value is read, so callers cannot
 * change the tag.
 */
public final class SyrupArray implements SyrupTag {

    /**
     * The array kinds, each with its NBT type ID.
     */
    public enum Kind {
        BYTE(7),
        INT(11),
        LONG(12);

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
    }

    private final Kind kind;
    private final byte[] bytes;
    private final int[] ints;
    private final long[] longs;

    private SyrupArray(Kind kind, byte[] bytes, int[] ints, long[] longs) {
        this.kind = kind;
        this.bytes = bytes;
        this.ints = ints;
        this.longs = longs;
    }

    /**
     * Creates a byte array tag.
     *
     * @param values the values, not null. The array is copied.
     * @return the tag
     */
    public static SyrupArray ofBytes(byte[] values) {
        return new SyrupArray(Kind.BYTE, Objects.requireNonNull(values, "values").clone(), null, null);
    }

    /**
     * Creates an int array tag.
     *
     * @param values the values, not null. The array is copied.
     * @return the tag
     */
    public static SyrupArray ofInts(int[] values) {
        return new SyrupArray(Kind.INT, null, Objects.requireNonNull(values, "values").clone(), null);
    }

    /**
     * Creates a long array tag.
     *
     * @param values the values, not null. The array is copied.
     * @return the tag
     */
    public static SyrupArray ofLongs(long[] values) {
        return new SyrupArray(Kind.LONG, null, null, Objects.requireNonNull(values, "values").clone());
    }

    /**
     * Returns the kind of this array.
     *
     * @return the kind
     */
    public Kind kind() {
        return kind;
    }

    /**
     * Returns a copy of the values.
     *
     * @return the values
     * @throws IllegalStateException if the kind is not {@link Kind#BYTE}
     */
    public byte[] toBytes() {
        requireKind(Kind.BYTE);
        return bytes.clone();
    }

    /**
     * Returns a copy of the values.
     *
     * @return the values
     * @throws IllegalStateException if the kind is not {@link Kind#INT}
     */
    public int[] toInts() {
        requireKind(Kind.INT);
        return ints.clone();
    }

    /**
     * Returns a copy of the values.
     *
     * @return the values
     * @throws IllegalStateException if the kind is not {@link Kind#LONG}
     */
    public long[] toLongs() {
        requireKind(Kind.LONG);
        return longs.clone();
    }

    /**
     * Returns every value widened to {@code long}, for the writer.
     *
     * @return a new array of values
     */
    long[] longValues() {
        if (kind == Kind.BYTE) {
            long[] result = new long[bytes.length];
            for (int i = 0; i < bytes.length; i++) {
                result[i] = bytes[i];
            }
            return result;
        }
        if (kind == Kind.INT) {
            long[] result = new long[ints.length];
            for (int i = 0; i < ints.length; i++) {
                result[i] = ints[i];
            }
            return result;
        }
        return longs.clone();
    }

    private void requireKind(Kind expected) {
        if (kind != expected) {
            throw new IllegalStateException("Array kind is " + kind + ", not " + expected);
        }
    }

    @Override
    public int typeId() {
        return kind.typeId();
    }

    @Override
    public SyrupArray copy() {
        return this;
    }
}
