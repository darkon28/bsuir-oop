package dev.rexe.geditor.plugins

data class GEditorSetting(
    val id: String,
    val name: String,
    val description: String,
    val type: Type,

    var value: Any
) {
    enum class Type {
        TEXT,
        BOOLEAN,
    }
}
