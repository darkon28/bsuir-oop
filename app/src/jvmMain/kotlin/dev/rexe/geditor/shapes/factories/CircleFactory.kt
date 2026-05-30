package dev.rexe.geditor.shapes.factories

import androidx.compose.ui.graphics.Color
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Circle
import dev.rexe.geditor.shapes.tools.ShapesMapTools
import kotlin.math.abs
import kotlin.math.sqrt

class CircleFactory() : GEditorShapeModel("Circle") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val width = abs(hotspot.x - coldspot.x)
        val height = abs(hotspot.y - coldspot.y)
        val radius = sqrt(width * width + height * height)

        return Circle(
            this,
            GEditorShapePoint(hotspot.x, hotspot.y),
            radius,
            color
        )
    }

    override fun serialize(): Map<String, Any> {
        return emptyMap()
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val x: Double = data["x"] as? Double ?: 0.0
        val y: Double = data["y"] as? Double ?: 0.0
        val radius: Double = data["radius"] as? Double ?: 0.0
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Circle(
            this,
            GEditorShapePoint(x, y),
            radius,
            color
        )
    }
}