@ModOption(
    disabledWithMods = {"c2me", "moonrise"},
    description = """
        Reduces memory usage while exploring by unloading chunks around the edge of the loaded area that were only
        partly generated, once world generation no longer needs them. If world generation freezes or new chunks stop
        loading, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.release_protochunks;

import org.embeddedt.modernfix.annotation.ModOption;
