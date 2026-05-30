package dev.rexe.geditor.shapes.objects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.rexe.geditor.helpers.ColorUIHelper
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class Line(
    model: GEditorShapeModel,
    private val from: GEditorShapePoint,
    private val to: GEditorShapePoint,
    color: GEditorColor,
) : GEditorShape(model, color) {
    override fun draw(scope: DrawScope) {
        scope.drawLine(
            start = Offset(from.x.toFloat(), from.y.toFloat()),
            end = Offset(to.x.toFloat(), to.y.toFloat()),
            color = ColorUIHelper.convert(super.getColor()),
        )
    }

    override fun serialize(): Map<String, Any> {
        val map = HashMap<String, Any>()
        map["beginX"] = from.x
        map["beginY"] = from.y
        map["endX"] = to.x
        map["endY"] = to.y
        map["color"] = ShapesMapTools.packColorStruct(getColor())

        return map
    }
}