@ModOption(
    description = """
        Fixes a memory leak in vanilla caused by the ender dragon retaining a reference to the previous client
        world.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.ender_dragon_leak;

import org.embeddedt.modernfix.annotation.ModOption;
