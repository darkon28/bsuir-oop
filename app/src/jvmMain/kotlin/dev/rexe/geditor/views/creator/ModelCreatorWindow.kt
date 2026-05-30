package dev.rexe.geditor.views.creator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import dev.rexe.geditor.plugins.editor.GEditorShapePoint
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import dev.rexe.geditor.shapes.factories.CustomShapeFactory
import dev.rexe.geditor.views.floatedit.FloatingEdit
import geditor.app.generated.resources.*
import org.jetbrains.compose.resources.painterResource
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
fun ModelCreatorWindow(
    show: Boolean,
    registry: ShapeFactoriesRegistry,
    model: String = "",
    onCloseRequest: () -> Unit,
) {
    val points = remember(show) {
        val list = mutableStateListOf<GEditorShapePoint>()
        val modelAsObject = registry.getModel(model)
        list.addAll(
            if (model != "" && modelAsObject as? CustomShapeFactory != null)
                modelAsObject.getPoints()
            else
                listOf<GEditorShapePoint>()
        )
        list
    }

    var nameEditPosition by remember { mutableStateOf<Offset>(Offset.Unspecified) }
    var showNameEdit by remember(show) { mutableStateOf(false) }
    var nameEditName: String by remember(show, model) { mutableStateOf(model) }

    var selectedTool by remember(show) { mutableStateOf(0) }
    var cachedPoint by remember(show) { mutableStateOf<GEditorShapePoint?>(null) }
    val window = Window(
        onCloseRequest = { tryToReturnFromWindow(points, onCloseRequest) },
        title = "Shape editor",
        visible = show,
        state = rememberWindowState(
            position = WindowPosition.Aligned(Alignment.Center),
            size = DpSize(700.dp, 500.dp),
        ),
    ) {
        MaterialExpressiveTheme (colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
            ConstraintLayout(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .safeContentPadding()
                    .fillMaxSize(),
                constraintSet = ConstraintSet {
                    val (canvasRef, toolbarsRef) = createRefsFor("canvas", "toolbars")

                    constrain(canvasRef) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }

                    constrain(toolbarsRef) {
                        start.linkTo(parent.start, margin = 10.dp)
                        end.linkTo(parent.end, margin = 10.dp)
                        bottom.linkTo(parent.bottom, margin = 20.dp)
                    }
                }
            ) {
                Canvas(
                    modifier = Modifier
                        .layoutId("canvas")
                        .background(Color.White)
                        .fillMaxSize()
                        .pointerInput(selectedTool) {
                            awaitEachGesture {
                                val downEvent = awaitFirstDown()
                                downEvent.consume()
                                var cachedPointIndex = -1

                                when (selectedTool) {
                                    1 -> {
                                        cachedPoint = GEditorShapePoint((downEvent.position.x - window.width) / 100.0, (downEvent.position.y - window.height) / 100.0)
                                    }
                                    2 -> {
                                        points.forEachIndexed { index, it ->
                                            val relX = window.width + it.x * 100 - downEvent.position.x
                                            val relY = window.height + it.y * 100 - downEvent.position.y

                                            if (sqrt(relX * relX + relY * relY) <= 10.dp.value) {
                                                cachedPointIndex = index
                                                return@forEachIndexed
                                            }
                                        }
                                    }
                                }

                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull()

                                    if (change != null && change.pressed) {
                                        if (change.positionChanged()) {
                                            change.consume()
                                            if (cachedPoint != null || cachedPointIndex != -1) {
                                                when (selectedTool) {
                                                    1 -> {
                                                        cachedPoint = GEditorShapePoint(
                                                            (change.position.x - window.width) / 100.0,
                                                            (change.position.y - window.height) / 100.0
                                                        )
                                                    }
                                                    2 -> {
                                                        points[cachedPointIndex] = GEditorShapePoint(
                                                            (change.position.x - window.width) / 100.0,
                                                            (change.position.y - window.height) / 100.0
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })

                                cachedPoint?.let {
                                    when (selectedTool) {
                                        1 -> {
                                            points.add(it)
                                        }
                                    }
                                    cachedPoint = null
                                    cachedPointIndex = -1
                                }
                            }
                        }
                ) {
                    drawCircle(
                        color = Color.Red,
                        center = Offset(window.width.toFloat(), window.height.toFloat()),
                        radius = 10.dp.value
                    )

                    val path = Path()

                    points.forEachIndexed { index, point ->
                        val x = window.width + point.x * 100
                        val y = window.height + point.y * 100

                        drawCircle(
                            color = if (index > 0) Color.Black else Color.Blue,
                            center = Offset(x.toFloat(), y.toFloat()),
                            radius = 10.dp.value
                        )

                        if (index == 0)
                            path.moveTo(x.toFloat(), y.toFloat())
                        else
                            path.lineTo(x.toFloat(), y.toFloat())
                    }

                    cachedPoint?.let {
                        val x = window.width + it.x * 100
                        val y = window.height + it.y * 100

                        if (points.isNotEmpty())
                            path.lineTo(x.toFloat(), y.toFloat())

                        drawCircle(
                            color = Color.Gray,
                            center = Offset(x.toFloat(), y.toFloat()),
                            radius = 10.dp.value
                        )
                    }

                    path.close()
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(
                            width = 4.dp.value,
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .layoutId("toolbars")
                ) {
                    HorizontalFloatingToolbar(
                        expanded = true,
                        collapsedShadowElevation = FloatingToolbarDefaults.ContainerCollapsedElevationWithFab,
                        expandedShadowElevation = FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
                        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
                        modifier = Modifier
                            .padding(end = 10.dp)
                    ) {
                        IconButton(
                            onClick = { tryToReturnFromWindow(points, onCloseRequest) },
                            colors = IconButtonDefaults.iconButtonColors()
                        ) {
                            Icon(
                                painter = painterResource(resource = Res.drawable.close_icon),
                                contentDescription = "Close",
                            )
                        }

                        VerticalDivider(
                            thickness = 1.dp,
                            modifier = Modifier
                                .padding(
                                    start = 10.dp,
                                    end = 10.dp,
                                )
                                .height(48.dp),
                        )

                        IconButton(
                            onClick = {
                                if (model == "")
                                    registry.addModel(nameEditName, CustomShapeFactory(nameEditName, points))
                                else {
                                    // TODO: Make edit models function
                                }
                                tryToReturnFromWindow(points, onCloseRequest)
                            },
                            colors = IconButtonDefaults.iconButtonColors(),
                            enabled = points.isNotEmpty() && nameEditName.isNotEmpty(),
                        ) {
                            Icon(
                                painter = painterResource(resource = Res.drawable.save_project_icon),
                                contentDescription = "Save shape",
                            )
                        }
                    }

                    HorizontalFloatingToolbar(
                        expanded = true,
                        collapsedShadowElevation = FloatingToolbarDefaults.ContainerCollapsedElevationWithFab,
                        expandedShadowElevation = FloatingToolbarDefaults.ContainerExpandedElevationWithFab,
                        colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                    ) {
                        IconButton(
                            onClick = { selectedTool = if (selectedTool == 1) 0 else 1 },
                            colors = if (selectedTool == 1) IconButtonDefaults.filledIconButtonColors()
                                else IconButtonDefaults.iconButtonColors(),
                        ) {
                            Icon(
                                painter = painterResource(resource = Res.drawable.add_point_icon),
                                contentDescription = "Add tool",
                            )
                        }

                        IconButton(
                            onClick = { selectedTool = if (selectedTool == 2) 0 else 2 },
                            colors = if (selectedTool == 2) IconButtonDefaults.filledIconButtonColors()
                                else IconButtonDefaults.iconButtonColors(),
                        ) {
                            Icon(
                                painter = painterResource(resource = Res.drawable.move_tool_icon),
                                contentDescription = "Move tool",
                            )
                        }

                        VerticalDivider(
                            thickness = 1.dp,
                            modifier = Modifier
                                .padding(
                                    start = 10.dp,
                                    end = 10.dp,
                                )
                                .height(48.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        IconButton(
                            onClick = { showNameEdit = true },
                            colors = if (showNameEdit) IconButtonDefaults.filledIconButtonColors()
                                else IconButtonDefaults.iconButtonColors(),
                            modifier = Modifier
                                .onGloballyPositioned { position ->
                                    nameEditPosition = position.positionInRoot()
                                }
                        ) {
                            Icon(
                                painter = painterResource(resource = Res.drawable.fields_icon),
                                contentDescription = "Rename object",
                            )
                        }
                    }
                }
            }

            FloatingEdit(
                show = showNameEdit,
                registry = registry,
                currentName = nameEditName,
                selfShape = registry.getModel(nameEditName),
                offset = nameEditPosition,
                onNameEnter = {
                    nameEditName = it
                    showNameEdit = false
                },
            )
        }
    }
}

fun tryToReturnFromWindow(points: MutableList<GEditorShapePoint>, onCloseRequest: () -> Unit) {
    onCloseRequest.invoke()
}