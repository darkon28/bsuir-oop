package dev.rexe.geditor.files

import dev.rexe.geditor.plugins.app.services.GEditorFileProcesser

data class FileExtensionBinder(val extension: String, val callback: GEditorFileProcesser? = null)