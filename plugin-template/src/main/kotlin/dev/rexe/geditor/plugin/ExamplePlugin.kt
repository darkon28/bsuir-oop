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
    name = "Example",
    description = "An example plugin for GEditor. Does nothing...",
    version = "1.0.0",
    versionCode = 1,
    usedAPIVersion = 1,
    requiredPermissions = []
)
class ExamplePlugin : GEditorPlugin {
    private var app: GEditorApp? = null
    private val settings: ArrayList<GEditorSetting> =
        arrayListOf(
            GEditorSetting("example_setting", "Setting?", "Is it setting or something else?", GEditorSetting.Type.TEXT, "Yes"),
            GEditorSetting("another_example_setting", "Another", "Idk", GEditorSetting.Type.TEXT, "No")
        )

    init {
        // Create your plugin
    }

    override fun onPluginInitialize(app: GEditorApp) {
        // Initialize your plugin
        this.app = app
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