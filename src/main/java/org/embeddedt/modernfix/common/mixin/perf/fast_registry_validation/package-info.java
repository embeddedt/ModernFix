@ModOption(
    description = """
        All versions. Forge needlessly looks up a method via reflection every single time a registry is validated.
        This patch simply caches the returned value since it will be the same every time.
        """)
package org.embeddedt.modernfix.common.mixin.perf.fast_registry_validation;

import org.embeddedt.modernfix.annotation.ModOption;
