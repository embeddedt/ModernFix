@ModOption(
    description = """
        Fixes an issue causing registration of blocks/items to slow down proportional to the number already
        registered. This improves startup time.
        """)
package org.embeddedt.modernfix.common.mixin.perf.mojang_registry_size;

import org.embeddedt.modernfix.annotation.ModOption;
