plugins {
    base
}

allprojects {
    group = property("mod_group") as String
    version = property("mod_version") as String

    repositories {
        mavenCentral()
        maven("https://repo.bluecolored.de/releases")
        maven("https://jitpack.io")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.minecraftforge.net/")
    }
}

subprojects {
    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }
}
