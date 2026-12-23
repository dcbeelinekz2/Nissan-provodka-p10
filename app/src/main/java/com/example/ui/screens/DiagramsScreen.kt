package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WiringData
import com.example.ui.components.WireSwatch
import com.example.ui.theme.DiagramPaper
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagramsScreen(
    selectedDiagramIndex: Int,
    zoomPercent: Int,
    onSelectDiagram: (Int) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomChange: (Int) -> Unit,
    onOpenPinDetails: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showInteractiveTrace by remember { mutableStateOf(true) }
    val safeIndex = selectedDiagramIndex.coerceIn(0, WiringData.diagrams.lastIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Primary mode button: Interactive vector wire trace schematic
        OutlinedButton(
            onClick = { showInteractiveTrace = true },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (showInteractiveTrace) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (showInteractiveTrace) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (showInteractiveTrace) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("diagram_tab_trace")
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountTree,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.diagram_trace),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }

        // Factory high-contrast scan selector row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WiringData.diagrams.forEachIndexed { index, item ->
                val isSelected = !showInteractiveTrace && index == safeIndex
                OutlinedButton(
                    onClick = {
                        showInteractiveTrace = false
                        onSelectDiagram(index)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("diagram_tab_${item.id}")
                ) {
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showInteractiveTrace) {
            InteractiveTraceView(
                onOpenPinDetails = onOpenPinDetails
            )
        } else {
            FactoryScanViewer(
                safeIndex = safeIndex,
                zoomPercent = zoomPercent,
                onZoomIn = onZoomIn,
                onZoomOut = onZoomOut,
                onZoomChange = onZoomChange
            )
        }

        // Wire color legend card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.diagram_color_legend),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WiringData.colorLegend.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            WireSwatch(
                                colorCode = item.code,
                                cornerRadius = 2.dp,
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(10.dp)
                            )
                            Text(
                                text = item.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FactoryScanViewer(
    safeIndex: Int,
    zoomPercent: Int,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomChange: (Int) -> Unit
) {
    val diagram = WiringData.diagrams[safeIndex]
    val diagramLabel = stringResource(diagram.labelRes)
    val painter = painterResource(diagram.drawableRes)
    val intrinsic = painter.intrinsicSize
    val imageAspect = if (intrinsic.width > 0f && intrinsic.height > 0f) {
        intrinsic.width / intrinsic.height
    } else {
        4f / 3f
    }

    var panOffset by remember(safeIndex) { mutableStateOf(Offset.Zero) }
    var liveScale by remember(safeIndex) { mutableFloatStateOf(zoomPercent / 100f) }

    LaunchedEffect(zoomPercent) {
        liveScale = zoomPercent / 100f
        if (zoomPercent <= 100) {
            panOffset = Offset.Zero
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Zoom toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onZoomOut,
                enabled = zoomPercent > 100,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("diagram_zoom_out_button")
            ) {
                Text(
                    text = stringResource(R.string.diagram_zoom_out),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.diagram_zoom_percent, zoomPercent),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("diagram_zoom_label")
                    )
                }
            }

            OutlinedButton(
                onClick = onZoomIn,
                enabled = zoomPercent < 500,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("diagram_zoom_in_button")
            ) {
                Text(
                    text = stringResource(R.string.diagram_zoom_in),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
        }

        // White zoomable & pannable factory diagram canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(DiagramPaper)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .testTag("diagram_viewport")
        ) {
            val density = LocalDensity.current
            val viewportWidthPx = with(density) { maxWidth.toPx() }
            val viewportHeightPx = with(density) { maxHeight.toPx() }

            Image(
                painter = painter,
                contentDescription = stringResource(R.string.diagram_image_cd, diagramLabel),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspect)
                    .align(Alignment.Center)
                    .pointerInput(safeIndex) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newScale = (liveScale * gestureZoom).coerceIn(1f, 5f)
                            liveScale = newScale
                            val roundedZoom = (newScale * 100f).roundToInt().coerceIn(100, 500)
                            if (roundedZoom != zoomPercent) {
                                onZoomChange(roundedZoom)
                            }
                            val contentW = viewportWidthPx * newScale
                            val contentH = (viewportWidthPx / imageAspect) * newScale
                            val maxOffsetX = max(0f, (contentW - viewportWidthPx) / 2f)
                            val maxOffsetY = max(0f, (contentH - viewportHeightPx) / 2f)
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxOffsetX, maxOffsetX),
                                y = (panOffset.y + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                            )
                        }
                    }
                    .graphicsLayer {
                        val contentW = viewportWidthPx * liveScale
                        val contentH = (viewportWidthPx / imageAspect) * liveScale
                        val maxOffsetX = max(0f, (contentW - viewportWidthPx) / 2f)
                        val maxOffsetY = max(0f, (contentH - viewportHeightPx) / 2f)
                        scaleX = liveScale
                        scaleY = liveScale
                        translationX = panOffset.x.coerceIn(-maxOffsetX, maxOffsetX)
                        translationY = panOffset.y.coerceIn(-maxOffsetY, maxOffsetY)
                    }
            )
        }
    }
}
