@ModOption(
    disabledWithMods = {"isometric-renders", "witherstormmod"},
    description = """
        Attempts to work around mods constructing BufferBuilder objects that leak memory. This can cause the JVM to
        crash with an hs_err_pid file in some rare cases. If you experience this type of crash, try disabling this
        option.
        """)
package org.embeddedt.modernfix.common.mixin.bugfix.buffer_builder_leak;

import org.embeddedt.modernfix.annotation.ModOption;
