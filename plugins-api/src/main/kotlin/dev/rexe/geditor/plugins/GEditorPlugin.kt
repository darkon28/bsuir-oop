package dev.rexe.geditor.plugins

import dev.rexe.geditor.plugins.app.GEditorApp

interface GEditorPlugin {
    fun onPluginInitialize(app: GEditorApp)
    fun onPluginSettingChanged(setting: GEditorSetting)
    fun onPluginDestroy()

    fun getPluginSettings(): List<GEditorSetting>
}