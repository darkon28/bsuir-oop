package dev.rexe.geditor.plugins.app.permissions

data class PluginPermission(val name: String, var granted: Boolean, var pluginName: String = "")
