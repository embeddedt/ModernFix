@ModOption(
    disabledWithMods = {"litematica"},
    description = """
        All versions. Modifies DFU initialization to happen the first time something needs to be upgraded. This
        sounds similar to LazyDFU but is distinctly implemented, as it avoids loading *any* DFU classes/data
        structures, while LazyDFU only disables rule optimization. Essentially, this option is a safer version of
        DataFixerSlayer as it will still load DFU when needed.

        You should typically continue to use LazyDFU even with this option enabled, as otherwise DFU rule
        optimization will cause lag.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dynamic_dfu;

import org.embeddedt.modernfix.annotation.ModOption;
