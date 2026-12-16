pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}

rootProject.name = "chunky"

sequenceOf(
    "nbt",
    "common",
    "paperlib",
    "bukkit",
    "paper",
    "sponge"
).forEach {
    include("${rootProject.name}-$it")
    project(":${rootProject.name}-$it").projectDir = file(it)
}
