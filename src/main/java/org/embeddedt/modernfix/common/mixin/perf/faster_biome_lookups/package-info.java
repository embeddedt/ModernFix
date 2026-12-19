@ModOption(
    description = """
        Speeds up biome checks on the server, which reduces lag from mob spawning, weather and mods that check
        biomes often. If biomes seem wrong in loaded areas (for example the wrong mobs spawning or the wrong
        weather), try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.perf.faster_biome_lookups;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
