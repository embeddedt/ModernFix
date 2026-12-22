@ModOption(
    description = """
        Frees 10 MB of memory the game keeps in reserve for its out-of-memory screen. If you run out of memory, the
        game may crash instead of showing that screen; disable this option if you want the screen back.
        """)
package org.embeddedt.modernfix.common.mixin.perf.release_memory_reserve;

import org.embeddedt.modernfix.annotation.ModOption;
