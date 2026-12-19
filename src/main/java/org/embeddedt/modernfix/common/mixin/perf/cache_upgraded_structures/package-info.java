@ModOption(
    description = """
        All versions. Many mods ship outdated structure files, which requires the game to upgrade them using DFU
        every single time they are loaded. This can be quite slow. This patch adds logic to instead save the
        upgraded version of the structure, and reuse it on the next load. To handle the case that the mod changes a
        structure file but not the name, the original file's hash is compared against the cached version, and if
        they do not match the structure will be upgraded again.
        """)
package org.embeddedt.modernfix.common.mixin.perf.cache_upgraded_structures;

import org.embeddedt.modernfix.annotation.ModOption;
