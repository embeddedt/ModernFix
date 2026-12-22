@ModOption(
    defaultEnabled = false,
    enabledInDev = true,
    description = """
        Stops the area around the world spawn from being kept loaded all the time, which speeds up loading into a
        world and saves memory. Off by default because farms and machines near spawn stop running while no player is
        nearby. Unlike Ksyxis, the spawn area is never loaded at all.
        """)
package org.embeddedt.modernfix.common.mixin.perf.remove_spawn_chunks;

import org.embeddedt.modernfix.annotation.ModOption;
