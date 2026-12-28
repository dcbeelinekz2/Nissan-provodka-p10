package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

enum class AppTab(@StringRes val labelRes: Int) {
    CONNECTOR(com.example.R.string.tab_connector),
    PARTS(com.example.R.string.tab_parts),
    DIAGRAMS(com.example.R.string.tab_diagrams),
    ELECTRIC(com.example.R.string.tab_electric),
    HELP(com.example.R.string.tab_help)
}

data class PinInfo(
    val number: Int,
    val wireColor: String,
    val title: String,
    val connectors: String,
    val checkInstruction: String
)

data class WireEntry(
    val wireColor: String,
    val description: String,
    val ecuPin: Int? = null
)

data class ComponentPart(
    val id: String,
    val name: String,
    val connectorCode: String,
    val wires: List<WireEntry>
)

data class ConnectorSpec(
    @StringRes val titleRes: Int,
    val columns: Int,
    val pins: List<Int>
)

data class DiagramSpec(
    val id: String,
    @StringRes val labelRes: Int,
    @DrawableRes val drawableRes: Int,
    val defaultZoomPercent: Int
)

data class ColorLegendItem(
    val code: String,
    val label: String
)
