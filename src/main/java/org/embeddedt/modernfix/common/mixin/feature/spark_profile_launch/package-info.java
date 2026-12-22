@ModOption(
    defaultEnabled = false,
    description = """
        For diagnosing slow startup. If Spark is installed, records a profile of the whole launch up to the main menu.
        Profiling also has to be allowed with -Dmodernfix.allowSparkProfiling=true in the Java arguments (or
        -Dmodernfix.profileSaveToFile=true to save the profile to disk instead of uploading it); otherwise the game
        log explains what to do.
        """)
package org.embeddedt.modernfix.common.mixin.feature.spark_profile_launch;

import org.embeddedt.modernfix.annotation.ModOption;
