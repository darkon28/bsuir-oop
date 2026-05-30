package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Line
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class LineFactory() : GEditorShapeModel("Line") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        return Line(
            this,
            hotspot,
            coldspot,
            color
        )
    }

    override fun serialize(): Map<String, Any> {
        return emptyMap()
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val beginX: Double = data["beginX"] as? Double ?: 0.0
        val beginY: Double = data["beginY"] as? Double ?: 0.0
        val endX: Double = data["endX"] as? Double ?: 0.0
        val endY: Double = data["endY"] as? Double ?: 0.0
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Line(
            this,
            GEditorShapePoint(beginX, beginY),
            GEditorShapePoint(endX, endY),
            color
        )
    }
}