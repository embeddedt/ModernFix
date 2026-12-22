@ModOption(
    defaultEnabled = false,
    description = """
        Some servers (Hypixel, for example) send chunks with missing chest and other block data, so those blocks
        appear invisible. This recreates the missing data on your side. Has no effect in singleplayer or on servers
        that send complete data.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.missing_block_entities;

import org.embeddedt.modernfix.annotation.ModOption;
