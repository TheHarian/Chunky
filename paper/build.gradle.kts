repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    compileOnly(libs.paper.api)
    compileOnly(libs.worldborder) {
        isTransitive = false
    }
    implementation(project(":chunky-common"))
}

tasks {
    shadowJar {
        minimize {
            exclude(project(":chunky-common"))
        }
        manifest {
            attributes("paperweight-mappings-namespace" to "mojang")
        }
        archiveFileName.set("${project.property("artifactName")}-Paper-${project.version}.jar")
    }
}
