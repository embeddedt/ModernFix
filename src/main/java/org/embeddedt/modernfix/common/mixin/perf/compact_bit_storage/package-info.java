@ModOption(
    description = """
        Fixes memory waste caused by some legacy servers (e.g. Hypixel) sending empty chunks as if they contain
        blocks. Reduces memory usage significantly on these servers.
        """)
package org.embeddedt.modernfix.common.mixin.perf.compact_bit_storage;

import org.embeddedt.modernfix.annotation.ModOption;
