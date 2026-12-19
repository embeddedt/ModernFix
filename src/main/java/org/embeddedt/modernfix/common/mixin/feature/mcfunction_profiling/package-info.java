@ModOption(
    description = """
        Measures how long each data pack function that runs every tick takes. Server operators can run /modernfix
        mcfunctions to see which functions took the most time in the last tick, which helps find data packs that
        cause lag.
        """)
package org.embeddedt.modernfix.common.mixin.feature.mcfunction_profiling;

import org.embeddedt.modernfix.annotation.ModOption;
