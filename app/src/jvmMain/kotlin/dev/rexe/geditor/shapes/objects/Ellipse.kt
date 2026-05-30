package dev.rexe.geditor.shapes.objects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.rexe.geditor.helpers.ColorUIHelper
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.shapes.tools.ShapesMapTools

class Ellipse(
    model: GEditorShapeModel,
    private val center: GEditorShapePoint,
    val radius: GEditorShapePoint,
    color: GEditorColor,
) : GEditorShape(model, color) {
    override fun draw(scope: DrawScope) {
        scope.drawOval(
            topLeft = Offset(center.x.toFloat(), center.y.toFloat()),
            size = Size(radius.x.toFloat(), radius.y.toFloat()),
            color = ColorUIHelper.convert(super.getColor())
        )
    }

    override fun serialize(): Map<String, Any> {
        val map = HashMap<String, Any>()
        map["x"] = center.x
        map["y"] = center.y
        map["a"] = radius.x
        map["b"] = radius.y
        map["color"] = ShapesMapTools.packColorStruct(getColor())

        return map
    }
}