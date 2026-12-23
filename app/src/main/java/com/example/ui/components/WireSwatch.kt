package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SwatchBorderColor
import com.example.ui.theme.WireColorMap

@Composable
fun WireSwatch(
    colorCode: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 2.dp
) {
    val parts = colorCode.split("/")
    val primaryColor = WireColorMap[parts.firstOrNull()] ?: Color.Transparent
    val stripeColor = parts.getOrNull(1)?.let { WireColorMap[it] }
    val shape = RoundedCornerShape(cornerRadius)

    Canvas(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, color = SwatchBorderColor, shape = shape)
    ) {
        if (stripeColor != null) {
            val bandHeight = size.height / 3f
            drawRect(
                color = primaryColor,
                topLeft = Offset.Zero,
                size = Size(size.width, bandHeight + 0.5f)
            )
            drawRect(
                color = stripeColor,
                topLeft = Offset(0f, bandHeight),
                size = Size(size.width, bandHeight + 0.5f)
            )
            drawRect(
                color = primaryColor,
                topLeft = Offset(0f, bandHeight * 2f),
                size = Size(size.width, bandHeight + 0.5f)
            )
        } else {
            drawRect(color = primaryColor)
        }
    }
}
