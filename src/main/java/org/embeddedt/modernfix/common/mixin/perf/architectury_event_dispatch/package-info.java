@ModOption(
    description = """
        Makes events from mods built on Architectury much cheaper to run, which can noticeably reduce lag in packs
        where such mods react to every mob every tick. If a mod that depends on Architectury stops reacting to
        things it normally handles, try disabling this option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.perf.architectury_event_dispatch;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
