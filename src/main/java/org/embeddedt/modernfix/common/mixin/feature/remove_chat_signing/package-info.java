@ModOption(
    defaultEnabled = false,
    disabledWithMods = {"nochatreports"},
    description = """
        Prevents the Minecraft client from obtaining the keypair for chat signing. This disables the client's
        ability to sign chat messages (like No Chat Reports, but in a simpler, albeit less user-friendly way).
        """)
package org.embeddedt.modernfix.common.mixin.feature.remove_chat_signing;

import org.embeddedt.modernfix.annotation.ModOption;
