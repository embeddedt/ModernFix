//? if forge {
@ModOption(
    description = """
        Keeps the early loading screen responsive while mods register their content, and shows which mod is
        currently registering. Without it, the window can freeze or be reported as "Not Responding" during this step
        in large modpacks. If a mod crashes during startup while registering its blocks or items, try disabling this
        option.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
//?} else {
/*@ModOption(
    description = """
        Shows which mod is currently registering its content on the early loading screen, with a progress bar for
        each registry. If a mod crashes during startup while registering its blocks or items, try disabling this
        option.
        """)
*///?}
package org.embeddedt.modernfix.common.mixin.feature.registry_event_progress;

import org.embeddedt.modernfix.annotation.ModOption;
//? if forge {
import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
//?}
