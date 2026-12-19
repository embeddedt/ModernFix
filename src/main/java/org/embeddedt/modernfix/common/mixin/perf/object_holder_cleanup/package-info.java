@ModOption(
    description = """
        Reduces memory usage after startup by discarding information Forge keeps about mods' blocks, items and other
        content that is only needed when one mod replaces content from another.
        """)
package org.embeddedt.modernfix.common.mixin.perf.object_holder_cleanup;

import org.embeddedt.modernfix.annotation.ModOption;
