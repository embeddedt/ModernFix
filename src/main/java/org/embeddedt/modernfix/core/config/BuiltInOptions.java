package org.embeddedt.modernfix.core.config;

import org.embeddedt.modernfix.annotation.FeatureLevel;

import java.util.List;

/**
 * Options that aren't named after a mixin package, so they can't be declared with {@code @ModOption}.
 */
public class BuiltInOptions {
    public static final String STABILITY_LEVEL = "stability_level";

    public record Declaration<T>(String name, OptionType<T> type, T defaultValue, String description) {
        Option<T> create() {
            return new Option<>(this.name, this.type, this.defaultValue);
        }
    }

    public static final List<Declaration<?>> DECLARATIONS = List.of(
            new Declaration<>(STABILITY_LEVEL, OptionType.enumType(FeatureLevel.class), FeatureLevel.GA,
                    "Lets you turn on features that are still being tested. GA uses only finished features; BETA adds "
                            + "features that may still have bugs.")
    );
}
