package dev.rexe.geditor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import dev.rexe.geditor.files.FileUIHelper
import dev.rexe.geditor.helpers.PermissionUIData
import dev.rexe.geditor.helpers.ShapeUIData
import dev.rexe.geditor.plugins.app.PluginApplicationApi
import dev.rexe.geditor.plugins.app.permissions.PluginPermission
import dev.rexe.geditor.plugins.editor.GEditorColor
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.plugins.editor.shape.GEditorShape
import dev.rexe.geditor.plugins.storage.PluginsStorage
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import dev.rexe.geditor.views.colorpicker.ColorPicker
import dev.rexe.geditor.views.creator.ModelCreatorWindow
import dev.rexe.geditor.views.pluginsview.PluginsViewerWindow
import dev.rexe.geditor.views.shapeslist.FloatingShapesList
import geditor.app.generated.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
@Preview
fun App(originalList: ArrayList<GEditorShape> = arrayListOf()) {
    val isDark = isSystemInDarkTheme()
    MaterialExpressiveTheme (colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
        val shapes = remember {
            val list = mutableStateListOf<GEditorShape>()
            list.addAll(originalList)
            list
        }
        val standardModels = remember {
            mutableListOf<ShapeUIData>(
                ShapeUIData("Rectangle", Res.drawable.rectangle_icon),
                ShapeUIData("Square", Res.drawable.square_icon),
                ShapeUIData("Circle", Res.drawable.circle_icon),
                ShapeUIData("Ellipse", Res.drawable.ellipse_icon),
                ShapeUIData("Line", Res.drawable.line_icon),
                ShapeUIData("Triangle", Res.drawable.triangle_icon),
            )
        }
        val modelsRegistry = remember { ShapeFactoriesRegistry() }
        var selectedShape by remember { mutableStateOf("") }
        var shapePreviewStart by remember { mutableStateOf<Offset>(Offset.Unspecified) }
        var shapePreview by remember { mutableStateOf<GEditorShape?>(null) }

        var colorPickerPos by remember { mutableStateOf(Offset.Zero) }
        var showColorPicker by remember { mutableStateOf(false) }
        var color by remember { mutableStateOf(GEditorColor(0.0, 0.0, 0.0, 1.0)) }

        var showModelCreationWindow by remember { mutableStateOf(false) }
        var showPluginsViewerWindow by remember { mutableStateOf(false) }
        var modelCreationShapeName by remember { mutableStateOf("") }
        var shapesListPos by remember { mutableStateOf(Offset.Zero) }
        var showShapesList by remember { mutableStateOf(false) }

        val pluginsStorage = remember { PluginsStorage() }
        var showPermissionRequest by remember { mutableStateOf(false) }
        var permissionItem by remember { mutableStateOf(PluginPermission("", false)) }
        var permissionCallback by remember { mutableStateOf<PluginApplicationApi.OnPermissionCallback?>(null) }
        PluginApplicationApi.setupPermissionsInterface(object : PluginApplicationApi.PermissionsUIInterface {
            override fun call(permission: PluginPermission, callback: PluginApplicationApi.OnPermissionCallback) {
                showPermissionRequest = true
                permissionItem = permission
                permissionCallback = callback
            }
        })

        val scope = rememberCoroutineScope()

        ConstraintLayout(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerLowest) // Свежий, мягкий фон вместо жесткого дефолта
                .safeContentPadding()
                .fillMaxSize(),
            constraintSet = ConstraintSet {
                val (mapRef, toolbarsRef) = createRefsFor("canvas", "toolbars")

                constrain(mapRef) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom)
                }

                constrain(toolbarsRef) {
                    start.linkTo(parent.start, margin = 16.dp)
                    end.linkTo(parent.end, margin = 16.dp)
                    bottom.linkTo(parent.bottom, margin = 24.dp)
                }
            }
        ) {
            // Главный интерактивный холст
            Box(
                modifier = Modifier
                    .layoutId("canvas")
                    .fillMaxSize()
                    .pointerInput(selectedShape) {
                        detectDragGestures(
                            onDragStart = { offset: Offset -> shapePreviewStart = offset },
                            onDrag = { change, _ ->
                                val start = shapePreviewStart
                                val end = change.position
                                shapePreview = createShape(modelsRegistry, selectedShape, start, end, color)
                            },
                            onDragEnd = {
                                shapePreview?.let {
                                    it.changeColor(it.getColor().copy(alpha = 1.0))
                                    shapes.add(it)
                                }
                                shapePreview = null
                                shapePreviewStart = Offset.Unspecified
                            },
                        )
                    }
                    .background(if (isDark) Color(0xFF1E1E1E) else Color.White)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Рисуем легкую координатную сетку на фоне холста для ощущения "инженерного" редактора
                    val gridSpacing = 40.dp.toPx()
                    val gridColor = if (isDark) Color(0xFF2D2D2D) else Color(0xFFF0F0F0)

                    for (x in 0..size.width.toInt() step gridSpacing.toInt()) {
                        drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth = 1f)
                    }
                    for (y in 0..size.height.toInt() step gridSpacing.toInt()) {
                        drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth = 1f)
                    }

                    shapes.forEach { shape -> shape.draw(this) }
                    shapePreview?.draw(this)
                }
            }

            // Объединенный док панелей инструментов по центру
            Row (
                modifier = Modifier
                    .layoutId("toolbars")
                    .wrapContentSize()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Блок 1: Системные действия (Файлы, плагины)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { scope.launch { FileUIHelper.openProject(modelsRegistry, shapes) } }
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.open_project_icon),
                            contentDescription = "Open project",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { scope.launch { FileUIHelper.saveProject(modelsRegistry, shapes) } }
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.save_project_icon),
                            contentDescription = "Save project",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { showPluginsViewerWindow = true }
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.plugin_icon),
                            contentDescription = "Plugins",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                VerticalDivider(
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 6.dp).height(28.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Блок 2: Фигуры и инструменты рисования
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    standardModels.forEach { data ->
                        val isSelected = selectedShape == data.name
                        IconButton(
                            onClick = { selectedShape = data.name },
                            colors = if (isSelected) {
                                IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                IconButtonDefaults.iconButtonColors()
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                painter = painterResource(resource = data.drawable),
                                contentDescription = "Add new ${data.name}",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { if (!showColorPicker) showShapesList = !showShapesList },
                        colors = if (showShapesList) IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) else IconButtonDefaults.iconButtonColors(),
                        modifier = Modifier
                            .size(40.dp)
                            .onGloballyPositioned { coordinates ->
                                shapesListPos = coordinates.positionInRoot()
                            },
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.more_icon),
                            contentDescription = "Open custom shapes list",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                VerticalDivider(
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 6.dp).height(28.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                // Блок 3: Свойства, Цвет, Undo / Redo
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (!showShapesList) showColorPicker = !showColorPicker },
                        modifier = Modifier
                            .onGloballyPositioned { coordinates ->
                                colorPickerPos = coordinates.positionInRoot()
                            },
                        colors = if (showColorPicker) IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) else IconButtonDefaults.iconButtonColors(),
                    ) {
                        // Динамически подсвечиваем иконку выбранным цветом (фишка для удобства художника)
                        Icon(
                            painter = painterResource(resource = Res.drawable.fill_color_icon),
                            contentDescription = "Select fill color",
                            tint = Color(color.red.toFloat(), color.green.toFloat(), color.blue.toFloat(), color.alpha.toFloat())
                        )
                    }

                    IconButton(
                        onClick = { shapes.removeLast() },
                        enabled = shapes.isNotEmpty(),
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.undo_icon),
                            contentDescription = "Undo action"
                        )
                    }

                    IconButton(
                        onClick = { },
                        enabled = false,
                    ) {
                        Icon(
                            painter = painterResource(resource = Res.drawable.redo_icon),
                            contentDescription = "Redo action"
                        )
                    }
                }
            }

            // Всплывающие окна и диалоги (Остаются без изменений)
            ColorPicker(
                show = showColorPicker,
                modifier = Modifier,
                offset = IntOffset(colorPickerPos.x.toInt(), (colorPickerPos.y - 180f).toInt()), // Сместили чуть выше дока, чтобы не перекрывать кнопки
                color = color,
                onColorChanged = { clr -> color = clr }
            )

            FloatingShapesList(
                show = showShapesList,
                selectedShape = selectedShape,
                modifier = Modifier,
                offset = IntOffset(shapesListPos.x.toInt(), (shapesListPos.y - 220f).toInt()), // Коррекция высоты попапа
                registry = modelsRegistry,
                onShapeSelect = { name -> selectedShape = name },
                onModelCreationRequired = { showModelCreationWindow = true }
            )

            ModelCreatorWindow(
                show = showModelCreationWindow,
                registry = modelsRegistry,
                model = modelCreationShapeName,
                onCloseRequest = { showModelCreationWindow = false }
            )

            PluginsViewerWindow(
                show = showPluginsViewerWindow,
                storage = pluginsStorage,
                onCloseRequest = { showPluginsViewerWindow = false }
            )

            if (showPermissionRequest) {
                val permissionElement = PermissionUIData.permissionsElements[permissionItem.name]!!

                AlertDialog(
                    onDismissRequest = { showPermissionRequest = false },
                    shape = RoundedCornerShape(28.dp),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                painter = painterResource(resource = permissionElement.icon),
                                contentDescription = null,
                                modifier = Modifier.padding(bottom = 12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = permissionElement.title.format(permissionItem.pluginName),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                    text = {
                        Text(
                            permissionElement.description.format(permissionItem.pluginName),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                permissionItem.granted = true
                                showPermissionRequest = false
                                permissionCallback?.onPermissionGranted(permissionItem)
                            }
                        ) {
                            Text("Allow")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                permissionItem.granted = false
                                showPermissionRequest = false
                                permissionCallback?.onPermissionDenied(permissionItem)
                            }
                        ) {
                            Text("Deny")
                        }
                    }
                )
            }
        }
    }
}

fun createShape(modelsRegistry: ShapeFactoriesRegistry, selectedShape: String, start: Offset, end: Offset, color: GEditorColor): GEditorShape? {
    val model = modelsRegistry.getModel(selectedShape)
    model ?: return null

    return model.createShape(
        GEditorShapePoint(start.x.toDouble(), start.y.toDouble()),
        GEditorShapePoint(end.x.toDouble(), end.y.toDouble()),
        color.copy(alpha = 0.5)
    )
}