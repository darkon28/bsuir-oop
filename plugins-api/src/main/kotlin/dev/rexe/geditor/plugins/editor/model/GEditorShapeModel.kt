package dev.rexe.geditor.plugins.editor.model

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.shape.GEditorShape

abstract class GEditorShapeModel(private val name: String, private val className: String = name) {
    abstract fun createShape(hotspot: GEditorShapePoint, coldspot: GEditorShapePoint, color: GEditorColor): GEditorShape

    abstract fun serialize(): Map<String, Any>
    abstract fun deserializeShape(data: Map<String, Any>): GEditorShape

    fun getName(): String = this.name
    fun getClassName(): String = this.className
}