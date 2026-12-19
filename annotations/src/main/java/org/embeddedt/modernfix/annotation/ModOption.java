package org.embeddedt.modernfix.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares a config option on the {@code package-info.java} of the mixin package it is named after
 * ({@code common.mixin.perf.foo} declares {@code mixin.perf.foo}). Options without mixins are declared the same way,
 * in a package that holds only the {@code package-info.java}.
 * <p>
 * The annotation processor collects these into {@code modernfix/options.json}, and the build generates the option
 * name and description keys of {@code en_us.json} from them.
 */
@Retention(RetentionPolicy.SOURCE)
@Target(ElementType.PACKAGE)
public @interface ModOption {
    /**
     * Shown to players in the config screen. Lines are joined with spaces, and a blank line starts a new paragraph.
     */
    String description();

    /**
     * Display name in the config screen; the option's key is shown when empty.
     */
    String name() default "";

    boolean defaultEnabled() default true;

    /**
     * Enables the option by default in a development environment, whatever {@link #defaultEnabled()} says.
     */
    boolean enabledInDev() default false;

    /**
     * The option is turned off when any of these mods is installed.
     */
    String[] disabledWithMods() default {};
}
