package dev.rexe.geditor

import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.rexe.geditor.plugins.editor.shape.GEditorShape

fun main() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "GEditor")
    System.setProperty("apple.awt.application.appearance", "system")

    application {
        val shapes = arrayListOf<GEditorShape>()
//        shapes.add(Rectangle(20, 50, 100, 200, Color.Green))
//        shapes.add(Circle(200, 150, 50, Color.Magenta))
//        shapes.add(Line(40, 40, 100, 200, Color.Gray))
//        shapes.add(Triangle(10, 10, 40, 40, 80, 10, Color.Gray))

        Window(
            onCloseRequest = ::exitApplication,
            title = "DEditor",
            state = rememberWindowState(
                position = WindowPosition.Aligned(Alignment.Center),
            ),
        ) {
            App(shapes)
        }
    }
}
