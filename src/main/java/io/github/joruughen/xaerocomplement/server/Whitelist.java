package io.github.joruughen.xaerocomplement.server;

import io.github.joruughen.xaerocomplement.common.StructureMarker;
import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** The whitelisted structure ids and their display names. Immutable. */
final class Whitelist {
    static final Whitelist EMPTY = new Whitelist(Map.of());

    private final Map<Identifier, String> names;

    private Whitelist(Map<Identifier, String> names) {
        this.names = names;
    }

    /**
     * Parses {@code namespace:path} or {@code namespace:path=Custom Name} entries.
     *
     * @param onInvalid receives every entry that was ignored because it is malformed
     */
    static Whitelist parse(List<?> entries, Consumer<Object> onInvalid) {
        Map<Identifier, String> names = new LinkedHashMap<>();
        for (Object entry : entries) {
            if (!(entry instanceof String text)) {
                onInvalid.accept(entry);
                continue;
            }
            int separator = text.indexOf('=');
            Identifier id = Identifier.tryParse((separator < 0 ? text : text.substring(0, separator)).strip());
            if (id == null || id.getPath().isEmpty()) {
                onInvalid.accept(entry);
                continue;
            }
            String custom = separator < 0 ? "" : text.substring(separator + 1).strip();
            names.put(id, limit(custom.isEmpty() ? deriveName(id) : custom));
        }
        return new Whitelist(names);
    }

    /** {@code minecraft:ancient_city} becomes {@code Ancient City}. */
    private static String deriveName(Identifier id) {
        StringBuilder name = new StringBuilder();
        for (String word : id.getPath().split("[_/.\\-]+")) {
            if (!word.isEmpty()) {
                if (!name.isEmpty()) {
                    name.append(' ');
                }
                name.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word, 1, word.length());
            }
        }
        return name.isEmpty() ? id.toString() : name.toString();
    }

    private static String limit(String name) {
        int end = StructureMarker.MAX_NAME_LENGTH;
        if (name.length() <= end) {
            return name;
        }
        if (Character.isHighSurrogate(name.charAt(end - 1))) {
            end--;
        }
        return name.substring(0, end).strip();
    }

    boolean isEmpty() {
        return names.isEmpty();
    }

    boolean contains(Identifier structure) {
        return names.containsKey(structure);
    }

    /** The display name of a whitelisted structure, or null if it is not whitelisted. */
    String name(Identifier structure) {
        return names.get(structure);
    }

    Set<Identifier> ids() {
        return Collections.unmodifiableSet(names.keySet());
    }
}
