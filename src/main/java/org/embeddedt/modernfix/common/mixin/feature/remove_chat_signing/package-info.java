@ModOption(
    defaultEnabled = false,
    disabledWithMods = {"nochatreports"},
    description = """
        Stops the game from getting chat-signing keys, so your chat messages are sent unsigned and can't be reported
        by signature, similar to No Chat Reports. Servers that require signed chat may refuse to let you join; if that
        happens, disable this option.
        """)
package org.embeddedt.modernfix.common.mixin.feature.remove_chat_signing;

import org.embeddedt.modernfix.annotation.ModOption;
