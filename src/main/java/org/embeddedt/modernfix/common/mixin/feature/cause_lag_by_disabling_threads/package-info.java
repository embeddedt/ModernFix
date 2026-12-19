@ModOption(
    defaultEnabled = false,
    description = """
        Disables the game's use of worker threads for the server and for chunk rendering. **This will make
        performance worse on almost all hardware**, and should only be enabled on a client, when you know exactly
        what you are doing, and probably only on hardware with very few (2 or less) physical CPU cores. In those
        rare cases, it can reduce lag spikes since there is less contention over the limited cores.
        """)
package org.embeddedt.modernfix.common.mixin.feature.cause_lag_by_disabling_threads;

import org.embeddedt.modernfix.annotation.ModOption;
