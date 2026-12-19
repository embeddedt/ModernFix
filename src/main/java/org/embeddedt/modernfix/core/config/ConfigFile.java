package org.embeddedt.modernfix.core.config;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Reads and writes {@code modernfix-mixins.properties}. Every option is listed with its description; an option the user
 * hasn't set appears as a commented-out line holding its default, and an uncommented line is the user's choice.
 */
public final class ConfigFile {
    private static final int WIDTH = 100;
    private static final String RULE = "# " + "=".repeat(WIDTH - 2);

    private static final String HEADER = """
            # ModernFix configuration
            #
            # Each option below has a description and its default value. Lines starting with # are ignored,
            # so options you haven't changed are shown commented out.
            #
            #   To change an option:     remove the # at the start of its line, then set the value.
            #   To go back to default:   put the # back, or delete the line.
            #
            # Settings can also be changed in-game: Mods > ModernFix > Config. Restart the game to apply changes.
            # Deleting this file resets everything to defaults.
            """;

    private static final String OTHER_SOURCES = """
            # Options can also be set for every instance in .minecraft/global/modernfix-global-mixins.properties,
            # or with a JVM argument such as -Dmodernfix.config.mixin.perf.dynamic_resources=true.
            # A JVM argument takes precedence over everything else. Next come options that ModernFix turns off
            # because an incompatible mod is installed, then the global file, then this file.
            """;

    /**
     * Documentation written above an option's line.
     *
     * @param declaredDefault the default as written in the file, which doesn't depend on the environment
     */
    public record Docs(String description, List<String> disabledWithMods, String declaredDefault, boolean enabledInDev) {
    }

    /**
     * @param values the uncommented key/value pairs, in the file's own spelling
     */
    public record Contents(String text, Map<String, String> values) {
    }

    private ConfigFile() {
    }

    public static Contents read(Path path) throws IOException {
        if (!Files.exists(path)) {
            return new Contents(null, Map.of());
        }
        String text;
        try {
            text = Files.readString(path, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            // Files written by older versions use the platform charset
            text = Files.readString(path, StandardCharsets.ISO_8859_1);
        }
        return new Contents(text, parse(new StringReader(text)));
    }

    public static Map<String, String> parse(Reader reader) throws IOException {
        Properties properties = new Properties();
        properties.load(reader);
        Map<String, String> values = new TreeMap<>();
        properties.forEach((key, value) -> values.put((String)key, (String)value));
        return values;
    }

    /**
     * Reads the English option descriptions, with Markdown bold markers removed.
     */
    public static Map<String, String> loadDescriptions() {
        Map<String, String> descriptions = new TreeMap<>();
        for (Map.Entry<String, String> entry : OptionGroups.getEnglish().entrySet()) {
            if (entry.getKey().startsWith("modernfix.option.mixin.")) {
                descriptions.put(entry.getKey().substring("modernfix.option.".length()), entry.getValue().replace("**", ""));
            }
        }
        return descriptions;
    }

    /**
     * @param fileValues the values to write uncommented, already serialized; options not in it are written commented out
     * @param unrecognized uncommented entries that don't name an option, kept so they aren't lost
     */
    public static String render(List<Option<?>> options, Map<String, Docs> docs, Map<String, String> fileValues, Map<String, String> unrecognized) {
        StringBuilder out = new StringBuilder(HEADER);
        List<Option<?>> sorted = new ArrayList<>(options);
        sorted.sort(Comparator.comparing(Option::getName));

        for (Option<?> option : sorted) {
            if (!option.getName().startsWith("mixin.")) {
                writeEntry(out, option, docs.get(option.getName()), fileValues);
            }
        }

        Map<String, List<Option<?>>> groups = new LinkedHashMap<>();
        for (Option<?> option : sorted) {
            if (option.getName().startsWith("mixin.")) {
                groups.computeIfAbsent(OptionGroups.getGroup(option.getName()), g -> new ArrayList<>()).add(option);
            }
        }
        for (String group : OptionGroups.sort(groups.keySet())) {
            writeSectionHeader(out, OptionGroups.getEnglishTitle(group));
            for (Option<?> option : groups.get(group)) {
                writeEntry(out, option, docs.get(option.getName()), fileValues);
            }
        }

        writeSectionHeader(out, "Other ways to set options");
        out.append('\n').append(OTHER_SOURCES);

        if (!unrecognized.isEmpty()) {
            writeSectionHeader(out, "Not recognized by this version of ModernFix (ignored)");
            out.append('\n');
            unrecognized.forEach((key, value) -> out.append(escape(key, true)).append('=').append(escape(value, false)).append('\n'));
        }
        return out.toString();
    }

    private static void writeSectionHeader(StringBuilder out, String title) {
        out.append('\n').append(RULE).append('\n').append("# ").append(title).append('\n').append(RULE).append('\n');
    }

    private static void writeEntry(StringBuilder out, Option<?> option, Docs docs, Map<String, String> fileValues) {
        out.append('\n');
        String declaredDefault = docs != null ? docs.declaredDefault() : null;
        if (docs != null && docs.description() != null) {
            appendComment(out, docs.description());
        }
        if (docs != null && !docs.disabledWithMods().isEmpty()) {
            appendComment(out, "Turned off automatically when any of these mods is installed: " + String.join(", ", docs.disabledWithMods()));
        }
        List<String> allowed = option.getType().allowedValues();
        String defaultLine = "Default: " + declaredDefault;
        if (docs != null && docs.enabledInDev()) {
            defaultLine += " (true in development environments)";
        }
        if (allowed != null) {
            defaultLine = "Values: " + String.join(", ", allowed) + ". " + defaultLine;
        }
        appendComment(out, defaultLine);

        String key = escape(option.getName(), true);
        String value = fileValues.get(option.getName());
        if (value != null) {
            out.append(key).append('=').append(escape(value, false)).append('\n');
        } else {
            out.append('#').append(key).append('=').append(escape(declaredDefault, false)).append('\n');
        }
    }

    private static void appendComment(StringBuilder out, String text) {
        String[] paragraphs = text.strip().split("\\s*\n\\s*");
        for (int i = 0; i < paragraphs.length; i++) {
            if (i > 0) {
                out.append("#\n");
            }
            StringBuilder line = new StringBuilder("#");
            for (String word : paragraphs[i].split(" +")) {
                if (line.length() > 1 && line.length() + 1 + word.length() > WIDTH) {
                    out.append(line).append('\n');
                    line = new StringBuilder("#");
                }
                line.append(' ').append(word);
            }
            out.append(line).append('\n');
        }
    }

    /**
     * Escapes text the way {@link Properties#load} expects.
     */
    private static String escape(String text, boolean isKey) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\f' -> out.append("\\f");
                case ' ' -> out.append(isKey || i == 0 ? "\\ " : " ");
                case '=', ':', '#', '!' -> out.append(isKey || i == 0 ? "\\" + c : String.valueOf(c));
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * Writes the text unless the file already holds it, ignoring line-ending differences.
     *
     * @return whether the file was written
     */
    public static boolean writeIfChanged(Path path, String currentText, String text) throws IOException {
        if (currentText != null && currentText.replace("\r\n", "\n").equals(text)) {
            return false;
        }
        Path dir = path.toAbsolutePath().getParent();
        Files.createDirectories(dir);
        Path temp = Files.createTempFile(dir, path.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temp, text, StandardCharsets.UTF_8);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
        return true;
    }
}
