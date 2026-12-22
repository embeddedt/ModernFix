@ModOption(
    defaultEnabled = false,
    description = """
        Speeds up drawing items in inventories and other menus by skipping the sides you can't see. This can
        noticeably raise FPS on weaker graphics cards when many items are on screen, for example with a recipe viewer
        open. It is off by default. If items look invisible, flat or wrongly shaded in menus, disable this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.faster_item_rendering;

import org.embeddedt.modernfix.annotation.ModOption;
