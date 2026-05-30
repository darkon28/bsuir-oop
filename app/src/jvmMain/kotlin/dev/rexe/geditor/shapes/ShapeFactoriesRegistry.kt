package dev.rexe.geditor.shapes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.shapes.factories.*
import dev.rexe.geditor.shapes.tools.ShapesMapTools
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

@Suppress("unused")
class ShapeFactoriesRegistry {
    private val models: TreeMap<String, GEditorShapeModel> by mutableStateOf(TreeMap<String, GEditorShapeModel>())
    private val nonStandardModels: MutableList<GEditorShapeModel> = mutableStateListOf<GEditorShapeModel>()

    init {
        models.putAll(
            mapOf(
                Pair<String, GEditorShapeModel>("Circle", CircleFactory()),
                Pair<String, GEditorShapeModel>("Ellipse", EllipseFactory()),
                Pair<String, GEditorShapeModel>("Line", LineFactory()),
                Pair<String, GEditorShapeModel>("Rectangle", RectangleFactory()),
                Pair<String, GEditorShapeModel>("Square", SquareFactory()),
                Pair<String, GEditorShapeModel>("Triangle", TriangleFactory()),
                Pair<String, GEditorShapeModel>("Something", CustomShapeFactory(
                    "Something",
                    listOf<GEditorShapePoint>(
                        GEditorShapePoint(1.0, 1.0),
                        GEditorShapePoint(-1.0, 1.0),
                        GEditorShapePoint(-0.66, -1.0),
                        GEditorShapePoint(0.66, -1.0),
                    )
                )),
            )
        )

        nonStandardModels.add(models.getValue("Something"))
    }

    fun addModel(name: String, model: GEditorShapeModel) {
        models[name] = model

        if (model is CustomShapeFactory)
            nonStandardModels.add(model)
    }
    fun clear() {
        models.clear()
        nonStandardModels.clear()
    }

    fun getNames(): Set<String> = models.keys
    fun getNonStandardModels(): List<GEditorShapeModel> = nonStandardModels
    fun getModel(name: String): GEditorShapeModel? = models[name]

    fun parseModel(name: String, className: String, data: Map<String, Any>) {
        val qualifiedName = "${GEditorShapeModel::class.qualifiedName!!.removeSuffix(GEditorShapeModel::class.simpleName!!)}${className}Factory"
        var klass: KClass<*>
        try {
            klass = Class.forName(qualifiedName).kotlin
        } catch (e: ClassNotFoundException) {
            println("Class not found: $qualifiedName")
            return
        }

        val shapeFactory: GEditorShapeModel = if (klass.simpleName == CustomShapeFactory::class.simpleName) {
            val points = arrayListOf<GEditorShapePoint>()
            ShapesMapTools.parsePointsList(points, data["points"] as? ArrayList<Map<String, Any>> ?: arrayListOf())

            klass.primaryConstructor!!.call(
                name,
                points,
            ) as GEditorShapeModel
        } else {
            klass.primaryConstructor!!.call() as GEditorShapeModel
        }

        addModel(name, shapeFactory)
    }
}