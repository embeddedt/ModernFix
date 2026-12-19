@ModOption(
    disabledWithMods = {"dashloader"},
    description = """
        Makes most wall blocks share the same shape object instead of each one having its own copy. Can reduce
        memory usage substantially when lots of wall blocks are added by mods.
        """)
package org.embeddedt.modernfix.common.mixin.perf.deduplicate_wall_shapes;

import org.embeddedt.modernfix.annotation.ModOption;
