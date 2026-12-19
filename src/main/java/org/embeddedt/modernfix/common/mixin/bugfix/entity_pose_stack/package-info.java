@ModOption(
    disabledWithMods = {"optifine"},
    description = """
        Fixes Forge issue #9118, where mods can cause undebuggable render crashes by pushing the matrix stack
        without popping it.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.entity_pose_stack;

import org.embeddedt.modernfix.annotation.ModOption;
