package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.Triangle
import dev.rexe.geditor.shapes.tools.ShapesMapTools
import kotlin.math.abs

class TriangleFactory() : GEditorShapeModel("Triangle") {
    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val rawWidth = coldspot.x - hotspot.x
        val width = abs(rawWidth)
        val rawHeight = coldspot.y - hotspot.y
        val height = abs(rawHeight)

        return Triangle(
            this,
            GEditorShapePoint(hotspot.x + rawWidth, hotspot.y + rawHeight),
            GEditorShapePoint(hotspot.x - rawWidth, hotspot.y + rawHeight),
            GEditorShapePoint(hotspot.x, hotspot.y - rawHeight),
            color,
        )
    }

    override fun serialize(): Map<String, Any> {
        return emptyMap()
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val p1: GEditorShapePoint = ShapesMapTools.parsePointStruct(data["p1"] as? Map<String, Any> ?: emptyMap())
        val p2: GEditorShapePoint = ShapesMapTools.parsePointStruct(data["p2"] as? Map<String, Any> ?: emptyMap())
        val p3: GEditorShapePoint = ShapesMapTools.parsePointStruct(data["p3"] as? Map<String, Any> ?: emptyMap())
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return Triangle(
            this,
            p1, p2, p3,
            color,
        )
    }
}