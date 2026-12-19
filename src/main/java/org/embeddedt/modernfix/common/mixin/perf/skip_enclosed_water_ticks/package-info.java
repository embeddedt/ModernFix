@ModOption(
    description = """
        Reduces lag when new chunks finish generating, especially in oceans, by skipping water updates that cannot
        change anything because the water is already surrounded by water or solid blocks. If water behaves
        differently in newly generated chunks with a mod that changes how water flows, try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.perf.skip_enclosed_water_ticks;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
