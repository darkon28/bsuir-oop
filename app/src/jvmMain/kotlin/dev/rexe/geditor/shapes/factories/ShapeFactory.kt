package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel

@Deprecated("Replaced with GEditorShapeModel class!", level = DeprecationLevel.HIDDEN)
abstract class ShapeFactory(private val name: String, private val className: String = name) : GEditorShapeModel(name, className) {}