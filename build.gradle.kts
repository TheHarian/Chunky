plugins {
    id("java-library")
    id("maven-publish")
    alias(libs.plugins.shadow)
}

val buildNumber = 120

subprojects {
    plugins.apply("java-library")
    plugins.apply("maven-publish")
    plugins.apply("com.gradleup.shadow")

    group = "${project.property("group")}"
    version = "${project.property("version")}.$buildNumber"

    repositories {
        mavenCentral()
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
        withSourcesJar()
    }

    tasks {
        withType<JavaCompile> {
            options.encoding = "UTF-8"
            options.release = 17
            options.compilerArgs.add("-Xlint:deprecation,removal")
        }
        processResources {
            val properties = mapOf(
                "id" to rootProject.name,
                "name" to project.property("artifactName")!!,
                "version" to project.version,
                "group" to project.group,
                "author" to project.property("author")!!,
                "description" to project.property("description")!!,
                "github" to project.property("github")!!
            )
            inputs.properties(properties)
            filesMatching(
                listOf(
                    "version.properties",
                    "plugin.yml",
                    "paper-plugin.yml",
                    "fabric.mod.json",
                    "META-INF/mods.toml",
                    "META-INF/neoforge.mods.toml"
                )
            ) {
                expand(properties)
            }
        }
        jar {
            archiveClassifier.set("noshade")
        }
        shadowJar {
            archiveClassifier.set("")
            archiveFileName.set("${project.property("artifactName")}-${project.version}.jar")
        }
        build {
            dependsOn(shadowJar)
        }
    }

    publishing {
        repositories {
            if (project.hasProperty("mavenUsername") && project.hasProperty("mavenPassword")) {
                maven {
                    credentials {
                        username = "${project.property("mavenUsername")}"
                        password = "${project.property("mavenPassword")}"
                    }
                    url = uri("https://repo.codemc.io/repository/maven-releases/")
                }
            }
        }
        publications {
            create<MavenPublication>("maven") {
                groupId = "${project.group}"
                artifactId = project.name
                version = "${project.version}"
                from(components["java"])
            }
        }
    }
}
