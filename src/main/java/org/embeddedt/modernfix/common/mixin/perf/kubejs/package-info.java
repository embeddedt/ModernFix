@ModOption(
    description = """
        1.16 only. Optimizations to KubeJS to avoid needless `ItemStack` copying, etc., which reduces the time taken
        to load datapacks.
        """)
package org.embeddedt.modernfix.common.mixin.perf.kubejs;

import org.embeddedt.modernfix.annotation.ModOption;
