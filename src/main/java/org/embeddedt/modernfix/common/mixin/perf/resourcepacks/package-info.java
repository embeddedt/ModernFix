@ModOption(
    description = """
        All versions. **A key optimization.** Launches on modern versions are heavily bottlenecked by filesystem
        access. Many requests are frequently made to resource packs to list resources or check if a given resource
        exists, and each of these result in a very slow file API call.

        ModernFix completely eliminates most of the bottleneck here by simply caching a listing of all resources
        that exist within mod-provided and vanilla resourcepacks. The cache is rebuilt on resource reload (except
        for the vanilla resources, since they should never change while the game is running).

        There are no known compatibility issues with this patch except for OptiFine (its CTM resources do not load
        correctly). However I do not recommend using OptiFine in any scenario, as it adds several minutes to launch
        time by itself and is not tested with ModernFix at all.
        """)
package org.embeddedt.modernfix.common.mixin.perf.resourcepacks;

import org.embeddedt.modernfix.annotation.ModOption;
