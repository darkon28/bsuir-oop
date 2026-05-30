package dev.rexe.geditor.helpers

import androidx.compose.ui.graphics.Color
import dev.rexe.geditor.plugins.editor.GEditorColor

object ColorUIHelper {
    fun convert(color: GEditorColor): Color {
        return Color(color.red.toFloat(), color.green.toFloat(), color.blue.toFloat(), color.alpha.toFloat())
    }
}