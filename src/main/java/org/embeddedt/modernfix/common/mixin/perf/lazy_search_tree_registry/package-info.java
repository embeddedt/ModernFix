@ModOption(
    description = """
        Speeds up joining worlds by preparing the creative inventory search (on newer Minecraft versions, the recipe
        book search) the first time you search, instead of while the world is loading. The first search may take a
        moment longer.
        """)
package org.embeddedt.modernfix.common.mixin.perf.lazy_search_tree_registry;

import org.embeddedt.modernfix.annotation.ModOption;
