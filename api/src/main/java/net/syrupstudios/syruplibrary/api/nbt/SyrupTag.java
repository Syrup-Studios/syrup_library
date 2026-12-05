package net.syrupstudios.syruplibrary.api.nbt;

/**
 * A value in an NBT tree.
 *
 * <p>The type IDs match the NBT format that Minecraft uses from 1.20.1 through 26.x. The permitted
 * implementations are {@link SyrupCompound}, {@link SyrupList}, {@link SyrupString},
 * {@link SyrupNumber}, and {@link SyrupArray}.
 */
public sealed interface SyrupTag permits SyrupCompound, SyrupList, SyrupString, SyrupNumber, SyrupArray {

    /**
     * Returns the NBT type ID of this tag.
     *
     * <p>The IDs are: byte 1, short 2, int 3, long 4, float 5, double 6, byte array 7, string 8,
     * list 9, compound 10, int array 11, and long array 12.
     *
     * @return the NBT type ID
     */
    int typeId();

    /**
     * Returns a copy of this tag. Compounds and lists copy their children. Immutable tags return
     * this same instance.
     *
     * @return a copy that does not share mutable state with this tag
     */
    SyrupTag copy();
}
