package org.embeddedt.modernfix.core.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Groups options by the package under the mixin root: {@code mixin.perf.foo} is in group {@code perf}. Options directly
 * under the root, like {@code mixin.devenv}, are in {@link #OTHER}. A group's title is the en_us.json key
 * {@code modernfix.option.group.<group>}, and groups are ordered as those keys are.
 */
public final class OptionGroups {
    public static final String OTHER = "other";

    private static final String TITLE_PREFIX = "modernfix.option.group.";

    private static Map<String, String> english;

    private OptionGroups() {
    }

    public static String getGroup(String optionName) {
        int first = optionName.indexOf('.');
        int second = optionName.indexOf('.', first + 1);
        if (!optionName.startsWith("mixin.") || second < 0) {
            return OTHER;
        }
        return optionName.substring(first + 1, second);
    }

    public static String getTitleKey(String group) {
        return TITLE_PREFIX + group;
    }

    public static String getEnglishTitle(String group) {
        return getEnglish().getOrDefault(getTitleKey(group), group);
    }

    /**
     * Sorts groups in the order their titles appear in en_us.json, followed by untitled groups alphabetically.
     */
    public static List<String> sort(Collection<String> groups) {
        List<String> sorted = new ArrayList<>();
        for (String key : getEnglish().keySet()) {
            if (key.startsWith(TITLE_PREFIX)) {
                String group = key.substring(TITLE_PREFIX.length());
                if (groups.contains(group)) {
                    sorted.add(group);
                }
            }
        }
        groups.stream().filter(group -> !sorted.contains(group)).sorted().forEach(sorted::add);
        return sorted;
    }

    /**
     * The English translations, read from the jar since Minecraft's language system doesn't exist during early loading.
     */
    static synchronized Map<String, String> getEnglish() {
        if (english == null) {
            Map<String, String> lang = new LinkedHashMap<>();
            try (InputStream stream = OptionGroups.class.getResourceAsStream("/assets/modernfix/lang/en_us.json")) {
                if (stream != null) {
                    JsonObject object = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                    for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                        lang.put(entry.getKey(), entry.getValue().getAsString());
                    }
                }
            } catch (IOException | RuntimeException e) {
                ModernFixEarlyConfig.LOGGER.error("Could not read en_us.json", e);
            }
            english = Collections.unmodifiableMap(lang);
        }
        return english;
    }
}
