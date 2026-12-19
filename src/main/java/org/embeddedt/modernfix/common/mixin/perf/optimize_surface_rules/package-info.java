@ModOption(
    description = """
        Speeds up world generation by skipping the surface rules (such as grass, sand or snow layers) for biomes
        that do not appear in or around the chunk being generated. Works with TerraBlender. If the ground surface in
        newly generated chunks looks wrong, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.optimize_surface_rules;

import org.embeddedt.modernfix.annotation.ModOption;
