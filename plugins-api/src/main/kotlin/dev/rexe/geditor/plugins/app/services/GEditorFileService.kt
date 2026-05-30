package dev.rexe.geditor.plugins.app.services

abstract class GEditorFileService : GEditorAppService {
    override val name: String
        get() = GEditorAppService.Names.FILE_SERVICE

    abstract fun registerFileExtension(fileType: String, processer: GEditorFileProcesser)
}