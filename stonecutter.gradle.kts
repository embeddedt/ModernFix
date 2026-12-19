import dev.kikugie.stonecutter.controller.flag.StonecutterFlag

stonecutter {
    flags[StonecutterFlag.GENERATE_MANIFEST] = false
}

// mods.toml files use the same #-comment syntax as access transformers.
stonecutter handlers {
    inherit("cfg", "toml")
}

stonecutter active "1.20.1"
