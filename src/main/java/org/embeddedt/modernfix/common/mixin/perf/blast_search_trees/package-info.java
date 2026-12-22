@ModOption(
    description = """
        Speeds up world loading by letting an installed recipe viewer (such as JEI) handle creative inventory
        searching, instead of the game building its own search index. Does nothing if no supported recipe viewer is
        installed. If creative search behaves oddly or returns wrong results, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.blast_search_trees;

import org.embeddedt.modernfix.annotation.ModOption;
