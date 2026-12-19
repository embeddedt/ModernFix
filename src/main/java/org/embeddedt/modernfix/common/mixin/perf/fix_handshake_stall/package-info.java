@ModOption(
    description = """
        Speeds up joining worlds and servers in large modpacks. Forge normally sends its connection setup data very
        slowly, which can leave you on the loading screen for several seconds while the game does almost nothing.
        """)
package org.embeddedt.modernfix.common.mixin.perf.fix_handshake_stall;

import org.embeddedt.modernfix.annotation.ModOption;
