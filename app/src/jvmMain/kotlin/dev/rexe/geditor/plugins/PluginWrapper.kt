package dev.rexe.geditor.plugins

import dev.rexe.geditor.plugins.app.PluginApplicationWrapper
import dev.rexe.geditor.plugins.app.permissions.PluginPermission
import dev.rexe.geditor.plugins.metadata.GEditorPluginMetadata

class PluginWrapper(private val pluginClass: Class<out GEditorPlugin>) {
    val name: String
    val description: String
    val version: String
    val versionCode: Int
    val usedAPIVersion: Int
    val requiredPermissions: Array<String>

    internal val permissions: ArrayList<PluginPermission> = arrayListOf()

    private var app: PluginApplicationWrapper? = null
    private var plugin: GEditorPlugin? = null
    val enabled: Boolean
        get() = plugin != null

    init {
        val metadata = pluginClass.getAnnotation(GEditorPluginMetadata::class.java)

        if (metadata != null) {
            this.name = metadata.name
            this.description = metadata.description
            this.version = metadata.version
            this.versionCode = metadata.versionCode
            this.usedAPIVersion = metadata.usedAPIVersion
            this.requiredPermissions = metadata.requiredPermissions
        } else {
            this.name = "Mystery plugin"
            this.description = ""
            this.version = "?.?.?"
            this.versionCode = 1
            this.usedAPIVersion = 1
            this.requiredPermissions = emptyArray()
        }

        this.requiredPermissions.forEach { permission ->
            permissions.add(PluginPermission(permission, false))
        }
    }

    fun disable() {
        this.plugin?.let {
            it.onPluginDestroy()
        }
        this.plugin = null
    }

    fun enable() {
        this.plugin = pluginClass.getConstructor().newInstance()
        this.plugin?.let {
            this.app = PluginApplicationWrapper(this)
            it.onPluginInitialize(this.app!!)
        }
    }

    fun getPluginSettings(): List<GEditorSetting> {
        if (enabled)
            return plugin!!.getPluginSettings()
        return listOf()
    }

    fun onPluginSettingChanged(setting: GEditorSetting) {
        if (enabled)
            plugin?.onPluginSettingChanged(setting)
    }
}