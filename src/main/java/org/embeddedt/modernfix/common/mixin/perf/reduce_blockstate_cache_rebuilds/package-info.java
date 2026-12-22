@ModOption(
    description = """
        Greatly reduces startup and world loading time in large modpacks by preparing each block's cached data only
        when it is first needed, instead of redoing it for every block several times during loading. If blocks behave
        oddly after loading (wrong collisions, lighting or shapes), try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.reduce_blockstate_cache_rebuilds;

import org.embeddedt.modernfix.annotation.ModOption;
