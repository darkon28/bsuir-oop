package dev.rexe.geditor.plugins.metadata

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class GEditorPluginMetadata(
    val name: String,
    val description: String = "",
    val version: String,
    val versionCode: Int,
    val usedAPIVersion: Int = 1,

    val requiredPermissions: Array<String> = [],
)
