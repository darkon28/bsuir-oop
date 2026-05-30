package dev.rexe.geditor.plugin

import dev.rexe.geditor.plugins.GEditorSetting
import dev.rexe.geditor.plugins.app.services.GEditorFileProcesser
import dev.rexe.geditor.plugins.project.GEditorProject
import dev.rexe.geditor.plugins.project.GEditorProjectShapeModel
import dev.rexe.geditor.plugins.project.GEditorProjectShapeObject
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue
import java.io.File
import java.security.MessageDigest
import kotlin.collections.set

object JEditorPluginJsonProcesser : GEditorFileProcesser {
    override val type: Int
        get() = GEditorFileProcesser.Type.FILE_PROCESSER_CAN_OPEN_PROJECTS or
                GEditorFileProcesser.Type.FILE_PROCESSER_CAN_SAVE_PROJECTS

    private val mapper = jacksonObjectMapper()

    override fun openProject(file: File): GEditorProject? {
        var parsedMap: LinkedHashMap<String, Any> = linkedMapOf()
        file.reader(Charsets.UTF_8).use { reader ->
            parsedMap = mapper.readValue(reader.readAllAsString())
        }

        if (!parsedMap.containsKey("header"))
            return null

        val header = parsedMap["header"] as Map<String, Any>
        val checksum = header["checksum"] as? String ?: ""
        if (checksum != "") {
            (parsedMap["header"] as LinkedHashMap<String, Any>).remove("checksum")
            val calculated = this.hash(parsedMap.toString())
            if (checksum != calculated)
                return null
        }

        val models = arrayListOf<GEditorProjectShapeModel>()
        val modelsAsSaved: List<Map<String, Any>> = parsedMap["models"] as List<Map<String, Any>>
        modelsAsSaved.forEach { model ->
            models.add(GEditorProjectShapeModel(
                model["name"] as String,
                model["className"] as String,
                model["data"] as Map<String, Any>
            ))
        }

        val shapes = arrayListOf<GEditorProjectShapeObject>()
        val shapesAsSaved: List<Map<String, Any>> = parsedMap["shapes"] as List<Map<String, Any>>
        shapesAsSaved.forEach { model ->
            shapes.add(GEditorProjectShapeObject(
                model["modelName"] as String,
                model["data"] as Map<String, Any>
            ))
        }

        return GEditorProject(models, shapes)
    }

    override fun saveProject(file: File, project: GEditorProject) {
        val header = linkedMapOf<String, Any>()

        val preparedModelsList = mutableListOf<Map<String, Any>>()
        project.models.forEach { model ->
            preparedModelsList.add(mapOf(
                Pair("name", model.name),
                Pair("className", model.className),
                Pair("data", model.data),
            ))
        }

        val preparedShapesList = mutableListOf<Map<String, Any>>()
        project.shapes.forEach { shape ->
            preparedShapesList.add(mapOf(
                Pair("modelName", shape.modelName),
                Pair("data", shape.data)
            ))
        }

        var saveable = mapOf<String, Any>(
            Pair("header", header),

            Pair("models", preparedModelsList),
            Pair("shapes", preparedShapesList)
        )
        if (JEditorPlugin.settings[0].value as Boolean)
            header["checksum"] = this.hash(saveable.toString())

        val jsonString = mapper.writeValueAsString(saveable)
        file.printWriter(Charsets.UTF_8).use { writer ->
            writer.println(jsonString)
            writer.flush()
        }
    }

    private fun hash(data: String): String {
        val bytes = data.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("", { str, it -> str + "%02x".format(it) })
    }
}