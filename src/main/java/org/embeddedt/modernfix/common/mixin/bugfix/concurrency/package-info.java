@ModOption(
    description = """
        Fixes rare, random crashes during game loading caused by threading problems, such as mods registering resource
        reload listeners too late.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.concurrency;

import org.embeddedt.modernfix.annotation.ModOption;
