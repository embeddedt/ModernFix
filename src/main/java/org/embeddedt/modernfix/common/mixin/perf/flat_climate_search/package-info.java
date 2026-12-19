@ModOption(
    description = """
        Speeds up the biome lookup during world generation by searching a flat copy of the climate parameter tree.
        Returns exactly the same biomes as vanilla.
        """)
package org.embeddedt.modernfix.common.mixin.perf.flat_climate_search;

import org.embeddedt.modernfix.annotation.ModOption;
