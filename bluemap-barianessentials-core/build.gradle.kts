plugins {
    id("java-library")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    compileOnly("com.github.BlueMap-Minecraft:BlueMapAPI:${property("bluemap_api_version")}")
    compileOnly("org.slf4j:slf4j-api:2.0.7")
    compileOnly("com.google.code.gson:gson:2.10.1")
}

tasks.jar {
    archiveBaseName.set("bluemap-barianessentials-core")
}
