package dev.rexe.geditor.plugins.storage

import androidx.compose.runtime.mutableStateListOf
import dev.rexe.geditor.plugins.PluginWrapper
import java.io.File

class PluginsStorage {
    private val plugins = mutableStateListOf<PluginWrapper>()

    fun getPlugins() = plugins
    fun loadPluginFromFile(file: File): Int {
        val loaded = PluginLoader.load(file)
        loaded.forEach {
            plugins.add(PluginWrapper(it))
        }

        return loaded.size
    }
}