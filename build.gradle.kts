plugins {
    id("java")
    id("maven-publish")
    id("com.gradleup.shadow") version("9.2.2")
}

group = "com.artillexstudios.axvanish"
version = "1.0.0"

allprojects {
    repositories {
        mavenCentral()

        maven("https://jitpack.io/")
        maven("https://repo.artillex-studios.com/releases/")
        maven("https://repo.codemc.org/repository/maven-public/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://maven.canvasmc.io/releases")
        maven("https://libraries.minecraft.net/") // com.mojang transitives of canvas-api (brigadier)
        maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
        maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":api"))
}

subprojects {
    apply {
        plugin("java")
        plugin("maven-publish")
        plugin("com.gradleup.shadow")
    }

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    dependencies {
        implementation("com.artillexstudios.axapi:axapi:2.2.4:all")
        compileOnly("com.github.ben-manes.caffeine:caffeine:3.2.3")
        compileOnly("io.canvasmc.canvas:canvas-api:26.1.2.build.+")
        implementation("org.incendo:cloud-paper:2.0.1")
        compileOnly("net.kyori:adventure-platform-bukkit:4.4.1")
        compileOnly("org.apache.commons:commons-lang3:3.20.0")
        compileOnly("commons-io:commons-io:2.21.0")
        compileOnly("it.unimi.dsi:fastutil:8.5.18")
        compileOnly("me.clip:placeholderapi:2.11.7")
        implementation("com.h2database:h2:2.4.240")
        implementation("com.zaxxer:HikariCP:7.0.2")
        compileOnly("org.slf4j:slf4j-api:2.0.17")
        implementation("org.jooq:jooq:3.20.10")
        compileOnly("jakarta.xml.bind:jakarta.xml.bind-api:4.0.4")
    }
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    // Only the shadow (fat) jar is the deployable artifact.
    jar {
        enabled = false
    }

    shadowJar {
        relocate("com.artillexstudios.axapi", "com.artillexstudios.axvanish.libs.axapi")
        relocate("org.incendo.cloud", "com.artillexstudios.axvanish.libs.cloud")
        relocate("com.github.benmanes", "com.artillexstudios.axvanish.libs.axapi.libs.caffeine")
        relocate("com.zaxxer", "com.artillexstudios.axvanish.libs.hikaricp")
        relocate("org.jooq", "com.artillexstudios.axvanish.libs.jooq")
        relocate("org.h2", "com.artillexstudios.axvanish.libs.h2")
    }
}
