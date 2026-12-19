@ModOption(
    description = """
        Improves on vanilla's existing caching for creative tab contents in a way that is compatible with the timing
        requirements of mods like JEI/EMI. This can reduce the lag spike when opening the creative inventory for the
        first time in a modpack.
        """)
package org.embeddedt.modernfix.common.mixin.perf.memoize_creative_tab_build;

import org.embeddedt.modernfix.annotation.ModOption;
