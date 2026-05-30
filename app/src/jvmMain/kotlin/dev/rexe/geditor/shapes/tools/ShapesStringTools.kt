package dev.rexe.geditor.shapes.tools

import androidx.compose.ui.graphics.Color
import dev.rexe.geditor.plugins.editor.GEditorShapePoint

@Deprecated("Do not use this tools class", level = DeprecationLevel.HIDDEN)
object ShapesStringTools {
    fun packColorStruct(color: Color): String {
        return buildString {
            append("(r=")
            append(color.red)
            append("|g=")
            append(color.green)
            append("|b=")
            append(color.blue)
            append("|a=")
            append(color.alpha)
            append(")")
        }
    }

    fun packPointsList(points: List<GEditorShapePoint>): String {
        return buildString {
            append("[")
            points.forEach { point ->
                append(packPointStruct(point))
                append(";")
            }
            append("]")
        }
    }

    fun packPointStruct(point: GEditorShapePoint): String {
        return buildString {
            append("(x=")
            append(point.x)
            append("|y=")
            append(point.y)
            append(")")
        }
    }

    fun parseColorStruct(data: String): Color {
        val params = data.removePrefix("(").removeSuffix(")").split("|")
        var r = 0.0
        var g = 0.0
        var b = 0.0
        var a = 0.0
        params.forEach { param ->
            val pair = param.split("=")
            when (pair[0]) {
                "r" -> r = pair[1].toDouble()
                "g" -> g = pair[1].toDouble()
                "b" -> b = pair[1].toDouble()
                "a" -> a = pair[1].toDouble()
            }
        }

        return Color(r.toFloat(), g.toFloat(), b.toFloat(), a.toFloat())
    }

    @Deprecated("Do not use this implementation of ShapesStringTools#parsePointsList()!" +
            " This method isn't compliant with all of required 'universal' standarts.",
            replaceWith = ReplaceWith("parsePointsList(data)"),
            level = DeprecationLevel.WARNING)
    fun parsePointsList(points: ArrayList<GEditorShapePoint>, data: String) {
        points.clear()
        val maps = parsePointsList(data)
        maps.forEach {
            points.add(ShapesMapTools.parsePointStruct(it))
        }
    }

    fun parsePointsList(data: String): ArrayList<Map<String, Any>> {
        val points = arrayListOf<Map<String, Any>>()

        val elements = data.removePrefix("[").removeSuffix("]").split(";")
        elements.forEach { element ->
            if (element.isNotEmpty())
                points.add(parsePointStructAsMap(element))
        }

        return points
    }

    fun parsePointStruct(data: String): GEditorShapePoint {
        val params = data.removePrefix("(").removeSuffix(")").split("|")
        var x = 0.0
        var y = 0.0
        params.forEach { param ->
            val pair = param.split("=")
            when (pair[0]) {
                "x" -> x = pair[1].toDouble()
                "y" -> y = pair[1].toDouble()
            }
        }

        return GEditorShapePoint(x, y)
    }

    private fun parsePointStructAsMap(data: String): Map<String, Any> {
        val shapePoint = parsePointStruct(data)

        return mapOf(
            Pair("x", shapePoint.x),
            Pair("y", shapePoint.y),
        )
    }
}