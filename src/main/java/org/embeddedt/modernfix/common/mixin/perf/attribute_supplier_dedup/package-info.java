@ModOption(
    description = """
        Reduces memory usage by sharing the default stats (health, speed and so on) of mobs that have identical
        values, instead of storing a separate copy for each type of mob.
        """)
package org.embeddedt.modernfix.common.mixin.perf.attribute_supplier_dedup;

import org.embeddedt.modernfix.annotation.ModOption;
