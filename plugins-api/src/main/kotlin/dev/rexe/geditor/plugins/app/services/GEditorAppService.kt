package dev.rexe.geditor.plugins.app.services

interface GEditorAppService {
    object Names {
        const val FILE_SERVICE = "Files"
        const val EDIT_SERVICE = "Editor"
    }

    val name: String
}