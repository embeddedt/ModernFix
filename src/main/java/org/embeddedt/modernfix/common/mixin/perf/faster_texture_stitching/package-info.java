@ModOption(
    disabledWithMods = {"optifine"},
    description = """
        All versions. Enables the game to use a faster texture stitching system originally written by SuperCoder79
        for lwjgl3ify on 1.7.10, which can save some time during loading. Rarely, it's been reported to cause weird
        artifacts on blocks or in GUIs, this may be a Sodium bug.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_texture_stitching;

import org.embeddedt.modernfix.annotation.ModOption;
