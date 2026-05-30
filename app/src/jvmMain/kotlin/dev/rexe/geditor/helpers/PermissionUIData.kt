package dev.rexe.geditor.helpers

import dev.rexe.geditor.plugins.app.GEditorApp
import geditor.app.generated.resources.Res
import geditor.app.generated.resources.ext_permission_icon
import geditor.app.generated.resources.shapes_add_permission_icon
import org.jetbrains.compose.resources.DrawableResource

object PermissionUIData {
    data class Element(val title: String, val description: String, val icon: DrawableResource)

    val permissionsElements = mapOf(
        GEditorApp.Permissions.CREATE_SELF_EXTENSIONS to Element(
            "Allow %s to access project extensions?",
            "%s requests permission to create project extensions! If you accept this, plugin can use next APIs:\n" +
                    "- Create and remove custom extensions for projects\n" +
                    "- Create and change files, when custom extension is used\n" +
                    "Allow?",
            Res.drawable.ext_permission_icon
        ),
        GEditorApp.Permissions.ADD_CUSTOM_SHAPES to Element(
            "Allow %s to change shapes?",
            "%s requests permission to add custom shapes! If you accept this, plugin can use next APIs:\n" +
                    "- Create and remove custom shapes\n" +
                    "- Draw objects from our custom shapes\n" +
                    "Allow?",
            Res.drawable.shapes_add_permission_icon
        )
    )
}