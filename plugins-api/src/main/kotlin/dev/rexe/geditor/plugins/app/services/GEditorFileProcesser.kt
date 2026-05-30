package dev.rexe.geditor.plugins.app.services

import dev.rexe.geditor.plugins.project.GEditorProject
import java.io.File

interface GEditorFileProcesser {
    object Type {
        const val FILE_PROCESSER_CAN_NOTHING = 0

        const val FILE_PROCESSER_CAN_OPEN_PROJECTS = 0x00000001
        const val FILE_PROCESSER_CAN_SAVE_PROJECTS = 0x00000002
    }

    val type: Int

    fun openProject(file: File): GEditorProject?
    fun saveProject(file: File, project: GEditorProject)
}