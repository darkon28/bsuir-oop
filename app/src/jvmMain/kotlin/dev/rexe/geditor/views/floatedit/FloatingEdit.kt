package dev.rexe.geditor.views.floatedit

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import dev.rexe.geditor.plugins.editor.model.GEditorShapeModel
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import geditor.app.generated.resources.Res
import geditor.app.generated.resources.name_icon
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingEdit(
    show: Boolean,
    registry: ShapeFactoriesRegistry,
    currentName: String,
    selfShape: GEditorShapeModel? = null,
    modifier: Modifier = Modifier,
    offset: Offset,
    width: Dp = 320.dp,
    onNameEnter: (String) -> Unit,
) {
    var name by remember(currentName, show) { mutableStateOf(currentName) }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    MaterialTheme {
        Popup (
            offset = IntOffset( (offset.x - (width.value / 6 * 5)).toInt(), (offset.y - 420.dp.value).toInt() ),
            properties = PopupProperties(focusable = show)
        ) {
            AnimatedVisibility(
                visible = show,
                modifier = modifier,
                enter = scaleIn(
                    transformOrigin = TransformOrigin(0.5f, 1f),
                ) + fadeIn(),
                exit = scaleOut(
                    transformOrigin = TransformOrigin(0.5f, 1f),
                ) + fadeOut()
            ) {
                Card (
                    modifier = Modifier
                        .width(width)
                        .height(200.dp)
                        .padding(10.dp),
                    colors = CardDefaults.elevatedCardColors(),
                    elevation = CardDefaults.elevatedCardElevation(),
                    shape = RoundedCornerShape(
                        topStart = 32.dp,
                        topEnd = 32.dp,
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            label = { Text("Shape name") },
                            placeholder = { Text("MyBizarreShape") },
                            supportingText = {
                                Text(if (!isError) "Be original!" else errorMessage!!)
                            },
                            leadingIcon = { Icon(painter = painterResource(resource = Res.drawable.name_icon), contentDescription = null) },
                            value = name,
                            isError = isError,
                            onValueChange = {
                                name = it
                                isError = false
                                errorMessage = null
                            },
                            singleLine = true,
                            readOnly = false,
                        )

                        Button(
                            onClick = {
                                if ((registry.getModel(name) == null || registry.getModel(name) == selfShape) &&
                                    name.isNotEmpty())
                                    onNameEnter(name)
                                else if (name.isEmpty()) {
                                    isError = true
                                    errorMessage = "Field can't be empty!"
                                } else {
                                    isError = true
                                    errorMessage = "Shape with this name already exists!"
                                }
                            },
                            enabled = (registry.getModel(name) == null || registry.getModel(name) == selfShape) &&
                                    name.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Text(text = "Save")
                        }
                    }
                }
            }
        }
    }
}