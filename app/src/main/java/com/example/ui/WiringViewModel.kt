package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.AppTab
import com.example.data.ComponentPart
import com.example.data.GaragePrefs
import com.example.data.PinCheckStatus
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
    val scrollToInfoTrigger: Int = 0,
    val pinStatuses: Map<Int, PinCheckStatus> = emptyMap(),
    val pinNotes: Map<Int, String> = emptyMap(),
    val favoritePins: Set<Int> = emptySet(),
    val keepScreenOn: Boolean = false
)

class WiringViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GaragePrefs(application)

    private val _uiState = MutableStateFlow(
        WiringUiState(
            pinStatuses = prefs.loadStatuses(),
            pinNotes = prefs.loadNotes(),
            favoritePins = prefs.loadFavorites(),
            keepScreenOn = prefs.loadKeepScreenOn()
        )
    )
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

    fun setPinStatus(pinNumber: Int, status: PinCheckStatus) {
        if (!WiringData.pins.containsKey(pinNumber)) return
        prefs.saveStatus(pinNumber, status)
        _uiState.update { state ->
            val updated = state.pinStatuses.toMutableMap()
            if (status == PinCheckStatus.UNCHECKED) {
                updated.remove(pinNumber)
            } else {
                updated[pinNumber] = status
            }
            state.copy(pinStatuses = updated)
        }
    }

    fun setPinNote(pinNumber: Int, note: String) {
        if (!WiringData.pins.containsKey(pinNumber)) return
        prefs.saveNote(pinNumber, note)
        _uiState.update { state ->
            val updated = state.pinNotes.toMutableMap()
            if (note.isBlank()) {
                updated.remove(pinNumber)
            } else {
                updated[pinNumber] = note
            }
            state.copy(pinNotes = updated)
        }
    }

    fun toggleFavoritePin(pinNumber: Int) {
        if (!WiringData.pins.containsKey(pinNumber)) return
        _uiState.update { state ->
            val updated = if (pinNumber in state.favoritePins) {
                state.favoritePins - pinNumber
            } else {
                state.favoritePins + pinNumber
            }
            prefs.saveFavorites(updated)
            state.copy(favoritePins = updated)
        }
    }

    fun resetAllChecks() {
        prefs.clearChecklistAndNotes()
        _uiState.update { it.copy(pinStatuses = emptyMap(), pinNotes = emptyMap()) }
    }

    fun toggleKeepScreenOn() {
        _uiState.update { state ->
            val next = !state.keepScreenOn
            prefs.saveKeepScreenOn(next)
            state.copy(keepScreenOn = next)
        }
    }
}
