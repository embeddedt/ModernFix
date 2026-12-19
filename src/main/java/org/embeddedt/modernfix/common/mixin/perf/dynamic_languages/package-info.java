@ModOption(
    description = """
        Reduces memory usage in large modpacks by letting the game drop translations from memory when it needs the
        space, and read them back from the language files when they are shown. If some text in menus or tooltips
        shows up untranslated or wrong, try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.perf.dynamic_languages;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
