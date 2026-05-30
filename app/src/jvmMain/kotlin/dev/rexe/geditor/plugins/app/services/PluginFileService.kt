package dev.rexe.geditor.plugins.app.services

import dev.rexe.geditor.files.FileExtensionsStorage
import dev.rexe.geditor.plugins.app.PluginApplicationWrapper
import dev.rexe.geditor.plugins.app.GEditorApp.Permissions.CREATE_SELF_EXTENSIONS
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.plugins.project.GEditorProject
import dev.rexe.geditor.plugins.project.GEditorProjectShapeModel
import dev.rexe.geditor.plugins.project.GEditorProjectShapeObject
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import java.io.File

class PluginFileService(private val app: PluginApplicationWrapper) : GEditorFileService() {
    companion object {
        fun openProjectAsPlugin(processer: GEditorFileProcesser, file: File, models: ShapeFactoriesRegistry, shapes: MutableList<GEditorShape>) {
            models.clear()
            shapes.clear()
            val project: GEditorProject = processer.openProject(file) ?: return

            project.models.forEach { model ->
                models.parseModel(model.name, model.className, model.data)
            }
            project.shapes.forEach { shape ->
                models.getModel(shape.modelName)?.deserializeShape(shape.data)?.let { shapes.addLast(it) }
            }
        }

        fun saveProjectAsPlugin(processer: GEditorFileProcesser, file: File, models: ShapeFactoriesRegistry, shapes: List<GEditorShape>) {
            val modelsToSave: ArrayList<GEditorProjectShapeModel> = arrayListOf()
            models.getNames().forEach { name ->
                val model = models.getModel(name)
                val data = model?.serialize()
                if (data != null)
                    modelsToSave.add(GEditorProjectShapeModel(model.getName(), model.getClassName(), data))
            }

            val shapesToSave: ArrayList<GEditorProjectShapeObject> = arrayListOf()
            shapes.forEach { shape ->
                shapesToSave.add(GEditorProjectShapeObject(shape.getModel().getName(), shape.serialize()))
            }

            val project = GEditorProject(modelsToSave, shapesToSave)
            processer.saveProject(file, project)
        }
    }

    override fun registerFileExtension(fileType: String, processer: GEditorFileProcesser) {
        if (!app.isPermissionGranted(CREATE_SELF_EXTENSIONS))
            throw SecurityException("GEditorFileService.registerFileExtension(): $CREATE_SELF_EXTENSIONS not granted!")

        FileExtensionsStorage.registerFileExtension(fileType, processer)
    }
}