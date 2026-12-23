package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ConnectorSpec
import com.example.data.PinInfo
import com.example.data.WiringData
import com.example.ui.components.WireSwatch
import com.example.ui.theme.CautionBorderColor
import com.example.ui.theme.CautionTint
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConnectorScreen(
    selectedPinNumber: Int?,
    scrollToInfoTrigger: Int,
    onPinSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val verticalScrollState = rememberScrollState()
    val infoBringIntoViewRequester = remember { BringIntoViewRequester() }

    LaunchedEffect(scrollToInfoTrigger) {
        if (scrollToInfoTrigger > 0) {
            infoBringIntoViewRequester.bringIntoView()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(verticalScrollState)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.connector_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        WiringData.connectors.forEach { spec ->
            ConnectorBlock(
                spec = spec,
                selectedPinNumber = selectedPinNumber,
                onPinSelected = onPinSelected
            )
        }

        PinDetailCard(
            pinInfo = selectedPinNumber?.let { WiringData.pins[it] },
            modifier = Modifier.bringIntoViewRequester(infoBringIntoViewRequester)
        )

        SafetyNoticeCard()

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ConnectorBlock(
    spec: ConnectorSpec,
    selectedPinNumber: Int?,
    onPinSelected: (Int) -> Unit
) {
    val rows = remember(spec) { spec.pins.chunked(spec.columns) }
    val title = stringResource(spec.titleRes)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "H.S.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        // Subtle latch tab silhouette mirroring factory H.S. connector housing
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(6.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                    )
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useHorizontalScroll = spec.columns >= 10 && maxWidth < 368.dp
            val containerShape = RoundedCornerShape(10.dp)
            val gridModifier = if (useHorizontalScroll) {
                Modifier
                    .fillMaxWidth()
                    .clip(containerShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, containerShape)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .clip(containerShape)
                    .border(1.dp, MaterialTheme.colorScheme.outline, containerShape)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f))
                    .padding(4.dp)
            }

            Column(
                modifier = gridModifier,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                rows.forEach { rowPins ->
                    Row(
                        modifier = if (useHorizontalScroll) Modifier else Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        rowPins.forEach { pinNumber ->
                            val pinInfo = WiringData.pins[pinNumber]
                            val isSelected = selectedPinNumber == pinNumber
                            PinCell(
                                pinNumber = pinNumber,
                                pinInfo = pinInfo,
                                isSelected = isSelected,
                                onClick = { onPinSelected(pinNumber) },
                                modifier = if (useHorizontalScroll) {
                                    Modifier.width(38.dp)
                                } else {
                                    Modifier.weight(1f)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinCell(
    pinNumber: Int,
    pinInfo: PinInfo?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = pinInfo != null
    val activeCd = if (pinInfo != null) {
        stringResource(R.string.pin_cd_active, pinNumber, pinInfo.title, pinInfo.wireColor)
    } else {
        stringResource(R.string.pin_cd_empty, pinNumber)
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isActive -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.outline
    }
    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = modifier
            .height(50.dp)
            .alpha(if (isActive) 1f else 0.32f)
            .clip(shape)
            .background(backgroundColor)
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .semantics {
                contentDescription = activeCd
                selected = isSelected
            }
            .testTag("pin_button_$pinNumber")
            .then(
                if (isActive) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 2.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = pinNumber.toString(),
                color = textColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (pinNumber >= 100) 11.sp else 12.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )

            if (pinInfo != null) {
                WireSwatch(
                    colorCode = pinInfo.wireColor,
                    cornerRadius = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(horizontal = 1.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PinDetailCard(
    pinInfo: PinInfo?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pin_info_card"),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (pinInfo != null) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {
        AnimatedContent(
            targetState = pinInfo,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
            },
            label = "pin_detail_transition"
        ) { pin ->
            if (pin == null) {
                Text(
                    text = stringResource(R.string.pin_select_prompt),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            } else {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pin_title_format, pin.number, pin.title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WireSwatch(
                            colorCode = pin.wireColor,
                            cornerRadius = 3.dp,
                            modifier = Modifier
                                .width(38.dp)
                                .height(14.dp)
                        )
                        Text(
                            text = pin.wireColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = stringResource(R.string.pin_connectors_format, pin.connectors),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = pin.checkInstruction,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetyNoticeCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CautionTint,
        border = BorderStroke(1.dp, CautionBorderColor.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = CautionBorderColor,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Text(
                text = stringResource(R.string.pin_safety_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
