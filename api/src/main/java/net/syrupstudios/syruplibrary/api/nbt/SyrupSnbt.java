package net.syrupstudios.syruplibrary.api.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads and writes SNBT, the text form of NBT. Minecraft writes this form from
 * {@code CompoundTag.toString()} in versions 1.20.1 through 26.x.
 *
 * <p>{@link #parse(String)} is strict. It rejects trailing text, duplicate keys, lists with mixed
 * kinds, numbers that are out of range, malformed numbers, and bad escape sequences. Each error
 * message ends with the zero-based character position where the problem was found.
 *
 * <p>Number suffixes are {@code b} (byte), {@code s} (short), {@code L} (long), {@code f} (float),
 * and {@code d} (double). Suffixes are not case sensitive. A plain integer is an int. A number with a
 * decimal point or an exponent is a double. Unquoted words are strings, except {@code true} and
 * {@code false}, which are bytes with the value 1 and 0.
 */
public final class SyrupSnbt {

    /** The deepest nesting of compounds and lists that the parser accepts. */
    private static final int MAX_DEPTH = 512;

    /** A number with an optional sign, a mantissa, an optional exponent, and an optional suffix. */
    private static final Pattern NUMBER =
            Pattern.compile("([+-]?(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][+-]?\\d+)?)([bBsSlLfFdD]?)");

    /** Keys and unquoted words that the writer leaves unquoted. */
    private static final Pattern PLAIN_KEY = Pattern.compile("[A-Za-z0-9._+-]+");

    private SyrupSnbt() {
    }

    /**
     * Parses SNBT text into a compound.
     *
     * @param text the text, not null. It must hold one compound and nothing else, apart from
     *             surrounding whitespace.
     * @return the parsed compound
     * @throws IllegalArgumentException if the text is malformed. The message gives the position.
     */
    public static SyrupCompound parse(String text) {
        return new Reader(Objects.requireNonNull(text, "text")).document();
    }

    /**
     * Writes a compound as SNBT text. The output reads back with {@link #parse(String)} and with
     * Minecraft. Keys are quoted only when they contain characters outside {@code A-Z a-z 0-9 . _ + -}.
     * Strings are always quoted with double quotes.
     *
     * @param compound the compound, not null
     * @param pretty   true to put each entry on its own indented line, false for one line
     * @return the text
     * @throws IllegalArgumentException if the tree holds a NaN or infinite float or double
     */
    public static String write(SyrupCompound compound, boolean pretty) {
        StringBuilder out = new StringBuilder();
        writeCompound(out, Objects.requireNonNull(compound, "compound"), pretty, 0);
        return out.toString();
    }

    private static void writeTag(StringBuilder out, SyrupTag tag, boolean pretty, int depth) {
        if (tag instanceof SyrupCompound compound) {
            writeCompound(out, compound, pretty, depth);
        } else if (tag instanceof SyrupList list) {
            writeList(out, list, pretty, depth);
        } else if (tag instanceof SyrupString string) {
            writeQuoted(out, string.value());
        } else if (tag instanceof SyrupNumber number) {
            writeNumber(out, number);
        } else if (tag instanceof SyrupArray array) {
            writeArray(out, array);
        } else {
            throw new IllegalArgumentException("Unsupported tag type");
        }
    }

    private static void writeCompound(StringBuilder out, SyrupCompound compound, boolean pretty, int depth) {
        out.append('{');
        boolean first = true;
        for (Map.Entry<String, SyrupTag> entry : compound.entries().entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            if (pretty) {
                indent(out, depth + 1);
            }
            writeKey(out, entry.getKey());
            out.append(pretty ? ": " : ":");
            writeTag(out, entry.getValue(), pretty, depth + 1);
        }
        if (pretty && !first) {
            indent(out, depth);
        }
        out.append('}');
    }

    private static void writeList(StringBuilder out, SyrupList list, boolean pretty, int depth) {
        out.append('[');
        boolean first = true;
        for (SyrupTag element : list.elements()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            if (pretty) {
                indent(out, depth + 1);
            }
            writeTag(out, element, pretty, depth + 1);
        }
        if (pretty && !first) {
            indent(out, depth);
        }
        out.append(']');
    }

    private static void writeNumber(StringBuilder out, SyrupNumber number) {
        switch (number.kind()) {
            case BYTE -> out.append(number.longValue()).append('b');
            case SHORT -> out.append(number.longValue()).append('s');
            case INT -> out.append(number.longValue());
            case LONG -> out.append(number.longValue()).append('L');
            case FLOAT -> {
                float value = (float) number.doubleValue();
                if (!Float.isFinite(value)) {
                    throw new IllegalArgumentException("SNBT cannot write NaN or infinity");
                }
                out.append(value).append('f');
            }
            case DOUBLE -> {
                double value = number.doubleValue();
                if (!Double.isFinite(value)) {
                    throw new IllegalArgumentException("SNBT cannot write NaN or infinity");
                }
                out.append(value).append('d');
            }
        }
    }

    private static void writeArray(StringBuilder out, SyrupArray array) {
        char code = switch (array.kind()) {
            case BYTE -> 'B';
            case INT -> 'I';
            case LONG -> 'L';
        };
        String suffix = switch (array.kind()) {
            case BYTE -> "b";
            case INT -> "";
            case LONG -> "L";
        };
        out.append('[').append(code).append(';');
        long[] values = array.longValues();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                out.append(',');
            }
            out.append(values[i]).append(suffix);
        }
        out.append(']');
    }

    private static void writeKey(StringBuilder out, String key) {
        if (!key.isEmpty() && PLAIN_KEY.matcher(key).matches()) {
            out.append(key);
        } else {
            writeQuoted(out, key);
        }
    }

    private static void writeQuoted(StringBuilder out, String value) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '"') {
                out.append('\\');
            }
            out.append(c);
        }
        out.append('"');
    }

    private static void indent(StringBuilder out, int depth) {
        out.append('\n');
        for (int i = 0; i < depth; i++) {
            out.append("  ");
        }
    }

    /**
     * Recursive descent reader. It keeps the current position for error messages.
     */
    private static final class Reader {
        private final String text;
        private int pos;
        private int depth;

        Reader(String text) {
            this.text = text;
        }

        SyrupCompound document() {
            skipWhitespace();
            if (peek() != '{') {
                throw error("Expected '{' at the start of the text");
            }
            SyrupCompound root = compound();
            skipWhitespace();
            if (pos != text.length()) {
                throw error("Unexpected text after the compound");
            }
            return root;
        }

        private SyrupCompound compound() {
            enter();
            pos++;
            SyrupCompound result = new SyrupCompound();
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                depth--;
                return result;
            }
            while (true) {
                skipWhitespace();
                int keyStart = pos;
                String key = key();
                if (result.contains(key)) {
                    throw errorAt("Duplicate key \"" + key + "\"", keyStart);
                }
                skipWhitespace();
                expect(':');
                skipWhitespace();
                result.put(key, value());
                skipWhitespace();
                int c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == '}') {
                    pos++;
                    break;
                } else {
                    throw error("Expected ',' or '}'");
                }
            }
            depth--;
            return result;
        }

        private SyrupList list() {
            enter();
            pos++;
            SyrupList result = new SyrupList();
            skipWhitespace();
            if (peek() == ']') {
                pos++;
                depth--;
                return result;
            }
            while (true) {
                skipWhitespace();
                int start = pos;
                SyrupTag element = value();
                if (result.size() > 0 && element.typeId() != result.elementTypeId()) {
                    throw errorAt("List element kind does not match the other elements", start);
                }
                result.add(element);
                skipWhitespace();
                int c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == ']') {
                    pos++;
                    break;
                } else {
                    throw error("Expected ',' or ']'");
                }
            }
            depth--;
            return result;
        }

        private SyrupTag bracketed() {
            boolean typedArray = pos + 2 < text.length()
                    && text.charAt(pos + 2) == ';'
                    && "BIL".indexOf(text.charAt(pos + 1)) >= 0;
            return typedArray ? array() : list();
        }

        private SyrupArray array() {
            char kind = text.charAt(pos + 1);
            pos += 3;
            List<Long> values = new ArrayList<>();
            skipWhitespace();
            if (peek() == ']') {
                pos++;
            } else {
                while (true) {
                    skipWhitespace();
                    int start = pos;
                    String token = bareToken();
                    if (token.isEmpty()) {
                        throw error("Expected an array element");
                    }
                    values.add(arrayElement(token, start, kind));
                    skipWhitespace();
                    int c = peek();
                    if (c == ',') {
                        pos++;
                    } else if (c == ']') {
                        pos++;
                        break;
                    } else {
                        throw error("Expected ',' or ']'");
                    }
                }
            }
            int size = values.size();
            if (kind == 'B') {
                byte[] bytes = new byte[size];
                for (int i = 0; i < size; i++) {
                    bytes[i] = values.get(i).byteValue();
                }
                return SyrupArray.ofBytes(bytes);
            }
            if (kind == 'I') {
                int[] ints = new int[size];
                for (int i = 0; i < size; i++) {
                    ints[i] = values.get(i).intValue();
                }
                return SyrupArray.ofInts(ints);
            }
            long[] longs = new long[size];
            for (int i = 0; i < size; i++) {
                longs[i] = values.get(i);
            }
            return SyrupArray.ofLongs(longs);
        }

        private long arrayElement(String token, int start, char kind) {
            Matcher m = NUMBER.matcher(token);
            if (!m.matches()) {
                throw errorAt("Malformed array element \"" + token + "\"", start);
            }
            String mantissa = m.group(1);
            String suffix = m.group(2).toLowerCase(Locale.ROOT);
            if (isFloating(mantissa)) {
                throw errorAt("Array elements must be integers", start);
            }
            String expected = kind == 'B' ? "b" : kind == 'L' ? "l" : "";
            if (!suffix.isEmpty() && !suffix.equals(expected)) {
                throw errorAt("Suffix \"" + suffix + "\" does not match the array kind", start);
            }
            long value;
            try {
                value = Long.parseLong(mantissa);
            } catch (NumberFormatException exception) {
                throw errorAt("Number out of range", start);
            }
            long min = kind == 'B' ? Byte.MIN_VALUE : kind == 'I' ? Integer.MIN_VALUE : Long.MIN_VALUE;
            long max = kind == 'B' ? Byte.MAX_VALUE : kind == 'I' ? Integer.MAX_VALUE : Long.MAX_VALUE;
            if (value < min || value > max) {
                throw errorAt("Number out of range", start);
            }
            return value;
        }

        private SyrupTag value() {
            int c = peek();
            if (c == -1) {
                throw error("Expected a value");
            }
            if (c == '{') {
                return compound();
            }
            if (c == '[') {
                return bracketed();
            }
            if (c == '"' || c == '\'') {
                return SyrupString.of(quoted());
            }
            return bare();
        }

        private SyrupTag bare() {
            int start = pos;
            String token = bareToken();
            if (token.isEmpty()) {
                throw error("Expected a value");
            }
            if (token.equalsIgnoreCase("true")) {
                return SyrupNumber.ofByte((byte) 1);
            }
            if (token.equalsIgnoreCase("false")) {
                return SyrupNumber.ofByte((byte) 0);
            }
            if (isNumberForm(token)) {
                return number(token, start);
            }
            return SyrupString.of(token);
        }

        private SyrupNumber number(String token, int start) {
            Matcher m = NUMBER.matcher(token);
            m.matches();
            String mantissa = m.group(1);
            String suffix = m.group(2).toLowerCase(Locale.ROOT);
            if (suffix.equals("f")) {
                float value = Float.parseFloat(mantissa);
                if (!Float.isFinite(value)) {
                    throw errorAt("Number out of range", start);
                }
                return SyrupNumber.ofFloat(value);
            }
            if (suffix.equals("d") || (suffix.isEmpty() && isFloating(mantissa))) {
                double value = Double.parseDouble(mantissa);
                if (!Double.isFinite(value)) {
                    throw errorAt("Number out of range", start);
                }
                return SyrupNumber.ofDouble(value);
            }
            long value;
            try {
                value = Long.parseLong(mantissa);
            } catch (NumberFormatException exception) {
                throw errorAt("Number out of range", start);
            }
            switch (suffix) {
                case "b" -> {
                    checkRange(value, Byte.MIN_VALUE, Byte.MAX_VALUE, start);
                    return SyrupNumber.ofByte((byte) value);
                }
                case "s" -> {
                    checkRange(value, Short.MIN_VALUE, Short.MAX_VALUE, start);
                    return SyrupNumber.ofShort((short) value);
                }
                case "l" -> {
                    return SyrupNumber.ofLong(value);
                }
                default -> {
                    checkRange(value, Integer.MIN_VALUE, Integer.MAX_VALUE, start);
                    return SyrupNumber.ofInt((int) value);
                }
            }
        }

        private void checkRange(long value, long min, long max, int start) {
            if (value < min || value > max) {
                throw errorAt("Number out of range", start);
            }
        }

        private String key() {
            if (peek() == '"' || peek() == '\'') {
                return quoted();
            }
            String token = bareToken();
            if (token.isEmpty()) {
                throw error("Expected a key");
            }
            return token;
        }

        private String quoted() {
            int start = pos;
            char quote = text.charAt(pos);
            pos++;
            StringBuilder out = new StringBuilder();
            while (true) {
                if (pos >= text.length()) {
                    throw errorAt("Unterminated string", start);
                }
                char c = text.charAt(pos);
                if (c == quote) {
                    pos++;
                    return out.toString();
                }
                if (c == '\\') {
                    if (pos + 1 >= text.length()) {
                        throw error("Unterminated escape sequence");
                    }
                    char escaped = text.charAt(pos + 1);
                    if (escaped != '\\' && escaped != '"' && escaped != '\'') {
                        throw error("Invalid escape sequence");
                    }
                    out.append(escaped);
                    pos += 2;
                } else {
                    out.append(c);
                    pos++;
                }
            }
        }

        private String bareToken() {
            int start = pos;
            while (pos < text.length() && isBare(text.charAt(pos))) {
                pos++;
            }
            return text.substring(start, pos);
        }

        private void enter() {
            if (++depth > MAX_DEPTH) {
                throw error("Nesting is deeper than " + MAX_DEPTH + " levels");
            }
        }

        private void expect(char expected) {
            if (peek() != expected) {
                throw error("Expected '" + expected + "'");
            }
            pos++;
        }

        private int peek() {
            return pos < text.length() ? text.charAt(pos) : -1;
        }

        private void skipWhitespace() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        private IllegalArgumentException error(String message) {
            return errorAt(message, pos);
        }

        private static IllegalArgumentException errorAt(String message, int position) {
            return new IllegalArgumentException(message + " at position " + position);
        }

        private static boolean isBare(char c) {
            return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == '+' || c == '-';
        }

        /**
         * Tells whether an unquoted token has a valid number form. Suffixes {@code b}, {@code s}, and
         * {@code L} need an integer mantissa. Suffixes {@code f} and {@code d} fit any mantissa.
         */
        private static boolean isNumberForm(String token) {
            Matcher m = NUMBER.matcher(token);
            if (!m.matches()) {
                return false;
            }
            String suffix = m.group(2).toLowerCase(Locale.ROOT);
            return suffix.isEmpty() || suffix.equals("f") || suffix.equals("d")
                    || !isFloating(m.group(1));
        }

        private static boolean isFloating(String mantissa) {
            return mantissa.indexOf('.') >= 0 || mantissa.indexOf('e') >= 0 || mantissa.indexOf('E') >= 0;
        }
    }
}
