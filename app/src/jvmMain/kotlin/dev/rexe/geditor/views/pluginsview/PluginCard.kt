package dev.rexe.geditor.views.pluginsview

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.rexe.geditor.plugins.GEditorSetting
import dev.rexe.geditor.plugins.PluginWrapper
import geditor.app.generated.resources.*
import jdk.internal.misc.PreviewFeatures.isEnabled
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.skia.skottie.Logger

@Composable
fun PluginCard(
    plugin: PluginWrapper,
    modifier: Modifier = Modifier
) {
    var isEnabled by remember(plugin) { mutableStateOf(plugin.enabled) }
    var expanded by remember { mutableStateOf(false) }

    val containerColor by animateColorAsState(
        targetValue = if (isEnabled) CardDefaults.elevatedCardColors().containerColor
            else CardDefaults.elevatedCardColors().containerColor.copy(alpha = 0.7f),
        label = "containerColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isEnabled) CardDefaults.elevatedCardColors().contentColor
            else CardDefaults.elevatedCardColors().disabledContentColor,
        label = "contentColor"
    )

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    painter = painterResource(resource = Res.drawable.plugin_icon),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 16.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${plugin.name} (${plugin.version})",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = plugin.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { checked ->
                        isEnabled = checked
                        if (checked) {
                            plugin.enable()
                        } else {
                            plugin.disable()
                            expanded = false
                        }
                    },
                    modifier = Modifier.padding(end = 8.dp)
                )

                IconButton(
                    onClick = {
                        if (isEnabled) expanded = !expanded
                    },
                    enabled = isEnabled,
                ) {
                    Icon(
                        painter = painterResource(resource = if (expanded) Res.drawable.show_less_icon else Res.drawable.show_more_icon),
                        contentDescription = if (expanded) "Collapse settings" else "Expand settings",
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    )

                    val settings = remember(plugin) { plugin.getPluginSettings() }

                    if (settings.isEmpty()) {
                        Text(
                            text = "There's no settings for this plugin",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        settings.forEach { setting ->
                            PluginSettingItem(
                                setting = setting,
                                onSave = { updatedSetting ->
                                    plugin.onPluginSettingChanged(updatedSetting)
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PluginSettingItem(
    setting: GEditorSetting,
    onSave: (GEditorSetting) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentValue by remember(setting) { mutableStateOf(setting.value) }
    var savedValue by remember(setting) { mutableStateOf(setting.value) }

    val isChanged = currentValue != savedValue

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            painter = painterResource(resource = Res.drawable.settings_icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(
                text = setting.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (setting.description.isNotBlank()) {
                Text(
                    text = setting.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (setting.type == GEditorSetting.Type.TEXT) {
                OutlinedTextField(
                    value = currentValue as String,
                    onValueChange = { currentValue = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    shape = MaterialTheme.shapes.small
                )
                AnimatedVisibility(visible = isChanged) {
                    IconButton(
                        onClick = {
                            setting.value = currentValue
                            savedValue = currentValue
                            onSave(setting)
                        }
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.checkmark_icon),
                            contentDescription = "Save",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else if (setting.type == GEditorSetting.Type.BOOLEAN) {
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = currentValue as Boolean,
                    onCheckedChange = {
                        currentValue = it
                        setting.value = currentValue
                        savedValue = currentValue
                        onSave(setting)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}