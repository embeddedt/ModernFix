@ModOption(
    // Its resource caching breaks OptiFine's connected textures.
    disabledWithMods = {"optifine"},
    description = """
        Greatly speeds up game startup and resource reloads by remembering which files exist in mod and vanilla
        resource packs instead of checking the disk every time. If textures, models or sounds from mods don't load, or
        don't update after you change files, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.resourcepacks;

import org.embeddedt.modernfix.annotation.ModOption;
