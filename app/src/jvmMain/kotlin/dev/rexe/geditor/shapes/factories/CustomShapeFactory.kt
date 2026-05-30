package dev.rexe.geditor.shapes.factories

import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.objects.CustomShape
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class CustomShapeFactory(
    private val name: String,
    pointsList: List<GEditorShapePoint>
) : GEditorShapeModel(name, "CustomShape") {
    private val points = pointsList.toMutableList()

    override fun createShape(
        hotspot: GEditorShapePoint,
        coldspot: GEditorShapePoint,
        color: GEditorColor
    ): GEditorShape {
        val shapePoints = arrayListOf<GEditorShapePoint>()

        if (!points.isEmpty()) {
            val xCoef = (hotspot.x - coldspot.x) / points[0].x
            val yCoef = (hotspot.y - coldspot.y) / points[0].y

            points.forEach {
                shapePoints.add(GEditorShapePoint(hotspot.x + (it.x * xCoef), hotspot.y - (it.y * yCoef)))
            }
        }

        return CustomShape(
            this,
            shapePoints,
            color
        )
    }

    override fun serialize(): Map<String, Any> {
        val data: HashMap<String, Any> = hashMapOf()
        data["points"] = ShapesMapTools.packPointsList(points)

        return data
    }

    override fun deserializeShape(data: Map<String, Any>): GEditorShape {
        val points = arrayListOf<GEditorShapePoint>()
        ShapesMapTools.parsePointsList(points, data["points"] as? ArrayList<Map<String, Any>> ?: arrayListOf())
        val color: GEditorColor = ShapesMapTools.parseColorStruct(data["color"] as? Map<String, Any> ?: emptyMap())

        return CustomShape(
            this,
            points,
            color
        )
    }

    fun getPoints(): List<GEditorShapePoint> = points
}