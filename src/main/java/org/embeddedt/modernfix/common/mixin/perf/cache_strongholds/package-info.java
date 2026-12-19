@ModOption(
    disabledWithMods = {"littletiles"},
    description = """
        All versions. Saves the generated list of stronghold positions with the world, instead of regenerating it on
        every world load. Saves a little bit of time on 1.16, and quite a bit more on 1.18 and 1.19.
        """)
package org.embeddedt.modernfix.common.mixin.perf.cache_strongholds;

import org.embeddedt.modernfix.annotation.ModOption;
