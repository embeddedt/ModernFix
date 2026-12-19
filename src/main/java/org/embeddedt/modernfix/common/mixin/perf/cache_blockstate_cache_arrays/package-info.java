@ModOption(
    description = """
        All versions. Avoids creating fresh copies of enum arrays each time a blockstate cache is initialized. Minor
        optimization, but easy to do.
        """)
package org.embeddedt.modernfix.common.mixin.perf.cache_blockstate_cache_arrays;

import org.embeddedt.modernfix.annotation.ModOption;
