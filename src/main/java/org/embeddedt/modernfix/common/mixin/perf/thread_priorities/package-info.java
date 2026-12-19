@ModOption(
    disabledWithMods = {"smoothboot", "threadtweak"},
    description = """
        All versions. Adjusts the worker and server thread priorities to be lower than the client thread. This helps
        improve FPS stability on machines with few CPU cores, provided that the Java implementation in use respects
        priorities.
        """)
package org.embeddedt.modernfix.common.mixin.perf.thread_priorities;

import org.embeddedt.modernfix.annotation.ModOption;
