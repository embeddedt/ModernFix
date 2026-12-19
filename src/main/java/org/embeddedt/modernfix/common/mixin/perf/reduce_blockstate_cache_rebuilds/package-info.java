@ModOption(
    description = """
        All versions. **A key optimization.** Newer Minecraft versions (after 1.12) implemented a blockstate cache
        system that caches frequently used information about a blockstate, such as whether it is solid, its
        collision shape, etc. Rebuilding this cache is quite fast in vanilla (it takes only a second or two) but is
        quite slow with many mods installed, as there are many more blockstates present in the game which all must
        have their caches rebuilt.

        This problem is exacerbated by Forge as the cache is rebuilt at many points when the data would almost
        certainly be unused before the next rebuild. Examples include right before reaching the main menu (during
        the "Freezing data" stage), as well as multiple (!) times when a world is being loaded.

        ModernFix solves this performance bottleneck by instead making cache rebuilds lazy. Each blockstate rebuilds
        its cache the first time the data would be accessed. At any point when vanilla or Forge would attempt to
        rebuild caches for all blockstates, this is redirected to simply invalidate the cache on each blockstate
        instead.

        This should not have any impact on TPS after startup concludes.
        """)
package org.embeddedt.modernfix.common.mixin.perf.reduce_blockstate_cache_rebuilds;

import org.embeddedt.modernfix.annotation.ModOption;
