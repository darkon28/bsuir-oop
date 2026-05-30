package dev.rexe.geditor.shapes.tools

import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import java.io.File

@Deprecated("Replaced with GepProcesser class", level = DeprecationLevel.HIDDEN)
object ShapeFilerTool {

    @Deprecated("Replaced with GepProcesser class", level = DeprecationLevel.HIDDEN)
    fun saveProject(registry: ShapeFactoriesRegistry, shapes: List<GEditorShape>, file: File) {}

    @Deprecated("Replaced with GepProcesser class", level = DeprecationLevel.HIDDEN)
    fun openProject(registry: ShapeFactoriesRegistry, shapes: MutableList<GEditorShape>, file: File) {}
}