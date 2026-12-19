@ModOption(
    description = """
        Fixes a major oversight in Forge's early error handling code that causes some parts of mods to load, but not
        others, which usually results in the game crashing rather than displaying the intended error screen. This
        issue was fixed in NeoForge, and eventually fixed in new enough versions of Forge.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.forge_at_inject_error;

import org.embeddedt.modernfix.annotation.ModOption;
