package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Ellipse
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class EllipseFactory() : GEditorShapeModel("Ellipse") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val a = coldspot.x - hotspot.x
        val b = coldspot.y - hotspot.y

        return Ellipse(
            this,
            hotspot, GEditorShapePoint(a, b),
            color
        )
    }

    override fun serialize(): Map<String, Any> {
        return emptyMap()
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val x: Double = data["x"] as? Double ?: 0.0
        val y: Double = data["y"] as? Double ?: 0.0
        val a: Double = data["a"] as? Double ?: 0.0
        val b: Double = data["b"] as? Double ?: 0.0
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Ellipse(
            this,
            GEditorShapePoint(x, y),
            GEditorShapePoint(a, b),
            color
        )
    }
}