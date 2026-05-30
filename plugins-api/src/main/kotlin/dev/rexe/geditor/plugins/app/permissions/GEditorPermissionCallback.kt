package dev.rexe.geditor.plugins.app.permissions

interface GEditorPermissionCallback {
    fun onPermissionGranted(permission: String)
    fun onPermissionDenied(permission: String)
}