@ModOption(
    disabledWithMods = {"optifine"},
    description = """
        Speeds up building the block and item texture atlases during startup and resource reloads, which can save some
        loading time in large modpacks. If you see odd artifacts on blocks, items or in menus, try disabling this
        option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_texture_stitching;

import org.embeddedt.modernfix.annotation.ModOption;
