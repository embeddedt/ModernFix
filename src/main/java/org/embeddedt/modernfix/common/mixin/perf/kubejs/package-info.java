@ModOption(
    description = """
        Reduces memory usage when KubeJS recipe scripts are installed by letting go of recipe data once it is no
        longer needed. If KubeJS recipe scripts misbehave after startup, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.kubejs;

import org.embeddedt.modernfix.annotation.ModOption;
