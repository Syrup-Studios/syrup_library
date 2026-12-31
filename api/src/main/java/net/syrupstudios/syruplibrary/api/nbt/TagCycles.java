package net.syrupstudios.syruplibrary.api.nbt;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.IdentityHashMap;

final class TagCycles {
    private TagCycles() {}

    static void check(SyrupTag parent, SyrupTag child) {
        if (!(child instanceof SyrupCompound || child instanceof SyrupList)) return;

        var pending = new ArrayDeque<SyrupTag>();
        var visited = Collections.newSetFromMap(new IdentityHashMap<SyrupTag, Boolean>());
        pending.add(child);
        while (!pending.isEmpty()) {
            SyrupTag tag = pending.removeLast();
            if (tag == parent) throw new IllegalArgumentException("NBT tags cannot contain cycles");
            if (!visited.add(tag)) continue;

            if (tag instanceof SyrupCompound compound) pending.addAll(compound.entries().values());
            else if (tag instanceof SyrupList list) pending.addAll(list.elements());
        }
    }
}
