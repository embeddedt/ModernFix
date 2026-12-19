@ModOption(
    description = """
        Fixes mobs (especially modded ones with unusual sizes) standing still after spawning until pushed, or
        spinning in place while trying to walk somewhere. If mob movement seems wrong with this enabled, try
        disabling it.
        """)
@RequiresFeatureLevel(FeatureLevel.BETA)
package org.embeddedt.modernfix.common.mixin.bugfix.forge_path_node_offset;

import org.embeddedt.modernfix.annotation.FeatureLevel;
import org.embeddedt.modernfix.annotation.ModOption;
import org.embeddedt.modernfix.annotation.RequiresFeatureLevel;
