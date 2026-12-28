package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Schema
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.ui.WiringUiState
import com.example.ui.WiringViewModel
import com.example.ui.screens.ConnectorScreen
import com.example.ui.screens.DiagramsScreen
import com.example.ui.screens.ElectricScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.PartsScreen
import com.example.ui.theme.CautionBorderColor
import com.example.ui.theme.ProvodkaP10Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ProvodkaP10Theme {
                ProvodkaApp()
            }
        }
    }
}

@Composable
private fun ProvodkaApp(
    viewModel: WiringViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current

    // Keep screen awake while working in the garage without requiring extra permissions
    DisposableEffect(view, state.keepScreenOn) {
        view.keepScreenOn = state.keepScreenOn
        onDispose {
            view.keepScreenOn = false
        }
    }

    // Return to primary connector tab on system Back from secondary tabs
    BackHandler(enabled = state.selectedTab != AppTab.CONNECTOR) {
        viewModel.selectTab(AppTab.CONNECTOR)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 600.dp

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    AppTab.entries.forEach { tab ->
                        val isSelected = state.selectedTab == tab
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab, isSelected),
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(tab.labelRes),
                                    maxLines = 1
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                VerticalDivider(color = MaterialTheme.colorScheme.outline)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppHeader(
                        keepScreenOn = state.keepScreenOn,
                        onToggleKeepScreenOn = viewModel::toggleKeepScreenOn,
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                    ) {
                        TabContent(state = state, viewModel = viewModel)
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val isSelected = state.selectedTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, isSelected),
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AppHeader(
                        keepScreenOn = state.keepScreenOn,
                        onToggleKeepScreenOn = viewModel::toggleKeepScreenOn
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Box(modifier = Modifier.weight(1f)) {
                        TabContent(state = state, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppHeader(
    keepScreenOn: Boolean,
    onToggleKeepScreenOn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_header_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    if (keepScreenOn) R.string.garage_mode_on else R.string.app_header_subtitle
                ),
                style = MaterialTheme.typography.bodySmall,
                color = if (keepScreenOn) CautionBorderColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (keepScreenOn) CautionBorderColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.dp,
                color = if (keepScreenOn) CautionBorderColor else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.padding(end = 4.dp)
        ) {
            IconButton(
                onClick = onToggleKeepScreenOn,
                modifier = Modifier.testTag("garage_keep_screen_on_button")
            ) {
                Icon(
                    imageVector = if (keepScreenOn) Icons.Rounded.LightMode else Icons.Outlined.LightMode,
                    contentDescription = stringResource(R.string.garage_mode_cd),
                    tint = if (keepScreenOn) CautionBorderColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TabContent(
    state: WiringUiState,
    viewModel: WiringViewModel
) {
    when (state.selectedTab) {
        AppTab.CONNECTOR -> ConnectorScreen(
            selectedPinNumber = state.selectedPinNumber,
            scrollToInfoTrigger = state.scrollToInfoTrigger,
            pinStatuses = state.pinStatuses,
            pinNotes = state.pinNotes,
            favoritePins = state.favoritePins,
            onPinSelected = viewModel::selectPin,
            onSetPinStatus = viewModel::setPinStatus,
            onSetPinNote = viewModel::setPinNote,
            onToggleFavorite = viewModel::toggleFavoritePin,
            onResetChecklist = viewModel::resetAllChecks
        )

        AppTab.PARTS -> PartsScreen(
            searchQuery = state.searchQuery,
            filteredParts = state.filteredParts,
            expandedPartIds = state.expandedPartIds,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onToggleExpanded = viewModel::togglePartExpanded,
            onWirePinClick = viewModel::jumpToPinFromPart
        )

        AppTab.DIAGRAMS -> DiagramsScreen(
            selectedDiagramIndex = state.selectedDiagramIndex,
            zoomPercent = state.diagramZoomPercent,
            onSelectDiagram = viewModel::selectDiagram,
            onZoomIn = viewModel::zoomInDiagram,
            onZoomOut = viewModel::zoomOutDiagram,
            onZoomChange = viewModel::setDiagramZoom,
            onOpenPinDetails = viewModel::jumpToPinFromPart
        )

        AppTab.ELECTRIC -> ElectricScreen(
            onExit = { viewModel.selectTab(AppTab.CONNECTOR) }
        )

        AppTab.HELP -> HelpScreen(
            pinStatuses = state.pinStatuses,
            onPinClick = viewModel::jumpToPinFromPart
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.CONNECTOR -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    AppTab.PARTS -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
    AppTab.DIAGRAMS -> if (selected) Icons.Rounded.Schema else Icons.Outlined.Schema
    AppTab.ELECTRIC -> if (selected) Icons.Rounded.Bolt else Icons.Outlined.Bolt
    AppTab.HELP -> if (selected) Icons.Rounded.Build else Icons.Outlined.Build
}
