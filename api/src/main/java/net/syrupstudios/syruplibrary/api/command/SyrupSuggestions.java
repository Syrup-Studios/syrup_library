package net.syrupstudios.syruplibrary.api.command;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/** Suggestion helpers that match how vanilla commands filter by the typed prefix. */
public final class SyrupSuggestions {
    private SyrupSuggestions() {}

    /**
     * Suggests each value that matches the typed text, ignoring case. A value matches when the typed text
     * starts it, or starts a word after an underscore inside it. This is the rule vanilla uses for names.
     */
    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String value : values) {
            if (matchesWord(remaining, value.toLowerCase(Locale.ROOT))) builder.suggest(value);
        }
        return builder.buildFuture();
    }

    /** Returns whether the lowercase typed text starts the candidate or a word after an underscore. */
    private static boolean matchesWord(String typed, String candidate) {
        for (int i = 0; !candidate.startsWith(typed, i); i++) {
            i = candidate.indexOf('_', i);
            if (i < 0) return false;
        }
        return true;
    }
}
