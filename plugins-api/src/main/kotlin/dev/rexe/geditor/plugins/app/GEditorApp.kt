package dev.rexe.geditor.plugins.app

import dev.rexe.geditor.plugins.app.permissions.GEditorPermissionCallback
import dev.rexe.geditor.plugins.app.services.GEditorAppService

interface GEditorApp {
    object Permissions {
        const val CREATE_SELF_EXTENSIONS    = "dev.rexe.geditor.plugin.CREATE_SELF_EXTENSIONS"
        const val ADD_CUSTOM_SHAPES         = "dev.rexe.geditor.plugin.ADD_CUSTOM_SHAPES"
    }

    fun isPermissionGranted(permission: String): Boolean
    fun getVersion(): String
    fun getService(serviceName: String): GEditorAppService
    fun requestPermission(permission: String, callback: GEditorPermissionCallback)
}