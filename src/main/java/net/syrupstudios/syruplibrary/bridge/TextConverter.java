package net.syrupstudios.syruplibrary.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
//? if >=1.20.5 {
import net.minecraft.network.chat.ComponentSerialization;
//?}
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.TextComponent;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.TranslatableComponent;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.event.ClickEvent;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.event.HoverEvent;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.format.Style;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.format.TextColor;
import net.syrupstudios.syruplibrary.libs.kyori.adventure.text.format.TextDecoration;

import java.util.Optional;

/**
 * Converts text between Adventure components and Minecraft components. Minecraft components are built
 * from JSON, so this class only uses the JSON format that the running game accepts.
 */
final class TextConverter {
    private TextConverter() {
    }

    /** Converts an Adventure component to a Minecraft component. */
    static Component toMinecraft(net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component component) {
        return parse(toJson(component), plainText(component));
    }

    /** Converts a Minecraft component to an Adventure component, preserving text, colors, and decorations. */
    static net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component toAdventure(Component component) {
        TextComponent.Builder root = net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component.text();
        boolean[] hasRuns = {false};
        net.minecraft.network.chat.FormattedText.StyledContentConsumer<Object> visitor = (mcStyle, text) -> {
            if (text.isEmpty()) return Optional.empty();
            hasRuns[0] = true;
            Style.Builder style = Style.style();
            if (mcStyle.getColor() != null) {
                style.color(TextColor.color(mcStyle.getColor().getValue()));
            }
            style.decoration(TextDecoration.BOLD, mcStyle.isBold() ? TextDecoration.State.TRUE : TextDecoration.State.FALSE);
            style.decoration(TextDecoration.ITALIC, mcStyle.isItalic() ? TextDecoration.State.TRUE : TextDecoration.State.FALSE);
            style.decoration(TextDecoration.UNDERLINED, mcStyle.isUnderlined() ? TextDecoration.State.TRUE : TextDecoration.State.FALSE);
            style.decoration(TextDecoration.STRIKETHROUGH, mcStyle.isStrikethrough() ? TextDecoration.State.TRUE : TextDecoration.State.FALSE);
            style.decoration(TextDecoration.OBFUSCATED, mcStyle.isObfuscated() ? TextDecoration.State.TRUE : TextDecoration.State.FALSE);
            if (mcStyle.getInsertion() != null) style.insertion(mcStyle.getInsertion());
            root.append(net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component.text(text, style.build()));
            return Optional.empty();
        };
        //? if >=26.4 {
        /*component.visitUnbounded(visitor, net.minecraft.network.chat.Style.EMPTY);
        *///?} else
        component.visit(visitor, net.minecraft.network.chat.Style.EMPTY);
        return hasRuns[0] ? root.build() : net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component.empty();
    }

    /** True when the running game reads the click event format of 1.21.5 and later. */
    private static final class EventFormat {
        static final boolean NEW = detect();

        private EventFormat() {
        }

        private static boolean detect() {
            try {
                JsonObject click = new JsonObject();
                click.addProperty("action", "run_command");
                click.addProperty("command", "/help");
                JsonObject probe = new JsonObject();
                probe.addProperty("text", "");
                probe.add("click_event", click);
                Component parsed = parse(probe, "");
                return parsed.getStyle().getClickEvent() != null;
            } catch (RuntimeException exception) {
                return false;
            }
        }
    }

    private static JsonObject toJson(net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component component) {
        JsonObject json = new JsonObject();
        if (component instanceof TextComponent text) {
            json.addProperty("text", text.content());
        } else if (component instanceof TranslatableComponent translatable) {
            json.addProperty("translate", translatable.key());
            if (translatable.fallback() != null) {
                json.addProperty("fallback", translatable.fallback());
            }
            JsonArray with = new JsonArray();
            for (var argument : translatable.arguments()) {
                with.add(toJson(argument.asComponent()));
            }
            json.add("with", with);
        } else {
            json.addProperty("text", "");
        }

        Style style = component.style();
        TextColor color = style.color();
        if (color != null) json.addProperty("color", color.asHexString());
        writeDecoration(json, "bold", style, TextDecoration.BOLD);
        writeDecoration(json, "italic", style, TextDecoration.ITALIC);
        writeDecoration(json, "underlined", style, TextDecoration.UNDERLINED);
        writeDecoration(json, "strikethrough", style, TextDecoration.STRIKETHROUGH);
        writeDecoration(json, "obfuscated", style, TextDecoration.OBFUSCATED);
        if (style.insertion() != null) json.addProperty("insertion", style.insertion());
        if (style.clickEvent() != null) writeClickEvent(json, style.clickEvent());
        if (style.hoverEvent() != null) writeHoverEvent(json, style.hoverEvent());

        JsonArray extra = new JsonArray();
        for (net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component child : component.children()) {
            extra.add(toJson(child));
        }
        if (extra.size() > 0) json.add("extra", extra);
        return json;
    }

    private static void writeDecoration(JsonObject json, String key, Style style, TextDecoration decoration) {
        TextDecoration.State state = style.decoration(decoration);
        if (state != TextDecoration.State.NOT_SET) {
            json.addProperty(key, state == TextDecoration.State.TRUE);
        }
    }

    private static void writeClickEvent(JsonObject json, ClickEvent event) {
        String name;
        if (event.action() == ClickEvent.Action.OPEN_URL) {
            name = "open_url";
        } else if (event.action() == ClickEvent.Action.RUN_COMMAND) {
            name = "run_command";
        } else if (event.action() == ClickEvent.Action.SUGGEST_COMMAND) {
            name = "suggest_command";
        } else if (event.action() == ClickEvent.Action.CHANGE_PAGE) {
            name = "change_page";
        } else if (event.action() == ClickEvent.Action.COPY_TO_CLIPBOARD) {
            name = "copy_to_clipboard";
        } else {
            return;
        }

        JsonObject click = new JsonObject();
        click.addProperty("action", name);
        if (!EventFormat.NEW) {
            click.addProperty("value", event.value());
            json.add("clickEvent", click);
            return;
        }
        switch (name) {
            case "run_command", "suggest_command" -> click.addProperty("command", event.value());
            case "open_url" -> click.addProperty("url", event.value());
            case "change_page" -> click.addProperty("page", Integer.parseInt(event.value()));
            default -> click.addProperty("value", event.value());
        }
        json.add("click_event", click);
    }

    private static void writeHoverEvent(JsonObject json, HoverEvent<?> event) {
        if (event.action() != HoverEvent.Action.SHOW_TEXT) return;
        Object value = event.value();
        if (!(value instanceof net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component text)) return;

        JsonObject hover = new JsonObject();
        hover.addProperty("action", "show_text");
        if (EventFormat.NEW) {
            hover.add("value", toJson(text));
            json.add("hover_event", hover);
        } else {
            hover.add("contents", toJson(text));
            json.add("hoverEvent", hover);
        }
    }

    private static Component parse(JsonElement json, String fallback) {
        //? if <1.20.5 {
        /*return Component.Serializer.fromJson(json);
        *///?} else {
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                .result()
                .orElseGet(() -> Component.literal(fallback));
        //?}
    }

    private static String plainText(net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component component) {
        StringBuilder builder = new StringBuilder();
        if (component instanceof TextComponent text) {
            builder.append(text.content());
        } else if (component instanceof TranslatableComponent translatable) {
            builder.append(translatable.key());
        }
        for (net.syrupstudios.syruplibrary.libs.kyori.adventure.text.Component child : component.children()) {
            builder.append(plainText(child));
        }
        return builder.toString();
    }
}
