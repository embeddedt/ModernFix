@ModOption(
    defaultEnabled = false,
    description = """
        **This is a debug option and should not be enabled for regular gameplay.** Crashes the game with a report
        naming the responsible thread when a mod touches block entities from the wrong thread, instead of leaving a
        confusing crash for later. It can make a modpack that otherwise works crash.
        """)
package org.embeddedt.modernfix.common.mixin.feature.blockentity_incorrect_thread;

import org.embeddedt.modernfix.annotation.ModOption;
