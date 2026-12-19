import os
import re

def is_disabled(path):
    """Whether Stonecutter has disabled this file for the active version."""
    with open(path) as f:
        return "stonecutter-disabled" in f.readline()

# Mixins are autodiscovered from any "mixin" package under the mod's root
# package, so scan for directories named "mixin" instead of hardcoding
# subproject paths (which change whenever the source layout is reorganized).
def walk_mixin_tree(base_path, all_mixin_options):
    for root, dirs, files in os.walk(base_path):
        for file in files:
            if file.endswith(".java") and not is_disabled(os.path.join(root, file)):
                mixin_name = root.replace(base_path, "").replace(os.path.sep, ".")
                if mixin_name.startswith("."):
                    mixin_name = mixin_name[1:]
                else:
                    # the mixin package itself contains no option; only subpackages do
                    continue
                all_mixin_options.add("mixin." + mixin_name)

def get_valid_mixin_options():
    all_mixin_options = set()
    # gather all mixins in mixin folders
    for root, dirs, files in os.walk("src/main/java/org/embeddedt/modernfix"):
        if "mixin" in dirs:
            walk_mixin_tree(os.path.join(root, "mixin"), all_mixin_options)
    # gather any mixin strings referenced in ModernFixEarlyConfig
    with open('src/main/java/org/embeddedt/modernfix/core/config/ModernFixEarlyConfig.java') as config_java:
        for line in config_java:
            # Stonecutter comments out lines for other versions
            if line.lstrip().startswith("//"):
                continue
            for option in re.findall(r"\.put[A-Za-z_]*\(.*\"(mixin(?:\.[A-Za-z0-9_.]+)+)\"", line):
                all_mixin_options.add(option)
    return all_mixin_options
