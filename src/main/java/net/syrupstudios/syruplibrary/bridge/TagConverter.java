package net.syrupstudios.syruplibrary.bridge;

import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.syrupstudios.syruplibrary.api.nbt.SyrupArray;
import net.syrupstudios.syruplibrary.api.nbt.SyrupCompound;
import net.syrupstudios.syruplibrary.api.nbt.SyrupList;
import net.syrupstudios.syruplibrary.api.nbt.SyrupNumber;
import net.syrupstudios.syruplibrary.api.nbt.SyrupString;
import net.syrupstudios.syruplibrary.api.nbt.SyrupTag;

//? if >=1.21.2 && <1.21.11 {
/*import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
*///?}
import java.util.Objects;
//? if >=1.21.2 && <1.21.11 {
/*import java.util.Set;
*///?}

/** Converts between API {@link SyrupTag} values and Minecraft {@link Tag} values. */
final class TagConverter {
    //? if >=1.21.2 && <1.21.11 {
    /*private static final Method COMPOUND_KEYS = findCompoundKeysMethod();
    private static final Method NUMERIC_BOX = findNoArgMethod(NumericTag.class, Number.class, null);
    private static final Method STRING_VALUE = findNoArgMethod(StringTag.class, String.class, "toString");
    *///?}

    private TagConverter() {}

    static SyrupCompound toApi(CompoundTag tag) {
        Objects.requireNonNull(tag, "tag");
        SyrupCompound result = new SyrupCompound();
        for (String key : compoundKeys(tag)) {
            Tag value = tag.get(key);
            if (value != null) {
                result.put(key, toApiTag(value));
            }
        }
        return result;
    }

    static SyrupTag toApiTag(Tag tag) {
        Objects.requireNonNull(tag, "tag");
        if (tag instanceof CompoundTag compound) {
            return toApi(compound);
        }
        if (tag instanceof ListTag list) {
            SyrupList result = new SyrupList();
            for (int i = 0; i < list.size(); i++) {
                result.add(toApiTag(list.get(i)));
            }
            return result;
        }
        if (tag instanceof StringTag str) {
            return SyrupString.of(readString(str));
        }
        if (tag instanceof ByteTag) {
            return SyrupNumber.ofByte(readNumber((NumericTag) tag).byteValue());
        }
        if (tag instanceof ShortTag) {
            return SyrupNumber.ofShort(readNumber((NumericTag) tag).shortValue());
        }
        if (tag instanceof IntTag) {
            return SyrupNumber.ofInt(readNumber((NumericTag) tag).intValue());
        }
        if (tag instanceof LongTag) {
            return SyrupNumber.ofLong(readNumber((NumericTag) tag).longValue());
        }
        if (tag instanceof FloatTag) {
            return SyrupNumber.ofFloat(readNumber((NumericTag) tag).floatValue());
        }
        if (tag instanceof DoubleTag) {
            return SyrupNumber.ofDouble(readNumber((NumericTag) tag).doubleValue());
        }
        if (tag instanceof ByteArrayTag bytes) {
            return SyrupArray.ofBytes(bytes.getAsByteArray());
        }
        if (tag instanceof IntArrayTag ints) {
            return SyrupArray.ofInts(ints.getAsIntArray());
        }
        if (tag instanceof LongArrayTag longs) {
            return SyrupArray.ofLongs(longs.getAsLongArray());
        }
        throw new IllegalArgumentException("Unsupported Minecraft Tag type: " + tag.getClass().getName());
    }

    //? if >=1.21.11 {
    /*private static Iterable<String> compoundKeys(CompoundTag tag) {
        return tag.keySet();
    }

    private static Number readNumber(NumericTag tag) {
        return tag.box();
    }

    private static String readString(StringTag tag) {
        return tag.value();
    }
    *///?} else if >=1.21.2 {
    /*@SuppressWarnings("unchecked")
    private static Iterable<String> compoundKeys(CompoundTag tag) {
        try {
            return (Set<String>) COMPOUND_KEYS.invoke(tag);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to read CompoundTag keys", e);
        }
    }

    private static Number readNumber(NumericTag tag) {
        try {
            return (Number) NUMERIC_BOX.invoke(tag);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to read NumericTag value", e);
        }
    }

    private static String readString(StringTag tag) {
        try {
            return (String) STRING_VALUE.invoke(tag);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to read StringTag value", e);
        }
    }

    private static Method findCompoundKeysMethod() {
        for (Method m : CompoundTag.class.getMethods()) {
            if (Modifier.isPublic(m.getModifiers())
                    && m.getParameterCount() == 0
                    && m.getReturnType() == Set.class
                    && m.getGenericReturnType() instanceof ParameterizedType pt) {
                Type[] args = pt.getActualTypeArguments();
                if (args.length == 1 && args[0] == String.class) {
                    return m;
                }
            }
        }
        throw new IllegalStateException("No Set<String> accessor on CompoundTag");
    }

    private static Method findNoArgMethod(Class<?> owner, Class<?> returnType, String excludedName) {
        for (Method m : owner.getMethods()) {
            if (Modifier.isPublic(m.getModifiers())
                    && m.getParameterCount() == 0
                    && m.getReturnType() == returnType
                    && (excludedName == null || !excludedName.equals(m.getName()))) {
                return m;
            }
        }
        throw new IllegalStateException("No " + returnType.getSimpleName() + " accessor on " + owner.getSimpleName());
    }
    *///?} else {
    private static Iterable<String> compoundKeys(CompoundTag tag) {
        return tag.getAllKeys();
    }

    private static Number readNumber(NumericTag tag) {
        return tag.getAsNumber();
    }

    private static String readString(StringTag tag) {
        return tag.getAsString();
    }
    //?}

    static CompoundTag toMinecraft(SyrupCompound compound) {
        Objects.requireNonNull(compound, "compound");
        CompoundTag result = new CompoundTag();
        for (String key : compound.keys()) {
            SyrupTag value = compound.get(key).orElseThrow();
            result.put(key, toMinecraftTag(value));
        }
        return result;
    }

    static Tag toMinecraftTag(SyrupTag tag) {
        Objects.requireNonNull(tag, "tag");
        if (tag instanceof SyrupCompound compound) {
            return toMinecraft(compound);
        }
        if (tag instanceof SyrupString str) {
            return StringTag.valueOf(str.value());
        }
        if (tag instanceof SyrupNumber num) {
            return switch (num.kind()) {
                case BYTE -> ByteTag.valueOf((byte) num.longValue());
                case SHORT -> ShortTag.valueOf((short) num.longValue());
                case INT -> IntTag.valueOf((int) num.longValue());
                case LONG -> LongTag.valueOf(num.longValue());
                case FLOAT -> FloatTag.valueOf((float) num.doubleValue());
                case DOUBLE -> DoubleTag.valueOf(num.doubleValue());
            };
        }
        if (tag instanceof SyrupArray arr) {
            return switch (arr.kind()) {
                case BYTE -> new ByteArrayTag(arr.toBytes());
                case INT -> new IntArrayTag(arr.toInts());
                case LONG -> new LongArrayTag(arr.toLongs());
            };
        }
        if (tag instanceof SyrupList list) {
            ListTag result = new ListTag();
            for (int i = 0; i < list.size(); i++) {
                result.add(toMinecraftTag(list.get(i)));
            }
            return result;
        }
        throw new IllegalArgumentException("Unsupported SyrupTag type: " + tag.getClass().getName());
    }
}
