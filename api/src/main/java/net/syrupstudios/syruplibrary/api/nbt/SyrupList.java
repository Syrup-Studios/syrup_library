package net.syrupstudios.syruplibrary.api.nbt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * An NBT list. All elements have the same kind. The kind is set by the first element added.
 */
public final class SyrupList implements SyrupTag {
    private final List<SyrupTag> elements = new ArrayList<>();
    private int elementType;

    /**
     * Creates an empty list. Its element kind is set by the first element added.
     */
    public SyrupList() {
    }

    /**
     * Returns the type ID of the elements. An empty list returns 0, the NBT end type.
     *
     * @return the element type ID, or 0 when the list is empty
     */
    public int elementTypeId() {
        return elementType;
    }

    /**
     * Returns the number of elements.
     *
     * @return the size
     */
    public int size() {
        return elements.size();
    }

    /**
     * Returns whether the list has no elements.
     *
     * @return true when the size is 0
     */
    public boolean isEmpty() {
        return elements.isEmpty();
    }

    /**
     * Returns the element at an index.
     *
     * @param index the index, from 0 to {@code size() - 1}
     * @return the element
     */
    public SyrupTag get(int index) {
        return elements.get(index);
    }

    /**
     * Adds an element. The list stores the given tag, so use {@link #copy()} to detach a copy.
     *
     * @param tag the element, not null
     * @throws IllegalArgumentException if the kind of {@code tag} differs from the elements already
     *                                  in the list or the tag would create a cycle
     */
    public void add(SyrupTag tag) {
        Objects.requireNonNull(tag, "tag");
        TagCycles.check(this, tag);
        if (elementType == 0) {
            elementType = tag.typeId();
        } else if (elementType != tag.typeId()) {
            throw new IllegalArgumentException("List elements must share one kind");
        }
        elements.add(tag);
    }

    /**
     * Returns a read-only view of the elements.
     *
     * @return the elements
     */
    List<SyrupTag> elements() {
        return Collections.unmodifiableList(elements);
    }

    @Override
    public int typeId() {
        return 9;
    }

    @Override
    public SyrupList copy() {
        SyrupList result = new SyrupList();
        for (SyrupTag tag : elements) {
            result.elements.add(tag.copy());
        }
        result.elementType = elementType;
        return result;
    }
}
