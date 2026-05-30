plugins {
    kotlin("jvm")
    id("com.gradleup.shadow") version "9.4.1"
}

group = "dev.rexe.geditor.plugin"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(project(":plugins-api"))
    implementation("tools.jackson.module:jackson-module-kotlin:3.1.3")

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveClassifier.set("")
}