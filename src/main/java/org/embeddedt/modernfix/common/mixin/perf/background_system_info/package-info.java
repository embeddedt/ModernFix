@ModOption(
    description = """
        Speeds up game and server startup by collecting hardware information for crash reports in the background,
        and only once. On some systems this saves a second or more. If startup hangs or crash reports are missing
        hardware details, try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.perf.background_system_info;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
