plugins {
    id("java-library")
    id("net.neoforged.moddev") version "2.0.123"
}

val mcVersion = rootProject.property("minecraft_1_21_version") as String
val neoVersion = rootProject.property("neoforge_version") as String
val bluemapVersion = rootProject.property("bluemap_api_version") as String
val modId = rootProject.property("mod_id") as String
val modName = rootProject.property("mod_name") as String
val modAuthor = rootProject.property("mod_author") as String
val modLicense = rootProject.property("mod_license") as String

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

neoForge {
    version = neoVersion
}

dependencies {
    implementation(project(":bluemap-barianessentials-core"))
    compileOnly("com.github.BlueMap-Minecraft:BlueMapAPI:$bluemapVersion")
    compileOnly(files("${rootDir}/libs/essentialsforge-1.0.0.jar"))
}

tasks {
    processResources {
        filesMatching("META-INF/neoforge.mods.toml") {
            expand(
                "version" to project.version,
                "mod_id" to modId,
                "mod_name" to modName,
                "mod_author" to modAuthor,
                "mod_license" to modLicense
            )
        }
    }

    jar {
        archiveClassifier.set("")
        archiveFileName.set("BlueMap-barian-essentials-neoforge-${mcVersion}-${project.version}.jar")
        from(project(":bluemap-barianessentials-core").sourceSets.main.get().output)
    }
}
