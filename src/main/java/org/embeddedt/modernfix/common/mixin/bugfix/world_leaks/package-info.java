@ModOption(
    description = """
        Reduces the memory usage of old client-side worlds that aren't needed after switching dimensions. These are
        normally garbage collected in vanilla, but mods sometimes retain references to them.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.world_leaks;

import org.embeddedt.modernfix.annotation.ModOption;
