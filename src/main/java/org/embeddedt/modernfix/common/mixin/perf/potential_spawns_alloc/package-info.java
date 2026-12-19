@ModOption(
    description = """
        Optimizes the Forge event for finding potential mobs that can spawn. This reduces allocations and the
        overhead of rebuilding a weighted list when no mods modify the potential spawns.
        """)
package org.embeddedt.modernfix.common.mixin.perf.potential_spawns_alloc;

import org.embeddedt.modernfix.annotation.ModOption;
