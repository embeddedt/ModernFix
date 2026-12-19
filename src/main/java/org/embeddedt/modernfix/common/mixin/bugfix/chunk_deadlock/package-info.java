@ModOption(
    // Both make their own changes to the server chunk manager.
    disabledWithMods = {"c2me", "dimthread"},
    description = """
        Attempts to prevent chunk system deadlocks or provide additional debug information in the log when they
        occur. These deadlocks usually manifest as the server freezing indefinitely (e.g. entities not moving),
        while the client continues to work just fine.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.chunk_deadlock;

import org.embeddedt.modernfix.annotation.ModOption;
