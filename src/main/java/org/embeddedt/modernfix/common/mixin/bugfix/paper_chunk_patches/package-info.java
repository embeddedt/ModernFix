@ModOption(
    disabledWithMods = {"c2me"},
    description = """
        Greatly reduces the memory needed to load and generate worlds, especially when many chunks load at once, such
        as when joining a world or exploring quickly. If chunks fail to load or stay empty, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.paper_chunk_patches;

import org.embeddedt.modernfix.annotation.ModOption;
