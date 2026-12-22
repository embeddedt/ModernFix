@ModOption(
    disabledWithMods = {"litematica"},
    description = """
        Reduces the startup time and memory used by the system that upgrades worlds and data from older Minecraft
        versions, by setting it up only when it is needed and freeing its memory once it is no longer in use. If old
        worlds or modded data fail to upgrade correctly, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dynamic_dfu;

import org.embeddedt.modernfix.annotation.ModOption;
