@ModOption(
    defaultEnabled = false,
    description = """
        Frees memory used by the modding framework's bookkeeping once launch finishes, by applying all mod patches up
        front. Off by default because it can crash or break some mods; if problems appear after enabling it, disable
        it again.
        """)
package org.embeddedt.modernfix.common.mixin.perf.clear_mixin_classinfo;

import org.embeddedt.modernfix.annotation.ModOption;
