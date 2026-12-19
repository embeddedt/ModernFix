@ModOption(
    defaultEnabled = false,
    description = """
        If enabled, and a compatible version of Spark is installed, the time from opening or joining a world until
        you are in-game will be profiled. The game log will contain a link to the results, or instructions if
        profiling needs to be allowed first.
        """)
package org.embeddedt.modernfix.common.mixin.feature.spark_profile_world_join;

import org.embeddedt.modernfix.annotation.ModOption;
