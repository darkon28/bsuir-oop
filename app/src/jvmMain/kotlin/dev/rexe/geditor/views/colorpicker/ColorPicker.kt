package dev.rexe.geditor.views.colorpicker

import androidx.compose.animation.*
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import dev.rexe.geditor.getBlueSliderColors
import dev.rexe.geditor.getGreenSliderColors
import dev.rexe.geditor.getRedSliderColors
import dev.rexe.geditor.plugins.editor.GEditorColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPicker(
    show: Boolean,
    color: GEditorColor,
    onColorChanged: (GEditorColor) -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset.Zero,
    width: Dp = 320.dp,
) {
    var redSliderValue by remember { mutableStateOf(color.red) }
    var greenSliderValue by remember { mutableStateOf(color.green) }
    var blueSliderValue by remember { mutableStateOf(color.blue) }

    MaterialTheme {
        Popup (
            offset = IntOffset( offset.x - (width.value.toInt() / 6 * 5), offset.y - 660.dp.value.toInt() ),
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
                        .height(320.dp)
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
                    Card (
                        modifier = Modifier
                            .width(width - 20.dp)
                            .height(90.dp)
                            .padding(
                                horizontal = 20.dp,
                                vertical = 20.dp
                            ),
                        colors = CardColors(
                            containerColor = Color(redSliderValue.toFloat() / 255f, greenSliderValue.toFloat() / 255f, blueSliderValue.toFloat() / 255f, 1f),
                            contentColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = Color.Transparent,
                        )
                    ) {}

                    Slider(
                        value = redSliderValue.toFloat(),
                        valueRange = 0f..255f,
                        onValueChange = {
                            redSliderValue = it.toDouble()
                            onColorChanged(GEditorColor(redSliderValue / 255.0, greenSliderValue / 255.0, blueSliderValue / 255.0, 1.0))
                        },
                        modifier = Modifier
                            .padding(
                                horizontal = 20.dp,
                                vertical = 10.dp
                            ),
                        colors = getRedSliderColors(),
                    )

                    Slider(
                        value = greenSliderValue.toFloat(),
                        valueRange = 0f..255f,
                        onValueChange = {
                            greenSliderValue = it.toDouble()
                            onColorChanged(GEditorColor(redSliderValue / 255.0, greenSliderValue / 255.0, blueSliderValue / 255.0, 1.0))
                        },
                        modifier = Modifier
                            .padding(
                                horizontal = 20.dp,
                                vertical = 10.dp
                            ),
                        colors = getGreenSliderColors(),
                    )

                    Slider(
                        value = blueSliderValue.toFloat(),
                        valueRange = 0f..255f,
                        onValueChange = {
                            blueSliderValue = it.toDouble()
                            onColorChanged(GEditorColor(redSliderValue / 255.0, greenSliderValue / 255.0, blueSliderValue / 255.0, 1.0))
                        },
                        modifier = Modifier
                            .padding(
                                horizontal = 20.dp,
                                vertical = 10.dp
                            ),
                        colors = getBlueSliderColors(),
                    )
                }
            }
        }
    }
}