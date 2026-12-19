@ModOption(
    description = """
        Reduces memory usage in modpacks with many recipes by sharing identical recipe ingredients instead of
        storing a separate copy for every recipe. If recipes start asking for the wrong items or amounts, try
        disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.ingredient_item_deduplication;

import org.embeddedt.modernfix.annotation.ModOption;
