@ModOption(
    disabledWithMods = {"cyanide"},
    description = """
        Reduces log spam when recipes fail to load (for example because they reference a missing item) by printing a
        short message instead of the full error stacktrace. The error itself is still logged.
        """)
package org.embeddedt.modernfix.common.mixin.perf.datapack_reload_exceptions;

import org.embeddedt.modernfix.annotation.ModOption;
