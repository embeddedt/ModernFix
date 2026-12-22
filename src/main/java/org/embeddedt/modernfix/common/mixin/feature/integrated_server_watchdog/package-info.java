@ModOption(
    description = """
        Logs a report of what the game was doing whenever a singleplayer world takes more than 40 seconds to finish a
        single tick, which helps find the cause of freezes. Unlike the server watchdog, it never stops the world.
        """)
package org.embeddedt.modernfix.common.mixin.feature.integrated_server_watchdog;

import org.embeddedt.modernfix.annotation.ModOption;
