package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SignalDirection
import com.example.data.TraceData
import com.example.data.TraceGroup
import com.example.data.TraceNode
import com.example.data.TraceWire
import com.example.data.WiringData
import com.example.ui.components.WireSwatch
import com.example.ui.theme.BlueprintBlue
import com.example.ui.theme.CautionBorderColor
import com.example.ui.theme.CautionTint
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.WireColorMap
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private sealed class TraceSelection {
    data class Wire(val wireId: String) : TraceSelection()
    data class Pin(val pinNumber: Int) : TraceSelection()
    data class Node(val nodeId: String) : TraceSelection()
}

private data class TraceLayout(
    val canvasHeightPx: Float,
    val ecuFrameRect: Rect,
    val pinRects: Map<Int, Rect>,
    val nodeRects: Map<String, Rect>,
    val wirePaths: Map<String, List<Offset>>
)

private val BlueprintCanvasBg = Color(0xFF0A1120)
private val BlueprintGridDot = Color(0xFF1E2D45)
private val EcuHousingBg = Color(0xFF142033)
private val BlackWireOutline = Color(0xFF94A3B8)

@Composable
fun InteractiveTraceView(
    onOpenPinDetails: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGroup by remember { mutableStateOf(TraceGroup.C16) }
    var colorFilter by remember { mutableStateOf<String?>(null) }
    var busFilter by remember { mutableStateOf<SignalDirection?>(null) }
    var selection by remember { mutableStateOf<TraceSelection?>(null) }

    val wires = remember(activeGroup) { TraceData.wiresForGroup(activeGroup) }
    val nodes = remember(activeGroup) { TraceData.nodesForGroup(activeGroup) }
    val pinNumbers = remember(activeGroup) { TraceData.pinNumbersForGroup(activeGroup) }
    val availableColors = remember(wires) { wires.map { it.wireColor }.distinct().sorted() }

    val duplicatePinsForColor: List<Int> = remember(colorFilter) {
        if (colorFilter == null) {
            emptyList()
        } else {
            WiringData.pins.values
                .filter { it.wireColor == colorFilter }
                .map { it.number }
                .sorted()
        }
    }

    val highlightedWireIds: Set<String> = remember(selection, colorFilter, busFilter, wires) {
        when (val sel = selection) {
            is TraceSelection.Wire -> setOf(sel.wireId)
            is TraceSelection.Pin -> wires.filter { it.pinNumber == sel.pinNumber }.map { it.id }.toSet()
            is TraceSelection.Node -> wires.filter { it.nodeId == sel.nodeId }.map { it.id }.toSet()
            null -> {
                when {
                    busFilter != null -> wires.filter { it.direction == busFilter }.map { it.id }.toSet()
                    colorFilter != null -> wires.filter { it.wireColor == colorFilter }.map { it.id }.toSet()
                    else -> emptySet()
                }
            }
        }
    }

    val highlightedPins: Set<Int> = remember(selection, highlightedWireIds, wires) {
        when (val sel = selection) {
            is TraceSelection.Pin -> setOf(sel.pinNumber)
            else -> wires.filter { it.id in highlightedWireIds }.map { it.pinNumber }.toSet()
        }
    }

    val highlightedNodes: Set<String> = remember(selection, highlightedWireIds, wires) {
        when (val sel = selection) {
            is TraceSelection.Node -> setOf(sel.nodeId)
            else -> wires.filter { it.id in highlightedWireIds }.map { it.nodeId }.toSet()
        }
    }

    val hasSelection = selection != null || colorFilter != null || busFilter != null

    val infiniteTransition = rememberInfiniteTransition(label = "wire_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_progress"
    )

    val density = LocalDensity.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Connector group filter chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TraceGroup.entries.forEach { group ->
                val isSelected = activeGroup == group
                OutlinedButton(
                    onClick = {
                        activeGroup = group
                        colorFilter = null
                        busFilter = null
                        selection = null
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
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
                        .testTag("trace_group_${group.name.lowercase()}")
                ) {
                    Text(
                        text = group.label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick common bus highlight buttons (+12V Power / Grounds)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val powerActive = busFilter == SignalDirection.POWER
            OutlinedButton(
                onClick = {
                    if (powerActive) {
                        busFilter = null
                    } else {
                        activeGroup = TraceGroup.ALL
                        colorFilter = null
                        selection = null
                        busFilter = SignalDirection.POWER
                    }
                },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (powerActive) CautionBorderColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface,
                    contentColor = if (powerActive) CautionBorderColor else MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(
                    width = if (powerActive) 1.5.dp else 1.dp,
                    color = if (powerActive) CautionBorderColor else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("trace_bus_power")
            ) {
                Text(
                    text = "⚡ " + stringResource(R.string.trace_bus_power),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }

            val groundActive = busFilter == SignalDirection.GROUND
            OutlinedButton(
                onClick = {
                    if (groundActive) {
                        busFilter = null
                    } else {
                        activeGroup = TraceGroup.ALL
                        colorFilter = null
                        selection = null
                        busFilter = SignalDirection.GROUND
                    }
                },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (groundActive) BlueprintBlue.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface,
                    contentColor = if (groundActive) BlueprintBlue else MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(
                    width = if (groundActive) 1.5.dp else 1.dp,
                    color = if (groundActive) BlueprintBlue else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("trace_bus_ground")
            ) {
                Text(
                    text = "⊥ " + stringResource(R.string.trace_bus_ground),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
            }
        }

        // Wire color filter bar (highlights matching insulation codes & warns on duplicates)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val allActive = colorFilter == null && busFilter == null
            OutlinedButton(
                onClick = {
                    colorFilter = null
                    busFilter = null
                    selection = null
                },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (allActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                    contentColor = if (allActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                border = BorderStroke(1.dp, if (allActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                modifier = Modifier.heightIn(min = 48.dp).testTag("trace_color_all")
            ) {
                Text(
                    text = stringResource(R.string.trace_color_filter_all),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }

            availableColors.forEach { code ->
                val active = colorFilter == code
                OutlinedButton(
                    onClick = {
                        colorFilter = if (active) null else code
                        busFilter = null
                        selection = null
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("trace_color_$code")
                ) {
                    WireSwatch(
                        colorCode = code,
                        cornerRadius = 2.dp,
                        modifier = Modifier.width(20.dp).height(9.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = code,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
        }

        if (colorFilter != null && duplicatePinsForColor.size > 1) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("trace_duplicate_warning"),
                shape = RoundedCornerShape(8.dp),
                color = CautionTint,
                border = BorderStroke(1.dp, CautionBorderColor.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = CautionBorderColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(
                            R.string.trace_same_color_warning,
                            colorFilter.orEmpty(),
                            duplicatePinsForColor.joinToString(", ")
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Interactive Blueprint Vector Schematic
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(BlueprintCanvasBg)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .testTag("interactive_trace_canvas")
        ) {
            val widthPx = with(density) { maxWidth.toPx() }
            val layout = remember(widthPx, density.density, pinNumbers, nodes, wires) {
                computeTraceLayout(
                    canvasWidth = widthPx,
                    density = density.density,
                    pinNumbers = pinNumbers,
                    nodes = nodes,
                    wires = wires
                )
            }
            val heightDp = with(density) { layout.canvasHeightPx.toDp() }
            val wireHitRadiusPx = with(density) { 20.dp.toPx() }
            val ecuLabel = stringResource(R.string.trace_ecu_title)

            val pinTextPaint = remember(density.density) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.parseColor("#F8FAFC")
                    textSize = 12f * density.density
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
            }
            val headerPaint = remember(density.density) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.parseColor("#9FB0C6")
                    textSize = 11f * density.density
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
            }
            val nodeCodePaint = remember(density.density) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.parseColor("#F8FAFC")
                    textSize = 11.5f * density.density
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.LEFT
                }
            }
            val nodeTitlePaint = remember(density.density) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.parseColor("#9FB0C6")
                    textSize = 10f * density.density
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    textAlign = Paint.Align.LEFT
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .pointerInput(layout, wires) {
                        detectTapGestures { tapOffset ->
                            // 1. Hit-test ECU pins on left
                            val hitPin = layout.pinRects.entries.firstOrNull { (_, rect) ->
                                rect.inflate(with(density) { 4.dp.toPx() }).contains(tapOffset)
                            }?.key
                            if (hitPin != null) {
                                selection = if (selection == TraceSelection.Pin(hitPin)) {
                                    null
                                } else {
                                    TraceSelection.Pin(hitPin)
                                }
                                return@detectTapGestures
                            }

                            // 2. Hit-test component nodes on right
                            val hitNode = layout.nodeRects.entries.firstOrNull { (_, rect) ->
                                rect.inflate(with(density) { 4.dp.toPx() }).contains(tapOffset)
                            }?.key
                            if (hitNode != null) {
                                selection = if (selection == TraceSelection.Node(hitNode)) {
                                    null
                                } else {
                                    TraceSelection.Node(hitNode)
                                }
                                return@detectTapGestures
                            }

                            // 3. Hit-test closest wire polyline
                            var bestWireId: String? = null
                            var bestDist = wireHitRadiusPx
                            layout.wirePaths.forEach { (wireId, points) ->
                                val d = distanceToPolyline(tapOffset, points)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestWireId = wireId
                                }
                            }
                            val pickedWireId = bestWireId
                            selection = when {
                                pickedWireId == null -> null
                                selection == TraceSelection.Wire(pickedWireId) -> null
                                else -> TraceSelection.Wire(pickedWireId)
                            }
                        }
                    }
            ) {
                val dp = density.density
                drawBlueprintGrid(spacingPx = 22f * dp)

                // ECU housing container on left
                drawRoundRect(
                    color = EcuHousingBg,
                    topLeft = layout.ecuFrameRect.topLeft,
                    size = layout.ecuFrameRect.size,
                    cornerRadius = CornerRadius(10f * dp, 10f * dp)
                )
                drawRoundRect(
                    color = SlateOutline,
                    topLeft = layout.ecuFrameRect.topLeft,
                    size = layout.ecuFrameRect.size,
                    cornerRadius = CornerRadius(10f * dp, 10f * dp),
                    style = Stroke(width = 1.2f * dp)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    ecuLabel,
                    layout.ecuFrameRect.center.x,
                    layout.ecuFrameRect.top + 17f * dp,
                    headerPaint
                )

                // Draw non-highlighted wires first so highlighted glow always sits on top
                val dimmedWires = wires.filter { hasSelection && it.id !in highlightedWireIds }
                val activeWires = wires.filter { !hasSelection || it.id in highlightedWireIds }

                dimmedWires.forEach { wire ->
                    val points = layout.wirePaths[wire.id] ?: return@forEach
                    drawTraceWire(
                        wire = wire,
                        points = points,
                        dp = dp,
                        alpha = 0.14f,
                        highlighted = false,
                        pulseProgress = 0f
                    )
                }

                activeWires.forEach { wire ->
                    val points = layout.wirePaths[wire.id] ?: return@forEach
                    drawTraceWire(
                        wire = wire,
                        points = points,
                        dp = dp,
                        alpha = 1f,
                        highlighted = hasSelection && wire.id in highlightedWireIds,
                        pulseProgress = pulseProgress
                    )
                }

                // Draw ECU pin terminals on left
                pinNumbers.forEach { pinNumber ->
                    val rect = layout.pinRects[pinNumber] ?: return@forEach
                    val isHighlighted = pinNumber in highlightedPins
                    val alpha = if (hasSelection && !isHighlighted) 0.35f else 1f
                    val pinWireColor = WiringData.pins[pinNumber]?.wireColor ?: "B"
                    val primaryColor = WireColorMap[pinWireColor.split("/").first()] ?: Color.Gray

                    drawRoundRect(
                        color = if (isHighlighted) BlueprintBlue.copy(alpha = 0.35f) else SlateSurface.copy(alpha = alpha),
                        topLeft = rect.topLeft,
                        size = rect.size,
                        cornerRadius = CornerRadius(6f * dp, 6f * dp)
                    )
                    drawRoundRect(
                        color = if (isHighlighted) BlueprintBlue else SlateOutline.copy(alpha = alpha),
                        topLeft = rect.topLeft,
                        size = rect.size,
                        cornerRadius = CornerRadius(6f * dp, 6f * dp),
                        style = Stroke(width = if (isHighlighted) 2f * dp else 1f * dp)
                    )

                    // Terminal pin dot on right edge connecting to wire
                    drawCircle(
                        color = primaryColor.copy(alpha = alpha),
                        radius = 3.5f * dp,
                        center = Offset(rect.right, rect.center.y)
                    )
                    drawCircle(
                        color = BlackWireOutline.copy(alpha = alpha),
                        radius = 3.5f * dp,
                        center = Offset(rect.right, rect.center.y),
                        style = Stroke(width = 0.9f * dp)
                    )

                    pinTextPaint.alpha = (alpha * 255).toInt()
                    val textY = rect.center.y - (pinTextPaint.descent() + pinTextPaint.ascent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(
                        pinNumber.toString(),
                        rect.center.x - 2f * dp,
                        textY,
                        pinTextPaint
                    )
                }

                // Draw component node cards on right
                nodes.forEach { node ->
                    val rect = layout.nodeRects[node.id] ?: return@forEach
                    val isHighlighted = node.id in highlightedNodes
                    val alpha = if (hasSelection && !isHighlighted) 0.32f else 1f

                    drawRoundRect(
                        color = if (isHighlighted) BlueprintBlue.copy(alpha = 0.25f) else SlateSurface.copy(alpha = alpha),
                        topLeft = rect.topLeft,
                        size = rect.size,
                        cornerRadius = CornerRadius(8f * dp, 8f * dp)
                    )
                    drawRoundRect(
                        color = if (isHighlighted) BlueprintBlue else SlateOutline.copy(alpha = alpha),
                        topLeft = rect.topLeft,
                        size = rect.size,
                        cornerRadius = CornerRadius(8f * dp, 8f * dp),
                        style = Stroke(width = if (isHighlighted) 2f * dp else 1f * dp)
                    )

                    nodeCodePaint.alpha = (alpha * 255).toInt()
                    nodeTitlePaint.alpha = (alpha * 255).toInt()

                    val padX = 9f * dp
                    val maxTitleChars = max(12, ((rect.width - padX * 2f) / (5.6f * dp)).toInt())
                    val trimmedTitle = if (node.title.length > maxTitleChars) {
                        node.title.take(maxTitleChars - 1).trimEnd() + "…"
                    } else {
                        node.title
                    }

                    drawContext.canvas.nativeCanvas.drawText(
                        node.code,
                        rect.left + padX,
                        rect.center.y - 3f * dp,
                        nodeCodePaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        trimmedTitle,
                        rect.left + padX,
                        rect.center.y + 11f * dp,
                        nodeTitlePaint
                    )

                    // Left connection terminal dots for each wire entering this node
                    val nodeWires = wires.filter { it.nodeId == node.id }
                    nodeWires.forEach { w ->
                        val pts = layout.wirePaths[w.id] ?: return@forEach
                        val endPt = pts.lastOrNull() ?: return@forEach
                        val wireColor = WireColorMap[w.wireColor.split("/").first()] ?: Color.Gray
                        val wAlpha = if (hasSelection && w.id !in highlightedWireIds) 0.2f else 1f
                        drawCircle(
                            color = wireColor.copy(alpha = wAlpha),
                            radius = 3.2f * dp,
                            center = endPt
                        )
                        drawCircle(
                            color = BlackWireOutline.copy(alpha = wAlpha),
                            radius = 3.2f * dp,
                            center = endPt,
                            style = Stroke(width = 0.8f * dp)
                        )
                    }
                }
            }
        }

        // Dynamic callout card showing who goes where
        TraceSelectionCard(
            selection = selection,
            selectedWires = wires.filter { it.id in highlightedWireIds },
            onOpenPinDetails = onOpenPinDetails,
            onClear = { selection = null }
        )
    }
}

@Composable
private fun TraceSelectionCard(
    selection: TraceSelection?,
    selectedWires: List<TraceWire>,
    onOpenPinDetails: (Int) -> Unit,
    onClear: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trace_info_card"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selection != null) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        AnimatedContent(
            targetState = selection to selectedWires,
            transitionSpec = {
                fadeIn(tween(150)) togetherWith fadeOut(tween(100))
            },
            label = "trace_info_transition"
        ) { (sel, wires) ->
            if (sel == null || wires.isEmpty()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.trace_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val primaryWire = wires.first()
                val primaryPinInfo = WiringData.pins[primaryWire.pinNumber]
                val titleText = when (sel) {
                    is TraceSelection.Wire -> {
                        val node = TraceData.nodeById[primaryWire.nodeId]
                        "ЭБУ ${primaryWire.pinNumber} ${primaryWire.direction.symbol} ${node?.code ?: ""}"
                    }
                    is TraceSelection.Pin -> {
                        "Контакт ЭБУ ${sel.pinNumber} (${stringResource(R.string.trace_multi_branch, wires.size)})"
                    }
                    is TraceSelection.Node -> {
                        val node = TraceData.nodeById[sel.nodeId]
                        "${node?.code ?: ""} · ${node?.title ?: ""}"
                    }
                }

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = onClear,
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("trace_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.trace_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.trace_clear),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))

                    // List every highlighted branch cleanly
                    wires.forEach { wire ->
                        val node = TraceData.nodeById[wire.nodeId]
                        val colorRu = TraceData.wireColorDescription(wire.wireColor)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ЭБУ ${wire.pinNumber}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = wire.direction.symbol,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = node?.code ?: "",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = wire.direction.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WireSwatch(
                                    colorCode = wire.wireColor,
                                    cornerRadius = 2.dp,
                                    modifier = Modifier
                                        .width(32.dp)
                                        .height(11.dp)
                                )
                                Text(
                                    text = "${wire.wireColor} · $colorRu",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = "${wire.signalLabel}${node?.let { " (${it.title})" } ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Show diagnostic check for single pin/wire focus
                    if (wires.map { it.pinNumber }.distinct().size == 1 && primaryPinInfo != null) {
                        Text(
                            text = stringResource(R.string.pin_connectors_format, primaryPinInfo.connectors),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = primaryPinInfo.checkInstruction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Quick jump buttons for unique linked pins
                    val uniquePins = wires.map { it.pinNumber }.distinct()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uniquePins.take(2).forEach { pinNumber ->
                            OutlinedButton(
                                onClick = { onOpenPinDetails(pinNumber) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("trace_open_pin_$pinNumber")
                            ) {
                                Text(
                                    text = stringResource(R.string.trace_open_pin, pinNumber),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun computeTraceLayout(
    canvasWidth: Float,
    density: Float,
    pinNumbers: List<Int>,
    nodes: List<TraceNode>,
    wires: List<TraceWire>
): TraceLayout {
    val padH = 10f * density
    val topHeaderY = 30f * density
    val bottomPad = 14f * density

    val ecuWidth = (58f * density).coerceAtMost(canvasWidth * 0.22f)
    val nodeWidth = (138f * density).coerceAtMost(canvasWidth * 0.42f)
    val ecuLeft = padH
    val nodeRight = canvasWidth - padH
    val nodeLeft = nodeRight - nodeWidth

    val pinRowHeight = 32f * density
    val pinGap = 8f * density
    val nodeRowHeight = 38f * density
    val nodeGap = 9f * density

    val totalPinHeight = pinNumbers.size * pinRowHeight + max(0, pinNumbers.size - 1) * pinGap
    val totalNodeHeight = nodes.size * nodeRowHeight + max(0, nodes.size - 1) * nodeGap
    val contentHeight = max(totalPinHeight, totalNodeHeight)
    val canvasHeight = topHeaderY + 12f * density + contentHeight + bottomPad

    val pinStartY = topHeaderY + 12f * density + (contentHeight - totalPinHeight) / 2f
    val nodeStartY = topHeaderY + 12f * density + (contentHeight - totalNodeHeight) / 2f

    val ecuFrameRect = Rect(
        left = ecuLeft,
        top = 8f * density,
        right = ecuLeft + ecuWidth,
        bottom = canvasHeight - 8f * density
    )

    val pinRects = LinkedHashMap<Int, Rect>()
    pinNumbers.forEachIndexed { idx, pin ->
        val top = pinStartY + idx * (pinRowHeight + pinGap)
        pinRects[pin] = Rect(
            left = ecuLeft + 7f * density,
            top = top,
            right = ecuLeft + ecuWidth - 7f * density,
            bottom = top + pinRowHeight
        )
    }

    val nodeRects = LinkedHashMap<String, Rect>()
    nodes.forEachIndexed { idx, node ->
        val top = nodeStartY + idx * (nodeRowHeight + nodeGap)
        nodeRects[node.id] = Rect(
            left = nodeLeft,
            top = top,
            right = nodeRight,
            bottom = top + nodeRowHeight
        )
    }

    // Stagger vertical routing lanes cleanly in the channel between ECU and nodes
    val channelLeft = ecuFrameRect.right + 14f * density
    val channelRight = nodeLeft - 14f * density
    val channelSpan = max(20f * density, channelRight - channelLeft)

    val wiresByNode = wires.groupBy { it.nodeId }
    val wiresByPin = wires.groupBy { it.pinNumber }
    val wirePaths = LinkedHashMap<String, List<Offset>>()

    wires.forEachIndexed { index, wire ->
        val pinRect = pinRects[wire.pinNumber] ?: return@forEachIndexed
        val nodeRect = nodeRects[wire.nodeId] ?: return@forEachIndexed

        val pinSiblings = wiresByPin[wire.pinNumber].orEmpty()
        val pinSlot = pinSiblings.indexOf(wire).coerceAtLeast(0)
        val startY = spreadOffsetY(pinRect, pinSlot, pinSiblings.size, 8f * density)

        val nodeSiblings = wiresByNode[wire.nodeId].orEmpty()
        val nodeSlot = nodeSiblings.indexOf(wire).coerceAtLeast(0)
        val endY = spreadOffsetY(nodeRect, nodeSlot, nodeSiblings.size, 10f * density)

        val laneFraction = if (wires.size <= 1) 0.5f else index.toFloat() / (wires.size - 1).toFloat()
        val laneX = channelLeft + laneFraction * channelSpan

        val start = Offset(pinRect.right, startY)
        val end = Offset(nodeRect.left, endY)
        wirePaths[wire.id] = if (kotlin.math.abs(start.y - end.y) < 1f) {
            listOf(start, end)
        } else {
            listOf(
                start,
                Offset(laneX, start.y),
                Offset(laneX, end.y),
                end
            )
        }
    }

    return TraceLayout(
        canvasHeightPx = canvasHeight,
        ecuFrameRect = ecuFrameRect,
        pinRects = pinRects,
        nodeRects = nodeRects,
        wirePaths = wirePaths
    )
}

private fun spreadOffsetY(rect: Rect, slot: Int, count: Int, maxSpread: Float): Float {
    if (count <= 1) return rect.center.y
    val totalSpread = min(maxSpread * (count - 1), rect.height * 0.56f)
    val startY = rect.center.y - totalSpread / 2f
    return startY + totalSpread * (slot.toFloat() / (count - 1).toFloat())
}

private fun DrawScope.drawBlueprintGrid(spacingPx: Float) {
    var x = spacingPx / 2f
    while (x < size.width) {
        var y = spacingPx / 2f
        while (y < size.height) {
            drawCircle(color = BlueprintGridDot, radius = 1.2f, center = Offset(x, y))
            y += spacingPx
        }
        x += spacingPx
    }
}

private fun DrawScope.drawTraceWire(
    wire: TraceWire,
    points: List<Offset>,
    dp: Float,
    alpha: Float,
    highlighted: Boolean,
    pulseProgress: Float
) {
    if (points.size < 2) return
    val colorParts = wire.wireColor.split("/")
    val primaryColor = WireColorMap[colorParts.firstOrNull()] ?: Color.Gray
    val stripeColor = colorParts.getOrNull(1)?.let { WireColorMap[it] }

    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }

    val coreWidth = (if (highlighted) 4.4f else 2.6f) * dp
    val casingWidth = coreWidth + 2.2f * dp
    val cornerRadiusEffect = PathEffect.cornerPathEffect(6f * dp)

    // Glowing halo on active trace
    if (highlighted) {
        val glowColor = if (colorParts.firstOrNull() == "B") BlueprintBlue else primaryColor
        drawPath(
            path = path,
            color = glowColor.copy(alpha = 0.42f),
            style = Stroke(
                width = coreWidth + 8f * dp,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = cornerRadiusEffect
            )
        )
    }

    // Crisp outer casing so black/white wires pop against dark blueprint canvas
    val casingColor = if (colorParts.firstOrNull() == "B") BlackWireOutline else BlueprintCanvasBg
    drawPath(
        path = path,
        color = casingColor.copy(alpha = alpha * if (colorParts.firstOrNull() == "B") 0.85f else 0.9f),
        style = Stroke(
            width = casingWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = cornerRadiusEffect
        )
    )

    // Primary insulation color
    drawPath(
        path = path,
        color = primaryColor.copy(alpha = alpha),
        style = Stroke(
            width = coreWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = cornerRadiusEffect
        )
    )

    // Optional stripe dashes matching factory two-tone insulation code
    if (stripeColor != null) {
        drawPath(
            path = path,
            color = stripeColor.copy(alpha = alpha),
            style = Stroke(
                width = coreWidth * 0.72f,
                cap = StrokeCap.Butt,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.chainPathEffect(
                    PathEffect.dashPathEffect(floatArrayOf(9f * dp, 9f * dp), 0f),
                    cornerRadiusEffect
                )
            )
        )
    }

    // Animated flowing pulse dots indicating signal direction when highlighted
    if (highlighted) {
        val orderedPoints = if (wire.direction == SignalDirection.INPUT) {
            points.reversed()
        } else {
            points
        }
        val dotCount = 2
        val dotColor = if (colorParts.firstOrNull() == "W") BlueprintBlue else Color.White
        repeat(dotCount) { i ->
            val t = (pulseProgress + i.toFloat() / dotCount) % 1f
            val pos = samplePolyline(orderedPoints, t)
            drawCircle(
                color = dotColor.copy(alpha = 0.95f),
                radius = 4.2f * dp,
                center = pos
            )
            drawCircle(
                color = BlueprintBlue.copy(alpha = 0.55f),
                radius = 7.2f * dp,
                center = pos
            )
        }
    }
}

private fun samplePolyline(points: List<Offset>, fraction: Float): Offset {
    if (points.size < 2) return points.firstOrNull() ?: Offset.Zero
    val lengths = FloatArray(points.size - 1)
    var total = 0f
    for (i in 0 until points.size - 1) {
        val len = hypot(points[i + 1].x - points[i].x, points[i + 1].y - points[i].y)
        lengths[i] = len
        total += len
    }
    if (total <= 0f) return points.first()
    var target = fraction.coerceIn(0f, 1f) * total
    for (i in lengths.indices) {
        val seg = lengths[i]
        if (target <= seg || i == lengths.lastIndex) {
            val localT = if (seg <= 0f) 0f else (target / seg).coerceIn(0f, 1f)
            return Offset(
                x = points[i].x + (points[i + 1].x - points[i].x) * localT,
                y = points[i].y + (points[i + 1].y - points[i].y) * localT
            )
        }
        target -= seg
    }
    return points.last()
}

private fun distanceToPolyline(point: Offset, polyline: List<Offset>): Float {
    if (polyline.size < 2) return Float.MAX_VALUE
    var minDist = Float.MAX_VALUE
    for (i in 0 until polyline.size - 1) {
        val d = distanceToSegment(point, polyline[i], polyline[i + 1])
        if (d < minDist) minDist = d
    }
    return minDist
}

private fun distanceToSegment(p: Offset, a: Offset, b: Offset): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.0001f) return hypot(p.x - a.x, p.y - a.y)
    val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lenSq).coerceIn(0f, 1f)
    val projX = a.x + t * dx
    val projY = a.y + t * dy
    return hypot(p.x - projX, p.y - projY)
}
