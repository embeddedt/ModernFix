@ModOption(
    disabledWithMods = {"optifine"},
    description = """
        Prevents hard-to-trace rendering crashes caused by mods that leave the game's drawing state unbalanced while
        rendering entities (Forge issue #9118). If entities render oddly, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.entity_pose_stack;

import org.embeddedt.modernfix.annotation.ModOption;
