@ModOption(
    defaultEnabled = false,
    description = """
        Hypixel sends chunks to the client that are missing some block entity data, which makes chests etc. appear
        invisible. This 'fixes' the problem by creating the needed data on the client. Has no effect for properly
        behaved servers or in singleplayer.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.missing_block_entities;

import org.embeddedt.modernfix.annotation.ModOption;
