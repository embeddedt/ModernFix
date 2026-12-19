@ModOption(
    description = """
        Uses a couple injections to measure world load time, datapack reload time, resource reload time, bootstrap
        time, and adds the necessary hooks to enable vanilla's unused profiler logic for resource reloading if so
        configured.
        """)
package org.embeddedt.modernfix.common.mixin.feature.measure_time;

import org.embeddedt.modernfix.annotation.ModOption;
