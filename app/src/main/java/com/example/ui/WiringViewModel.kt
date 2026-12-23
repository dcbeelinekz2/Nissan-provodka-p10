package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.AppTab
import com.example.data.ComponentPart
import com.example.data.WiringData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WiringUiState(
    val selectedTab: AppTab = AppTab.CONNECTOR,
    val selectedPinNumber: Int? = null,
    val searchQuery: String = "",
    val filteredParts: List<ComponentPart> = WiringData.parts,
    val expandedPartIds: Set<String> = emptySet(),
    val selectedDiagramIndex: Int = 0,
    val diagramZoomPercent: Int = WiringData.diagrams.first().defaultZoomPercent,
    val scrollToInfoTrigger: Int = 0
)

class WiringViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(WiringUiState())
    val uiState: StateFlow<WiringUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectPin(pinNumber: Int) {
        if (!WiringData.pins.containsKey(pinNumber)) return
        _uiState.update { it.copy(selectedPinNumber = pinNumber) }
    }

    fun jumpToPinFromPart(pinNumber: Int) {
        if (!WiringData.pins.containsKey(pinNumber)) return
        _uiState.update {
            it.copy(
                selectedTab = AppTab.CONNECTOR,
                selectedPinNumber = pinNumber,
                scrollToInfoTrigger = it.scrollToInfoTrigger + 1
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredParts = WiringData.filterParts(query)
            )
        }
    }

    fun togglePartExpanded(partId: String) {
        _uiState.update { state ->
            val updated = if (state.expandedPartIds.contains(partId)) {
                state.expandedPartIds - partId
            } else {
                state.expandedPartIds + partId
            }
            state.copy(expandedPartIds = updated)
        }
    }

    fun selectDiagram(index: Int) {
        val safeIndex = index.coerceIn(0, WiringData.diagrams.lastIndex)
        _uiState.update {
            it.copy(
                selectedDiagramIndex = safeIndex,
                diagramZoomPercent = WiringData.diagrams[safeIndex].defaultZoomPercent
            )
        }
    }

    fun zoomInDiagram() {
        _uiState.update {
            it.copy(diagramZoomPercent = (it.diagramZoomPercent + 50).coerceIn(100, 500))
        }
    }

    fun zoomOutDiagram() {
        _uiState.update {
            it.copy(diagramZoomPercent = (it.diagramZoomPercent - 50).coerceIn(100, 500))
        }
    }

    fun setDiagramZoom(zoomPercent: Int) {
        _uiState.update {
            it.copy(diagramZoomPercent = zoomPercent.coerceIn(100, 500))
        }
    }
}
