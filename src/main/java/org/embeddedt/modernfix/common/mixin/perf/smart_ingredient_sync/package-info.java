@ModOption(
    disabledWithMods = {"crafttweaker"},
    description = """
        Speeds up joining servers with many recipes by sending recipe ingredients that use item tags as just the tag
        name, rather than the full list of items. Only used when both the server and your game have ModernFix. If
        recipes show the wrong ingredients on a server, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.smart_ingredient_sync;

import org.embeddedt.modernfix.annotation.ModOption;
