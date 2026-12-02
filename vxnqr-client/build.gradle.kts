// Forge 1.8.9 mod built with Essential's architectury-loom (works on modern Gradle + JDK 17, outputs Java 8 bytecode).
plugins {
    java
    id("gg.essential.loom") version "0.10.0.+"
    id("dev.architectury.architectury-pack200") version "0.1.3"
}

group = "client"
version = "1.0"

base {
    archivesName.set("ArcticClient")
}

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/maven/")
}

loom {
    forge {
        pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
    }
}

dependencies {
    minecraft("com.mojang:minecraft:1.8.9")
    mappings("de.oceanlabs.mcp:mcp_stable:22-1.8.9")
    forge("net.minecraftforge:forge:1.8.9-11.15.1.2318-1.8.9")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(8)
}
