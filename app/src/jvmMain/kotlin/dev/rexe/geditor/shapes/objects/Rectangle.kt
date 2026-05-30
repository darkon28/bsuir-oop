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

class Rectangle(
    model: GEditorShapeModel,
    private val topLeft: GEditorShapePoint,
    private val width: Double, private val height: Double,
    color: GEditorColor,
) : GEditorShape(model, color) {
    override fun draw(scope: DrawScope) {
        scope.drawRect(
            topLeft = Offset(topLeft.x.toFloat(), topLeft.y.toFloat()),
            size = Size(width.toFloat(), height.toFloat()),
            color = ColorUIHelper.convert(super.getColor()),
        )
    }

    override fun serialize(): Map<String, Any> {
        val map = HashMap<String, Any>()
        map["x"] = topLeft.x
        map["y"] = topLeft.y
        map["width"] = width
        map["height"] = height
        map["color"] = ShapesMapTools.packColorStruct(getColor())

        return map
    }
}