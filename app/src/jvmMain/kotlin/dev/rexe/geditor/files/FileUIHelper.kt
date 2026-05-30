package dev.rexe.geditor.files

import dev.rexe.geditor.files.FileExtensionsStorage.FILE_TYPE_GEDPLUGIN
import dev.rexe.geditor.files.FileExtensionsStorage.FILE_TYPE_GEDPROJECT
import dev.rexe.geditor.plugins.app.services.PluginFileService
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.plugins.storage.PluginsStorage
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitMacOSSettings
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.extension

object FileUIHelper {
    suspend fun openProject(models: ShapeFactoriesRegistry, shapes: MutableList<GEditorShape>): Boolean {
        val project = FileKit.openFilePicker(
            mode = FileKitMode.Single,
            type = FileKitType.File(
                extensions = FileExtensionsStorage.extensionsToOpen
            ),
            dialogSettings = FileKitDialogSettings(
                macOS = FileKitMacOSSettings(
                    resolvesAliases = true
                )
            )
        )
        if (project == null)
            return false

        val processer = FileExtensionsStorage.getProcesserForExtension(project.extension)
        if (processer != null)
            PluginFileService.openProjectAsPlugin(processer, project.file, models, shapes)
        return true
    }

    suspend fun openPlugin(storage: PluginsStorage): Boolean {
        val plugin = FileKit.openFilePicker(
            mode = FileKitMode.Single,
            type = FileKitType.File(extensions = listOf(FILE_TYPE_GEDPLUGIN)),
            dialogSettings = FileKitDialogSettings(
                macOS = FileKitMacOSSettings(
                    resolvesAliases = true
                )
            )
        )
        if (plugin == null)
            return false

        return storage.loadPluginFromFile(plugin.file) > 0
    }

    suspend fun saveProject(models: ShapeFactoriesRegistry, shapes: List<GEditorShape>): Boolean {
        val project = FileKit.openFileSaver(
            suggestedName = "project",
            defaultExtension = FILE_TYPE_GEDPROJECT,
            allowedExtensions = FileExtensionsStorage.extensionsToSaveAsSet,
            dialogSettings = FileKitDialogSettings(
                macOS = FileKitMacOSSettings(
                    resolvesAliases = true
                )
            ),
        )
        if (project == null)
            return false

        val processer = FileExtensionsStorage.getProcesserForExtension(project.extension)
        if (processer != null)
            PluginFileService.saveProjectAsPlugin(processer, project.file, models, shapes)
        return true
    }
}