plugins {
    kotlin("jvm")
}

group = "dev.rexe.geditor.plugins"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
}

dependencies {
    compileOnly(libs.compose.ui)

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}