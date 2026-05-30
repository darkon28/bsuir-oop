package dev.rexe.geditor.shapes.objects

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.rexe.geditor.helpers.ColorUIHelper
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class CustomShape(
    model: GEditorShapeModel,
    private val points: List<GEditorShapePoint>,
    color: GEditorColor,
) : GEditorShape(model, color) {
    override fun draw(scope: DrawScope) {
        val path = Path().apply {
            moveTo(points[0].x.toFloat(), points[0].y.toFloat())
            for (i in 1 until points.size) {
                lineTo(points[i].x.toFloat(), points[i].y.toFloat())
            }
            close()
        }
        scope.drawPath(path = path, color = ColorUIHelper.convert(super.getColor()))
    }

    override fun serialize(): Map<String, Any> {
        val map = HashMap<String, Any>()
        map["points"] = ShapesMapTools.packPointsList(points)
        map["color"] = ShapesMapTools.packColorStruct(getColor())

        return map
    }
}