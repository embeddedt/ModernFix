@ModOption(
    description = """
        Reduces memory used by the list of mod classes Forge keeps after loading. If a mod fails to find its own
        content or features at startup, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.compact_mod_scan_data;

import org.embeddedt.modernfix.annotation.ModOption;
