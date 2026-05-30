import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
}

kotlin {
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation("tech.annexflow.compose:constraintlayout-compose-multiplatform:0.6.1")
            implementation("io.github.vinceglb:filekit-core:0.14.1")
            implementation("io.github.vinceglb:filekit-dialogs:0.14.1")
            implementation("io.github.vinceglb:filekit-dialogs-compose:0.14.1")
            implementation("io.github.vinceglb:filekit-coil:0.14.1")
            // TODO: implementation("net.bytebuddy:byte-buddy:1.14.12")
            implementation(project(":plugins-api"))
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(kotlin("reflect"))
        }
    }

    jvmToolchain(25)
}


compose.desktop {
    application {
        mainClass = "dev.rexe.geditor.MainKt"

        nativeDistributions {
            targetFormats(
                TargetFormat.Dmg, TargetFormat.Pkg,                         // MacOS
                TargetFormat.Msi, TargetFormat.Exe,                         // Windows
                TargetFormat.Deb, TargetFormat.Rpm,//TargetFormat.AppImage, // Linux
            )
            packageName = "GEditor"
            packageVersion = "1.0.0"

            macOS {
                bundleID = "dev.rexe.geditor"
                infoPlist {
                    extraKeysRawXml = """
                        <key>NSRequiresAquaSystemAppearance</key>
                        <false/>
                    """.trimIndent()
                }
            }
        }
    }
}
