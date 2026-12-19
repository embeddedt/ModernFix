@ModOption(
    description = """
        Adds the vanilla watchdog to singleplayer worlds as well, but just prints out the stacktraces rather than
        forcefully terminating the world. This version includes the functionality of Fullstack Watchdog, but the
        latter is still needed for multiplayer.
        """)
package org.embeddedt.modernfix.common.mixin.feature.integrated_server_watchdog;

import org.embeddedt.modernfix.annotation.ModOption;
