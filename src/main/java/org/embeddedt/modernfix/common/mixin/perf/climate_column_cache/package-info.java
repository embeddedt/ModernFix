@ModOption(
    description = """
        Computes climate values that do not change with height, such as temperature and vegetation, once per column
        instead of at every height during biome generation. Produces exactly the same biomes as vanilla.
        """)
package org.embeddedt.modernfix.common.mixin.perf.climate_column_cache;

import org.embeddedt.modernfix.annotation.ModOption;
