package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Square
import dev.rexe.geditor.shapes.tools.ShapesMapTools
import kotlin.math.abs

class SquareFactory() : GEditorShapeModel("Square") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val rawWidth = coldspot.x - hotspot.x
        val width = abs(rawWidth)
        val rawHeight = coldspot.y - hotspot.y
        val height = abs(rawHeight)
        val squareWidth = minOf(width, height)
        val propX = if (rawWidth >= 0) hotspot.x else hotspot.x - squareWidth
        val propY = if (rawHeight >= 0) hotspot.y else hotspot.y - squareWidth

        return Square(
            this,
            GEditorShapePoint(propX, propY),
            squareWidth,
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
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Square(
            this,
            GEditorShapePoint(x, y),
            width,
            color
        )
    }
}