repositories {
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly(libs.spigot.api)
    compileOnly(libs.worldborder) {
        isTransitive = false
    }
    implementation(project(":chunky-common"))
    implementation(project(":chunky-paperlib"))
}

tasks {
    shadowJar {
        minimize {
            exclude(project(":chunky-common"))
            exclude(project(":chunky-paperlib"))
        }
        manifest {
            attributes("paperweight-mappings-namespace" to "mojang")
        }
        archiveFileName.set("${project.property("artifactName")}-Bukkit-${project.version}.jar")
    }
}
