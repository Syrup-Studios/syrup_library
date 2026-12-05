package net.syrupstudios.syruplibrary.api.world;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Objects;

/**
 * A position with rotation in a dimension.
 *
 * @param dimension the dimension ID, for example {@code minecraft:overworld}
 */
public record SyrupLocation(String dimension, double x, double y, double z, float yaw, float pitch) {
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("dim", dimension);
        JsonArray pos = new JsonArray();
        pos.add(x);
        pos.add(y);
        pos.add(z);
        json.add("pos", pos);
        json.addProperty("yaw", yaw);
        json.addProperty("pitch", pitch);
        return json;
    }

    public static SyrupLocation fromJson(JsonObject json) {
        try {
            if (!json.has("dim") || !json.has("pos") || !json.has("yaw") || !json.has("pitch")) {
                throw new IllegalArgumentException("Missing location field");
            }
            if (!json.get("dim").isJsonPrimitive() || !json.get("dim").getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Invalid dimension field");
            }
            JsonArray pos = json.getAsJsonArray("pos");
            if (pos.size() != 3) throw new IllegalArgumentException("Position needs 3 numbers");
            for (int i = 0; i < pos.size(); i++) {
                if (!pos.get(i).isJsonPrimitive() || !pos.get(i).getAsJsonPrimitive().isNumber()) {
                    throw new IllegalArgumentException("Position needs 3 numbers");
                }
            }
            JsonPrimitive yaw = requireNumber(json, "yaw");
            JsonPrimitive pitch = requireNumber(json, "pitch");
            return new SyrupLocation(json.get("dim").getAsString(), pos.get(0).getAsDouble(),
                    pos.get(1).getAsDouble(), pos.get(2).getAsDouble(), yaw.getAsFloat(), pitch.getAsFloat());
        } catch (RuntimeException exception) {
            if (exception instanceof IllegalArgumentException) throw exception;
            throw new IllegalArgumentException("Invalid location JSON", exception);
        }
    }

    private static JsonPrimitive requireNumber(JsonObject json, String field) {
        if (!json.has(field) || !json.get(field).isJsonPrimitive()
                || !json.get(field).getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Invalid numeric field: " + field);
        }
        return json.get(field).getAsJsonPrimitive();
    }

    public SyrupLocation {
        Objects.requireNonNull(dimension, "dimension");
    }

    /** Returns a copy with another rotation. */
    public SyrupLocation withRotation(float yaw, float pitch) {
        return new SyrupLocation(dimension, x, y, z, yaw, pitch);
    }
}
