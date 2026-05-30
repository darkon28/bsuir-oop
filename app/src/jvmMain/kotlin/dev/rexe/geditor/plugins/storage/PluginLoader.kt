package dev.rexe.geditor.plugins.storage

import dev.rexe.geditor.plugins.GEditorPlugin
import java.io.File
import java.net.URLClassLoader
import java.util.ServiceLoader

object PluginLoader {
    fun load(file: File): List<Class<out GEditorPlugin>> {
        val jarUrl = file.toURI().toURL()
        val childClassLoader = URLClassLoader(arrayOf(jarUrl), GEditorPlugin::class.java.classLoader)

        val loader = ServiceLoader.load(GEditorPlugin::class.java, childClassLoader)
        return loader.stream()
            .map { provider -> provider.type() }
            .toList()
    }
}