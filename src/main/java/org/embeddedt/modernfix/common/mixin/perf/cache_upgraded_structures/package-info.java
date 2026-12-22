@ModOption(
    description = """
        Speeds up loading mods that ship structures (such as villages and dungeons) saved in an old format, by saving
        the upgraded version of each structure and reusing it next time. A structure is upgraded again if its mod
        changes it. If structures look wrong after updating mods, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.cache_upgraded_structures;

import org.embeddedt.modernfix.annotation.ModOption;
