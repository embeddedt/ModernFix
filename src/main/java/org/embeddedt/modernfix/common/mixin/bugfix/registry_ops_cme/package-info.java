@ModOption(
    description = """
        Fixes a rare crash (ConcurrentModificationException) that can happen when data packs and mod data are read
        on several threads at once, for example while loading a world.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.registry_ops_cme;

import org.embeddedt.modernfix.annotation.ModOption;
