package dev.rexe.geditor.plugins.editor.shape

import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel

abstract class GEditorShape(private val model: GEditorShapeModel, private var color: GEditorColor) {
    abstract fun draw(scope: DrawScope)

    abstract fun serialize(): Map<String, Any>

    fun changeColor(color: GEditorColor) {
        this.color = color
    }

    fun getColor(): GEditorColor = this.color
    fun getModel(): GEditorShapeModel = this.model
}