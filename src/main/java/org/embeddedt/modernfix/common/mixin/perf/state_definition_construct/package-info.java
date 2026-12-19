@ModOption(
    description = """
        All versions. Enabled only if FerriteCore is installed. Takes advantage of FerriteCore's handling of
        blockstates to speed up their creation. This can help speed up launch with mods that add lots of
        blockstates, such as furniture mods.
        """)
package org.embeddedt.modernfix.common.mixin.perf.state_definition_construct;

import org.embeddedt.modernfix.annotation.ModOption;
