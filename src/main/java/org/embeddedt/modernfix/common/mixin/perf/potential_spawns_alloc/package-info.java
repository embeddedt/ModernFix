@ModOption(
    description = """
        Reduces lag from mob spawning by skipping needless work when no mod changes which mobs can spawn in an area.
        If mobs stop spawning or the wrong mobs spawn, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.potential_spawns_alloc;

import org.embeddedt.modernfix.annotation.ModOption;
