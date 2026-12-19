@ModOption(
    description = """
        Speeds up capability lookups further by working out ahead of time which mods can answer them. If a feature
        from another mod stops working (for example a backpack's abilities, or an inventory that pipes or hoppers
        can no longer reach), try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_capabilities.bytecode_analysis;

import org.embeddedt.modernfix.annotation.ModOption;
