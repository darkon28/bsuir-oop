package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Rectangle
import dev.rexe.geditor.shapes.tools.ShapesMapTools
import kotlin.math.abs

class RectangleFactory() : GEditorShapeModel("Rectangle") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val x = minOf(hotspot.x, coldspot.x)
        val y = minOf(hotspot.y, coldspot.y)
        val width = abs(hotspot.x - coldspot.x)
        val height = abs(hotspot.y - coldspot.y)

        return Rectangle(
            this,
            GEditorShapePoint(x, y),
            width, height,
            color
        )
    }

    override fun serialize(): Map<String, Any> {
        return emptyMap()
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val x: Double = data["x"] as? Double ?: 0.0
        val y: Double = data["y"] as? Double ?: 0.0
        val width: Double = data["width"] as? Double ?: 0.0
        val height: Double = data["height"] as? Double ?: 0.0
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Rectangle(
            this,
            GEditorShapePoint(x, y),
            width, height,
            color
        )
    }
}