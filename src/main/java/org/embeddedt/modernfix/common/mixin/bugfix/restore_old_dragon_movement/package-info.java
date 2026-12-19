@ModOption(
    defaultEnabled = false,
    description = """
        Fixes MC-272431, which tracks the ender dragon being unable to dive to the portal as it did in 1.13 and
        older. This causes the dragon to fly quite a bit differently from what modern players are used to and also
        patches out one-cycling, so it's not enabled by default. Thanks to Jukitsu for identifying the regression in
        the vanilla code.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.restore_old_dragon_movement;

import org.embeddedt.modernfix.annotation.ModOption;
