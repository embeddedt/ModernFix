@ModOption(
    description = """
        Speeds up game launch and world loading by giving resource and data pack reloading its own set of threads.
        This also keeps mods that limit the game's thread count, like Smooth Boot, from slowing down loading.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dedicated_reload_executor;

import org.embeddedt.modernfix.annotation.ModOption;
