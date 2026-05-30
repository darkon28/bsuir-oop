package dev.rexe.geditor.plugins.app.services

import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel

abstract class GEditorEditService : GEditorAppService {
    override val name: String
        get() = GEditorAppService.Names.EDIT_SERVICE

    abstract fun addShapeModel(model: GEditorShapeModel)
}