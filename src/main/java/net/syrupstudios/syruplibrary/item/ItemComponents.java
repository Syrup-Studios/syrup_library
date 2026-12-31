package net.syrupstudios.syruplibrary.item;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

/** Reads item components with names that stay the same in the full Minecraft range of each build. */
public final class ItemComponents {
    private ItemComponents() {}

    /** Returns the component value, or null if the stack does not have the component. */
    public static <T> T get(ItemStack stack, DataComponentType<T> type) {
        //? if fabric && >=1.21.2 && <1.21.6 {
        /*// The intermediary name of ItemStack.get changed in 1.21.5. The component iterator kept its name.
        for (var component : stack.getComponents()) {
            if (component.type() == type) {
                @SuppressWarnings("unchecked")
                T value = (T) component.value();
                return value;
            }
        }
        return null;
        *///?} else {
        return stack.get(type);
        //?}
    }
}
//?}
