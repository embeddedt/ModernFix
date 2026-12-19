@ModOption(
    description = """
        Speeds up loading into singleplayer worlds by pausing the world until your game has finished loading into
        it, so the world does not compete with loading for CPU time and nothing happens before you can see it.
        """)
package org.embeddedt.modernfix.common.mixin.perf.suspend_integrated_server_during_load;

import org.embeddedt.modernfix.annotation.ModOption;
