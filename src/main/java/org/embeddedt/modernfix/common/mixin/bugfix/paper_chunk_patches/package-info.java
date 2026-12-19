@ModOption(
    disabledWithMods = {"c2me"},
    description = """
        1.18 and newer. **A key optimization.** Ports a patch from Paper that fixes issues on 1.17 with chunkloading
        requiring huge amounts of memory and generating many `CompletableFuture` instances. 1.18+ are now able to
        load worlds on only 400MB of memory like 1.16 could.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.paper_chunk_patches;

import org.embeddedt.modernfix.annotation.ModOption;
