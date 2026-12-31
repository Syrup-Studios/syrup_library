package net.syrupstudios.syruplibrary.api.nbt;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.syrupstudios.syruplibrary.api.world.SyrupLocation;

/**
 * An NBT compound. It is an ordered map from string keys to tags. The order of the keys is kept.
 *
 * <p>Each typed {@code get} method returns a value only when the stored tag has the exact kind that
 * the method reads. For example, {@link #getInt(String)} returns an empty optional for a long tag.
 * A missing key and a key with another kind both give an empty optional.
 */
public final class SyrupCompound implements SyrupTag {
    private final Map<String, SyrupTag> tags = new LinkedHashMap<>();

    /**
     * Creates an empty compound.
     */
    public SyrupCompound() {
    }

    /**
     * Stores a tag under a key. An existing tag with the same key is replaced.
     * The compound stores the given tag, so use {@link #copy()} to detach a copy.
     *
     * @param key the key, not null
     * @param tag the tag, not null
     * @throws IllegalArgumentException if the tag would create a cycle
     */
    public void put(String key, SyrupTag tag) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(tag, "tag");
        TagCycles.check(this, tag);
        tags.put(key, tag);
    }

    /**
     * Returns the tag stored under a key.
     *
     * @param key the key
     * @return the tag, or an empty optional when the key is missing
     */
    public Optional<SyrupTag> get(String key) {
        return Optional.ofNullable(tags.get(key));
    }

    /**
     * Returns whether a key is present.
     *
     * @param key the key
     * @return true when the key is present
     */
    public boolean contains(String key) {
        return tags.containsKey(key);
    }

    /**
     * Removes a key.
     *
     * @param key the key
     * @return true when the key was present
     */
    public boolean remove(String key) {
        return tags.remove(key) != null;
    }

    /**
     * Returns the keys in insertion order. The returned set is read-only.
     *
     * @return the keys
     */
    public Set<String> keys() {
        return Collections.unmodifiableSet(tags.keySet());
    }

    /**
     * Stores a byte.
     *
     * @param key   the key
     * @param value the value
     */
    public void putByte(String key, byte value) {
        put(key, SyrupNumber.ofByte(value));
    }

    /**
     * Stores a short.
     *
     * @param key   the key
     * @param value the value
     */
    public void putShort(String key, short value) {
        put(key, SyrupNumber.ofShort(value));
    }

    /**
     * Stores an int.
     *
     * @param key   the key
     * @param value the value
     */
    public void putInt(String key, int value) {
        put(key, SyrupNumber.ofInt(value));
    }

    /**
     * Stores a long.
     *
     * @param key   the key
     * @param value the value
     */
    public void putLong(String key, long value) {
        put(key, SyrupNumber.ofLong(value));
    }

    /**
     * Stores a float.
     *
     * @param key   the key
     * @param value the value
     */
    public void putFloat(String key, float value) {
        put(key, SyrupNumber.ofFloat(value));
    }

    /**
     * Stores a double.
     *
     * @param key   the key
     * @param value the value
     */
    public void putDouble(String key, double value) {
        put(key, SyrupNumber.ofDouble(value));
    }

    /**
     * Stores a string.
     *
     * @param key   the key
     * @param value the text, not null
     */
    public void putString(String key, String value) {
        put(key, SyrupString.of(value));
    }

    /**
     * Stores a byte array. The array is copied.
     *
     * @param key   the key
     * @param value the values, not null
     */
    public void putByteArray(String key, byte[] value) {
        put(key, SyrupArray.ofBytes(value));
    }

    /**
     * Stores an int array. The array is copied.
     *
     * @param key   the key
     * @param value the values, not null
     */
    public void putIntArray(String key, int[] value) {
        put(key, SyrupArray.ofInts(value));
    }

    /**
     * Stores a long array. The array is copied.
     *
     * @param key   the key
     * @param value the values, not null
     */
    public void putLongArray(String key, long[] value) {
        put(key, SyrupArray.ofLongs(value));
    }

    /**
     * Stores a list.
     *
     * @param key   the key
     * @param value the list, not null
     */
    public void putList(String key, SyrupList value) {
        put(key, value);
    }

    /**
     * Stores a compound.
     *
     * @param key   the key
     * @param value the compound, not null
     */
    public void putCompound(String key, SyrupCompound value) {
        put(key, value);
    }

    /**
     * Returns a byte value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not a byte
     */
    public Optional<Byte> getByte(String key) {
        return number(key, SyrupNumber.Kind.BYTE).map(n -> (byte) n.longValue());
    }

    /**
     * Returns a short value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not a short
     */
    public Optional<Short> getShort(String key) {
        return number(key, SyrupNumber.Kind.SHORT).map(n -> (short) n.longValue());
    }

    /**
     * Returns an int value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not an int
     */
    public Optional<Integer> getInt(String key) {
        return number(key, SyrupNumber.Kind.INT).map(n -> (int) n.longValue());
    }

    /**
     * Returns a long value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not a long
     */
    public Optional<Long> getLong(String key) {
        return number(key, SyrupNumber.Kind.LONG).map(SyrupNumber::longValue);
    }

    /**
     * Returns a float value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not a float
     */
    public Optional<Float> getFloat(String key) {
        return number(key, SyrupNumber.Kind.FLOAT).map(n -> (float) n.doubleValue());
    }

    /**
     * Returns a double value.
     *
     * @param key the key
     * @return the value, or an empty optional if the key is missing or is not a double
     */
    public Optional<Double> getDouble(String key) {
        return number(key, SyrupNumber.Kind.DOUBLE).map(SyrupNumber::doubleValue);
    }

    /**
     * Returns a string value.
     *
     * @param key the key
     * @return the text, or an empty optional if the key is missing or is not a string
     */
    public Optional<String> getString(String key) {
        return get(key).filter(tag -> tag instanceof SyrupString).map(tag -> ((SyrupString) tag).value());
    }

    /**
     * Returns a copy of a byte array.
     *
     * @param key the key
     * @return the values, or an empty optional if the key is missing or is not a byte array
     */
    public Optional<byte[]> getByteArray(String key) {
        return array(key, SyrupArray.Kind.BYTE).map(SyrupArray::toBytes);
    }

    /**
     * Returns a copy of an int array.
     *
     * @param key the key
     * @return the values, or an empty optional if the key is missing or is not an int array
     */
    public Optional<int[]> getIntArray(String key) {
        return array(key, SyrupArray.Kind.INT).map(SyrupArray::toInts);
    }

    /**
     * Returns a copy of a long array.
     *
     * @param key the key
     * @return the values, or an empty optional if the key is missing or is not a long array
     */
    public Optional<long[]> getLongArray(String key) {
        return array(key, SyrupArray.Kind.LONG).map(SyrupArray::toLongs);
    }

    /**
     * Returns a list.
     *
     * @param key the key
     * @return the list, or an empty optional if the key is missing or is not a list
     */
    public Optional<SyrupList> getList(String key) {
        return get(key).filter(SyrupList.class::isInstance).map(SyrupList.class::cast);
    }

    /**
     * Returns a compound.
     *
     * @param key the key
     * @return the compound, or an empty optional if the key is missing or is not a compound
     */
    public Optional<SyrupCompound> getCompound(String key) {
        return get(key).filter(SyrupCompound.class::isInstance).map(SyrupCompound.class::cast);
    }

    /**
     * Stores a UUID as an int array of four values. The most significant long comes first, and
     * each long is split into its high half and then its low half. This is the layout that
     * Minecraft uses.
     *
     * @param key  the key
     * @param uuid the UUID, not null
     */
    public void putUuid(String key, UUID uuid) {
        Objects.requireNonNull(uuid, "uuid");
        long most = uuid.getMostSignificantBits();
        long least = uuid.getLeastSignificantBits();
        putIntArray(key, new int[] {(int) (most >>> 32), (int) most, (int) (least >>> 32), (int) least});
    }

    /**
     * Reads a UUID stored in the layout that {@link #putUuid(String, UUID)} writes.
     *
     * @param key the key
     * @return the UUID, or an empty optional if the key is missing or is not an int array of four
     *         values
     */
    public Optional<UUID> getUuid(String key) {
        return getIntArray(key)
                .filter(values -> values.length == 4)
                .map(values -> new UUID(
                        ((long) values[0] << 32) | (values[1] & 0xFFFFFFFFL),
                        ((long) values[2] << 32) | (values[3] & 0xFFFFFFFFL)));
    }

    /**
     * Stores a location as a compound. The compound has a {@code dim} string, a {@code pos} list of
     * three doubles, and {@code yaw} and {@code pitch} floats.
     *
     * @param key      the key
     * @param location the location, not null
     */
    public void putLocation(String key, SyrupLocation location) {
        Objects.requireNonNull(location, "location");
        SyrupCompound compound = new SyrupCompound();
        compound.putString("dim", location.dimension());
        SyrupList pos = new SyrupList();
        pos.add(SyrupNumber.ofDouble(location.x()));
        pos.add(SyrupNumber.ofDouble(location.y()));
        pos.add(SyrupNumber.ofDouble(location.z()));
        compound.putList("pos", pos);
        compound.putFloat("yaw", location.yaw());
        compound.putFloat("pitch", location.pitch());
        putCompound(key, compound);
    }

    /**
     * Reads a location written by {@link #putLocation(String, SyrupLocation)}.
     *
     * @param key the key
     * @return the location, or an empty optional if any field is missing or has the wrong kind
     */
    public Optional<SyrupLocation> getLocation(String key) {
        Optional<SyrupCompound> stored = getCompound(key);
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        SyrupCompound compound = stored.get();
        Optional<String> dimension = compound.getString("dim");
        Optional<SyrupList> pos = compound.getList("pos");
        Optional<Float> yaw = compound.getFloat("yaw");
        Optional<Float> pitch = compound.getFloat("pitch");
        if (dimension.isEmpty() || pos.isEmpty() || yaw.isEmpty() || pitch.isEmpty()) {
            return Optional.empty();
        }
        SyrupList position = pos.get();
        if (position.size() != 3 || position.elementTypeId() != SyrupNumber.Kind.DOUBLE.typeId()) {
            return Optional.empty();
        }
        return Optional.of(new SyrupLocation(
                dimension.get(),
                ((SyrupNumber) position.get(0)).doubleValue(),
                ((SyrupNumber) position.get(1)).doubleValue(),
                ((SyrupNumber) position.get(2)).doubleValue(),
                yaw.get(),
                pitch.get()));
    }

    /**
     * Returns a deep copy. Child compounds, lists, and arrays are copied too.
     *
     * @return the copy
     */
    @Override
    public SyrupCompound copy() {
        SyrupCompound result = new SyrupCompound();
        for (Map.Entry<String, SyrupTag> entry : tags.entrySet()) {
            result.tags.put(entry.getKey(), entry.getValue().copy());
        }
        return result;
    }

    /**
     * Returns the compound as SNBT text on one line.
     *
     * @return the text
     */
    @Override
    public String toString() {
        return SyrupSnbt.write(this, false);
    }

    @Override
    public int typeId() {
        return 10;
    }

    /**
     * Returns a read-only view of the entries, for the writer.
     *
     * @return the entries
     */
    Map<String, SyrupTag> entries() {
        return Collections.unmodifiableMap(tags);
    }

    private Optional<SyrupNumber> number(String key, SyrupNumber.Kind kind) {
        return get(key)
                .filter(tag -> tag instanceof SyrupNumber n && n.kind() == kind)
                .map(SyrupNumber.class::cast);
    }

    private Optional<SyrupArray> array(String key, SyrupArray.Kind kind) {
        return get(key)
                .filter(tag -> tag instanceof SyrupArray a && a.kind() == kind)
                .map(SyrupArray.class::cast);
    }
}
