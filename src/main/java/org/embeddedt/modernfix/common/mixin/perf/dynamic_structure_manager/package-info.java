@ModOption(
    description = """
        Lets the game free memory used by structure templates (villages, dungeons and other generated structures) when
        memory runs low, instead of keeping every one loaded forever. It also avoids stalls when several threads load
        structures at once. If structures fail to generate or generate incorrectly, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.dynamic_structure_manager;

import org.embeddedt.modernfix.annotation.ModOption;
