@ModOption(
    defaultEnabled = false,
    name = "Disable vanilla search trees anyway",
    description = """
        Only has an effect if `mixin.perf.blast_search_trees` is enabled with no compatible recipe viewer installed,
        and is not recommended: it skips building the vanilla search trees anyway, which makes the creative
        inventory search return no results. It exists for advanced setups that provide their own search
        implementation.
        """)
package org.embeddedt.modernfix.common.mixin.perf.blast_search_trees.force;

import org.embeddedt.modernfix.annotation.ModOption;
