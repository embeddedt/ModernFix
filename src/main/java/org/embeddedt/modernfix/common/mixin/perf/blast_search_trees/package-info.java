@ModOption(
    description = """
        All versions. When JEI is installed, construction of the vanilla search trees for creative searching is
        disabled, and searching is instead done using JEI's search implementation. This saves several seconds during
        world loading, and probably also saves some RAM as well (although I have not measured). Only enable this
        manually if a supported recipe viewer is installed; without one, creative search will return no results.
        """)
package org.embeddedt.modernfix.common.mixin.perf.blast_search_trees;

import org.embeddedt.modernfix.annotation.ModOption;
