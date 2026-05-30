package dev.rexe.geditor.files

import dev.rexe.geditor.files.gep.GepProcesser
import dev.rexe.geditor.plugins.app.services.GEditorFileProcesser

object FileExtensionsStorage {
    const val FILE_TYPE_GEDPROJECT = "gep"
    const val FILE_TYPE_GEDPLUGIN = "geplg"

    private val projectExtensions: HashMap<String, FileExtensionBinder> = hashMapOf()

    val extensionsToOpen: List<String>
        get() {
            val extensions = ArrayList<String>()
            projectExtensions.forEach { (extension, value) ->
                if (value.callback == null ||
                    value.callback.type and GEditorFileProcesser.Type.FILE_PROCESSER_CAN_OPEN_PROJECTS != 0)
                    extensions.add(extension)
            }
            return extensions
        }
    val extensionsToSaveAsSet: Set<String>
        get() {
            val extensions = HashSet<String>()
            projectExtensions.forEach { (extension, value) ->
                if (value.callback == null ||
                    value.callback.type and GEditorFileProcesser.Type.FILE_PROCESSER_CAN_SAVE_PROJECTS != 0)
                    extensions.add(extension)
            }
            return extensions
        }

    init {
        projectExtensions[FILE_TYPE_GEDPROJECT] = FileExtensionBinder(FILE_TYPE_GEDPROJECT, GepProcesser)
    }

    fun getProcesserForExtension(extension: String): GEditorFileProcesser? {
        return projectExtensions[extension]?.callback
    }

    fun registerFileExtension(extension: String, callback: GEditorFileProcesser) {
        projectExtensions[extension] = FileExtensionBinder(extension, callback)
    }

    fun unregisterFileExtension(extension: String) {
        if (extension != FILE_TYPE_GEDPROJECT)
            projectExtensions.remove(extension)
    }
}