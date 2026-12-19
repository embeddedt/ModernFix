@ModOption(
    defaultEnabled = false,
    description = """
        Force-loads all mixins when launch finishes and then clears out mixin data structures to remove most of
        Mixin's memory footprint. Disabled by default for compatibility reasons.
        """)
package org.embeddedt.modernfix.common.mixin.perf.clear_mixin_classinfo;

import org.embeddedt.modernfix.annotation.ModOption;
