@ModOption(
    defaultEnabled = false,
    description = """
        Greatly reduces memory use and speeds up startup in large modpacks by loading block and item models only when
        they are first needed, instead of all at launch. Off by default because some mods' models need extra
        compatibility work. If models look missing, purple-and-black or wrongly textured, disable this option. See the
        Dynamic Resources FAQ on the ModernFix wiki for known issues.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dynamic_resources;

import org.embeddedt.modernfix.annotation.ModOption;
