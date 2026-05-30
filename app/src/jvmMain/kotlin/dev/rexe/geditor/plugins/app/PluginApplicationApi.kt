package dev.rexe.geditor.plugins.app

import dev.rexe.geditor.plugins.app.permissions.PluginPermission

object PluginApplicationApi {
    interface OnPermissionCallback {
        fun onPermissionGranted(permission: PluginPermission)
        fun onPermissionDenied(permission: PluginPermission)
    }

    interface PermissionsUIInterface {
        fun call(permission: PluginPermission, callback: OnPermissionCallback)
    }

    private var permissionsInterface: PermissionsUIInterface? = null

    fun setupPermissionsInterface(uiInterface : PermissionsUIInterface) {
        this.permissionsInterface = uiInterface
    }

    fun getVersion(): String {
        return "1.0.0"
    }

    fun requestPermission(permission: PluginPermission, callback: OnPermissionCallback) {
        permissionsInterface?.let {
            it.call(permission, callback)
        }
    }
}