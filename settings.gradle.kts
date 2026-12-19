plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version ("1.0.0")
    id("dev.kikugie.stonecutter") version ("0.10.1")
}

include("annotation-processor")
include("annotations")

stonecutter {
    create(rootProject) {
        versions("1.20.1", "1.21.1", "26.1.2")
    }
}

rootProject.name = "modernfix"
