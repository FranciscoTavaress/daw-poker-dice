plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}
rootProject.name = "PokerDice"
include(":app")
include(":domain")
include(":http")
include(":repo")
include(":service")
include("repo-jdbi")
