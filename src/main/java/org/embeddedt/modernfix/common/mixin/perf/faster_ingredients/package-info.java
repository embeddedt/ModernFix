@ModOption(
    disabledWithMods = {"vmp", "prefab"},
    description = """
        Speeds up recipe ingredients that accept any item from a tag, which makes crafting, recipe lookups and
        recipe viewers faster in large modpacks, and lets the game free memory used by ingredient item lists that
        are not in use. If recipes stop accepting items they should, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_ingredients;

import org.embeddedt.modernfix.annotation.ModOption;
