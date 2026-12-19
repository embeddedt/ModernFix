@ModOption(
    description = """
        Reduces the memory used by mob and other entity models by sharing identical parts between them. If a mod
        that changes entity models makes other entities look wrong, try disabling this option.
        """)
package org.embeddedt.modernfix.common.mixin.perf.compact_entity_models;

import org.embeddedt.modernfix.annotation.ModOption;
