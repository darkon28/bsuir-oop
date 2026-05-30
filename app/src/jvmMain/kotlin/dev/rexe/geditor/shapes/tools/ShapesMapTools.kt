package dev.rexe.geditor.shapes.tools

import androidx.compose.ui.graphics.Color
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint

object ShapesMapTools {
    fun packColorStruct(color: GEditorColor): Map<String, Any> {
        return mapOf(
            Pair("r", color.red),
            Pair("g", color.green),
            Pair("b", color.blue),
            Pair("a", color.alpha)
        )
    }

    fun packPointsList(points: List<GEditorShapePoint>): ArrayList<Map<String, Any>> {
        val list = arrayListOf<Map<String, Any>>()
        list.apply {
            points.forEach {
                add(packPointStruct(it))
            }
        }

        return list
    }

    fun packPointStruct(point: GEditorShapePoint): Map<String, Any> {
        return mapOf(
            Pair("x", point.x),
            Pair("y", point.y)
        )
    }

    fun parseColorStruct(data: Map<String, Any>): GEditorColor {
        val r = data["r"] as Double
        val g = data["g"] as Double
        val b = data["b"] as Double
        val a = data["a"] as Double

        return GEditorColor(r, g, b, a)
    }

    fun parsePointsList(points: ArrayList<GEditorShapePoint>, data: ArrayList<Map<String, Any>>) {
        points.clear()

        data.forEach {
            points.add(parsePointStruct(it))
        }
    }

    fun parsePointStruct(data: Map<String, Any>): GEditorShapePoint {
        val x = data["x"] as Double
        val y = data["y"] as Double

        return GEditorShapePoint(x, y)
    }
}