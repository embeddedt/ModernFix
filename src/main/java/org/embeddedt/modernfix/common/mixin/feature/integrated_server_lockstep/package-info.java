@ModOption(
    defaultEnabled = false,
    description = """
        Keeps the singleplayer world ticking in step with your game, instead of the two running on separate timers
        that drift apart. This makes falling and fast-moving mobs look less jerky, keeps mobs from visibly trailing
        behind where they really are, and makes the delay before your actions take effect more consistent. If
        singleplayer worlds start running slowly or freezing, try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.feature.integrated_server_lockstep;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
