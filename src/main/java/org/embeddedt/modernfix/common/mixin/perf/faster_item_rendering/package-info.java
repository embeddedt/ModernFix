@ModOption(
    defaultEnabled = false,
    description = """
        All versions. Avoids rendering the sides of items in GUIs. (Yes, vanilla appears to do that.)

        This can triple FPS with a mod like REI/JEI installed on weaker GPUs, if enough items are visible. Disabled
        by default since it's new and not tested much, but should be safe. The most likely issue is items being
        completely invisible in GUIs, or appearing flat in the world.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_item_rendering;

import org.embeddedt.modernfix.annotation.ModOption;
