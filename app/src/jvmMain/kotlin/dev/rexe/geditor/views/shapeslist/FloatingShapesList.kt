package dev.rexe.geditor.views.shapeslist

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import dev.rexe.geditor.shapes.ShapeFactoriesRegistry
import geditor.app.generated.resources.Res
import geditor.app.generated.resources.add_icon
import geditor.app.generated.resources.shapes_icon
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingShapesList(
    show: Boolean,
    registry: ShapeFactoriesRegistry,
    selectedShape: String,
    modifier: Modifier = Modifier,
    offset: IntOffset,
    width: Dp = 320.dp,
    onShapeSelect: (String) -> Unit,
    onModelCreationRequired: (String) -> Unit,
) {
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
                    // FIXME: Scrolls
                    LazyColumn(
                        modifier = Modifier.padding(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(
                            items = registry.getNonStandardModels(),
                            key = { it.getName() },
                        ) { item ->
                            Card (
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = if (selectedShape == item.getName()) MaterialTheme.colorScheme.surfaceVariant
                                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                                elevation = CardDefaults.elevatedCardElevation(),
                                onClick = {
                                    onShapeSelect(item.getName())
                                }
                            ) {
                                Row {
                                    Icon(
                                        painter = painterResource(resource = Res.drawable.shapes_icon),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(
                                                top = 10.dp,
                                                start = 10.dp,
                                                bottom = 10.dp,
                                                end = 0.dp,
                                            )
                                    )

                                    Text(
                                        text = item.getName(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Card (
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                                elevation = CardDefaults.elevatedCardElevation(),
                                onClick = {
                                    onModelCreationRequired("")
                                }
                            ) {
                                Row (
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                ) {
                                    Icon(
                                        painter = painterResource(resource = Res.drawable.add_icon),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(
                                                top = 10.dp,
                                                start = 10.dp,
                                                bottom = 10.dp,
                                                end = 0.dp,
                                            )
                                    )

                                    Text(
                                        text = "Add",
                                        modifier = Modifier
                                            .padding(10.dp),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}