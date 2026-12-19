@ModOption(
    disabledWithMods = {"cyanide"},
    description = """
        All versions. Reduces log spam and possibly slightly improves loading speed by not printing the stacktraces
        for some commonly thrown exceptions during datapack reload (e.g. missing items in loot tables/recipes). The
        message is still printed.
        """)
package org.embeddedt.modernfix.common.mixin.perf.datapack_reload_exceptions;

import org.embeddedt.modernfix.annotation.ModOption;
