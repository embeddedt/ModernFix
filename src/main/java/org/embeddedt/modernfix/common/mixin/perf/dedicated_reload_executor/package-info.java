@ModOption(
    description = """
        All versions. Moves resource pack and data pack reloading to a dedicated worker pool instead of using the
        default `Worker-Main` threads. This allows mods to Smooth Boot to still potentially improve singleplayer
        performance at runtime while not slowing down launch due to a limited thread count.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dedicated_reload_executor;

import org.embeddedt.modernfix.annotation.ModOption;
