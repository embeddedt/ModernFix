@ModOption(
    description = """
        Reduces memory usage during world generation by not making extra copies of already generated chunks when
        nearby chunks that are still generating need to look at them.
        """)
package org.embeddedt.modernfix.common.mixin.perf.compact_imposterprotochunks;

import org.embeddedt.modernfix.annotation.ModOption;
