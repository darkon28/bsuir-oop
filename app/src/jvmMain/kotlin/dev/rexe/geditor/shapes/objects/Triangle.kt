package dev.rexe.geditor.shapes.objects

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.rexe.geditor.helpers.ColorUIHelper
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class Triangle(
    model: GEditorShapeModel,
    private val p1: GEditorShapePoint,
    private val p2: GEditorShapePoint,
    private val p3: GEditorShapePoint,
    color: GEditorColor,
) : GEditorShape(model, color)  {
    override fun draw(scope: DrawScope) {
        val path = Path().apply {
            moveTo(p1.x.toFloat(), p1.y.toFloat())
            lineTo(p2.x.toFloat(), p2.y.toFloat())
            lineTo(p3.x.toFloat(), p3.y.toFloat())
            close()
        }
        scope.drawPath(path = path, color = ColorUIHelper.convert(super.getColor()))
    }

    override fun serialize(): Map<String, Any> {
        val map = HashMap<String, Any>()
        map["p1"] = ShapesMapTools.packPointStruct(p1)
        map["p2"] = ShapesMapTools.packPointStruct(p2)
        map["p3"] = ShapesMapTools.packPointStruct(p3)
        map["color"] = ShapesMapTools.packColorStruct(getColor())

        return map
    }
}