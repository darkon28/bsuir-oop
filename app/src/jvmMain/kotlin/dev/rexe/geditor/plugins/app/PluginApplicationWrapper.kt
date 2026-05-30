package dev.rexe.geditor.plugins.app

import dev.rexe.geditor.plugins.PluginWrapper
import dev.rexe.geditor.plugins.app.permissions.GEditorPermissionCallback
import dev.rexe.geditor.plugins.app.permissions.PluginPermission
import dev.rexe.geditor.plugins.app.services.GEditorAppService
import dev.rexe.geditor.plugins.app.services.PluginFileService

class PluginApplicationWrapper(private val plugin: PluginWrapper) : GEditorApp {
    override fun isPermissionGranted(permission: String): Boolean {
        return plugin.permissions.find { it.name == permission }?.granted == true
    }

    override fun getVersion(): String {
        return PluginApplicationApi.getVersion()
    }

    override fun getService(serviceName: String): GEditorAppService {
        return PluginFileService(this)
    }

    override fun requestPermission(permission: String, callback: GEditorPermissionCallback) {
        val permissionAsObject = plugin.permissions.find { it.name == permission }
        if (permissionAsObject == null)
             return

        if (permissionAsObject.granted)
            return
        permissionAsObject.pluginName = plugin.name

        PluginApplicationApi.requestPermission(permissionAsObject, object : PluginApplicationApi.OnPermissionCallback {
            override fun onPermissionGranted(permission: PluginPermission) {
                plugin.permissions.find { it.name == permission.name }?.granted = true
                callback.onPermissionGranted(permission.name)
            }

            override fun onPermissionDenied(permission: PluginPermission) {
                plugin.permissions.find { it.name == permission.name }?.granted = false
                callback.onPermissionDenied(permission.name)
            }
        })
    }
}