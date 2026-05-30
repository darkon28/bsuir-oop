package dev.rexe.geditor.plugin

import dev.rexe.geditor.plugins.GEditorPlugin
import dev.rexe.geditor.plugins.GEditorSetting
import dev.rexe.geditor.plugins.app.GEditorApp
import dev.rexe.geditor.plugins.app.GEditorApp.Permissions.CREATE_SELF_EXTENSIONS
import dev.rexe.geditor.plugins.app.permissions.GEditorPermissionCallback
import dev.rexe.geditor.plugins.app.services.GEditorAppService.Names.FILE_SERVICE
import dev.rexe.geditor.plugins.app.services.GEditorFileService
import dev.rexe.geditor.plugins.metadata.GEditorPluginMetadata

@GEditorPluginMetadata(
    name = "JEditor",
    description = "Adds JSON support for projects",
    version = "1.0.0",
    versionCode = 1,
    usedAPIVersion = 1,
    requiredPermissions = [
        CREATE_SELF_EXTENSIONS
    ]
)
class JEditorPlugin : GEditorPlugin {
    companion object {
        internal val settings: ArrayList<GEditorSetting> =
            arrayListOf(
                GEditorSetting(
                    "add_checksum_setting",
                    "Checksum",
                    "Add checksum in the header, that can be used to check integrity of file",
                    GEditorSetting.Type.BOOLEAN,
                    false
                ),
            )
    }

    private var app: GEditorApp? = null
    private var fileService: GEditorFileService? = null

    init {
        // Create your plugin
    }

    override fun onPluginInitialize(app: GEditorApp) {
        // Initialize your plugin
        this.app = app
        this.fileService = app.getService(FILE_SERVICE) as GEditorFileService

        if (!app.isPermissionGranted(CREATE_SELF_EXTENSIONS))
            app.requestPermission(CREATE_SELF_EXTENSIONS, object : GEditorPermissionCallback {
                override fun onPermissionGranted(permission: String) {
                    if (permission == CREATE_SELF_EXTENSIONS)
                        this@JEditorPlugin.fileService?.registerFileExtension("json", JEditorPluginJsonProcesser)
                }

                override fun onPermissionDenied(permission: String) {

                }
            })
    }

    override fun onPluginSettingChanged(setting: GEditorSetting) {
        // Save new value for your setting
        settings.find { it.id == setting.id }?.let {
            it.value = setting.value
        }
    }

    override fun onPluginDestroy() {
        // Unload all data and destroy all objects
    }

    override fun getPluginSettings(): List<GEditorSetting> {
        // Return settings in list
        return settings
    }
}