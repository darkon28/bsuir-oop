package dev.rexe.geditor.files.gep

import dev.rexe.geditor.plugins.app.services.GEditorFileProcesser
import dev.rexe.geditor.plugins.project.GEditorProject
import dev.rexe.geditor.plugins.project.GEditorProjectShapeModel
import dev.rexe.geditor.plugins.project.GEditorProjectShapeObject
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator

object GepProcesser : GEditorFileProcesser {
    private enum class ReadStates {
        STATE_WAITING_INPUT,
        STATE_READING_HEADER,
        STATE_READING_MODELS,
        STATE_READING_SHAPES,
        STATE_END,
        STATE_ERROR,
    }

    override val type: Int
        get() = GEditorFileProcesser.Type.FILE_PROCESSER_CAN_OPEN_PROJECTS or
                GEditorFileProcesser.Type.FILE_PROCESSER_CAN_SAVE_PROJECTS

    override fun openProject(file: File): GEditorProject? {
        if (!file.exists())
            return null

        val models = mutableListOf<GEditorProjectShapeModel>()
        val shapes = mutableListOf<GEditorProjectShapeObject>()

        var readState: ReadStates = ReadStates.STATE_WAITING_INPUT
        file.bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.forEach { line ->
                when (readState) {
                    ReadStates.STATE_WAITING_INPUT -> {
                        if (line.contains("[header]"))
                            readState = ReadStates.STATE_READING_HEADER
                        else if (line.contains("[models]"))
                            readState = ReadStates.STATE_READING_MODELS
                        else if (line.contains("[shapes]"))
                            readState = ReadStates.STATE_READING_SHAPES
                    }

                    ReadStates.STATE_READING_HEADER -> {
                        if (line.contains("[header]"))
                            readState = ReadStates.STATE_WAITING_INPUT
                    }

                    ReadStates.STATE_READING_MODELS -> {
                        if (line.contains("[models]"))
                            readState = ReadStates.STATE_WAITING_INPUT
                        else {
                            val model = parseModelFromString(line)
                            if (model != null)
                                models.add(model)
                        }
                    }

                    ReadStates.STATE_READING_SHAPES -> {
                        if (line.contains("[shapes]"))
                            readState = ReadStates.STATE_WAITING_INPUT
                        else {
                            val shape = parseShapeFromString(line)
                            if (shape != null)
                                shapes.add(shape)
                        }
                    }

                    else -> {}
                }
            }
        }

        return GEditorProject(models, shapes)
    }

    override fun saveProject(file: File, project: GEditorProject) {
        file.parentFile.mkdirs()
        file.createNewFile()

        file.printWriter().use { out ->
            out.println("GEDF[header]")
            out.println("Version=1.0")
            out.println("Extensions=[]")
            out.println("[header]")
            out.println()
            out.println("[models]")
            project.models.forEach { model ->
                out.println(this.getModelAsString(model))
            }
            out.println("[models]")
            out.println()
            out.println("[shapes]")
            project.shapes.forEach { shape ->
                out.println(this.getShapeAsString(shape))
            }
            out.println("[shapes]")
        }
    }

    private fun detectTypeAndPack(data: Any): String {
        return when (data) {
            is List<*> -> packList(data)
            is Map<*, *> -> packStruct(data)
            else -> data.toString()
        }
    }

    private fun getModelAsString(model: GEditorProjectShapeModel): String {
        return buildString {
            append(model.name)
            append(":")
            append(model.className)
            if (model.data.isNotEmpty()) {
                append(":")
                var first = true
                for ((key, value) in model.data) {
                    if (!first)
                        append(",")
                    append("$key=${detectTypeAndPack(value)}")
                    first = false
                }
            }
        }
    }

    private fun getShapeAsString(shape: GEditorProjectShapeObject): String {
        return buildString {
            append(shape.modelName)
            if (shape.data.isNotEmpty()) {
                append(":")
                var first = true
                for ((key, value) in shape.data) {
                    if (!first)
                        append(",")
                    append("$key=${detectTypeAndPack(value)}")
                    first = false
                }
            }
        }
    }

    private fun packList(list: List<*>): String {
        return buildString {
            append("[")
            var first = true
            for (item in list) {
                if (!first)
                    append(";")
                append(detectTypeAndPack(item!!))
                first = false
            }
            append("]")
        }
    }

    private fun packStruct(structure: Map<*, *>): String {
        return buildString {
            append("(")
            var first = true
            for ((key, value) in structure) {
                if (!first)
                    append("|")
                append("$key=${detectTypeAndPack(value!!)}")
                first = false
            }
            append(")")
        }
    }

    private fun parseAsObject(data: List<String>): Map<String, Any> {
        val map = mutableMapOf<String, Any>()

        data.forEach { field ->
            val pair = field.split("=", limit = 2)
            if (pair.size == 2) {
                var value: Any = when {
                    pair[1].startsWith('[') -> parseList(pair[1].drop(1).dropLast(1))
                    pair[1].startsWith('(') -> parseStruct(pair[1].drop(1).dropLast(1))
                    else -> {
                        if (pair[1].toIntOrNull() != null)
                            pair[1].toInt()
                        else if (pair[1].toDoubleOrNull() != null)
                            pair[1].toDouble()
                        else
                            pair[1]
                    }
                }

                map[pair[0]] = value
            }
        }

        return map
    }

    private fun parseAsMap(data: String): Map<String, Any> {
        val args = data.split(",")
        return parseAsObject(args)
    }

    private fun parseList(line: String): List<*> {
        val list = mutableListOf<Any>()
        val items = line.split(";")
        items.forEach { item ->
            list.add(parseStruct(item.drop(1).dropLast(1)))
        }

        return list
    }

    private fun parseModelFromString(line: String): GEditorProjectShapeModel? {
        val names = line.split(":")
        var data = emptyMap<String, Any>()

        if (names.size > 2)
            data = parseAsMap(names[2])

        return GEditorProjectShapeModel(names[0], names[1], data)
    }

    private fun parseStruct(line: String): Map<String, Any> {
        return parseAsObject(line.split("|"))
    }

    private fun parseShapeFromString(line: String): GEditorProjectShapeObject? {
        val names = line.split(":")
        var data = emptyMap<String, Any>()

        if (names.size > 1)
            data = parseAsMap(names[1])

        return GEditorProjectShapeObject(names[0], data)
    }
}