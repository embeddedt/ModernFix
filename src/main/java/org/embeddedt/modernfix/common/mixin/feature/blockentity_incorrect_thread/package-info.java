@ModOption(
    defaultEnabled = false,
    description = """
        **This is a debug option and should not be enabled for regular gameplay.** Attempts to detect mods
        interacting with block entities on the wrong thread and crash the game with more information, rather than an
        unclear ConcurrentModificationException
        """)
package org.embeddedt.modernfix.common.mixin.feature.blockentity_incorrect_thread;

import org.embeddedt.modernfix.annotation.ModOption;
