package com.example.data

import android.content.Context
import android.content.Intent

object ReportFormatter {
    fun buildChecklistReport(
        pinStatuses: Map<Int, PinCheckStatus>,
        pinNotes: Map<Int, String>,
        favoritePins: Set<Int>
    ): String {
        val total = WiringData.pins.size
        val okCount = pinStatuses.values.count { it == PinCheckStatus.OK }
        val issueCount = pinStatuses.values.count { it == PinCheckStatus.ISSUE }
        val checkedCount = okCount + issueCount

        return buildString {
            appendLine("Проводка Nissan Primera P10 GA16DS — отчёт прозвонки")
            appendLine("Проверено: $checkedCount/$total (норма: $okCount, проблема: $issueCount)")

            val activePins = (pinStatuses.keys + pinNotes.keys).distinct().sorted()
            if (activePins.isEmpty()) {
                appendLine()
                appendLine("Отмеченных контактов и заметок пока нет.")
            } else {
                appendLine()
                activePins.forEach { pinNumber ->
                    val info = WiringData.pins[pinNumber] ?: return@forEach
                    val statusLabel = when (pinStatuses[pinNumber]) {
                        PinCheckStatus.OK -> "[Норма]"
                        PinCheckStatus.ISSUE -> "[ПРОБЛЕМА]"
                        else -> "[Заметка]"
                    }
                    append("$statusLabel Пин $pinNumber (${info.wireColor}) — ${info.title}")
                    val note = pinNotes[pinNumber]?.trim()
                    if (!note.isNullOrEmpty()) {
                        append(" | Замер: $note")
                    }
                    appendLine()
                }
            }

            if (favoritePins.isNotEmpty()) {
                appendLine()
                append("Избранные контакты: ")
                appendLine(favoritePins.sorted().joinToString(", "))
            }
        }.trim()
    }

    fun shareReport(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Отчёт прозвонки P10 GA16DS")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Поделиться отчётом")
        context.startActivity(chooser)
    }
}

data class UniversalSearchResults(
    val parts: List<ComponentPart>,
    val pins: List<PinInfo>,
    val relays: List<RelayItem>,
    val symptoms: List<SymptomGuide>
) {
    val isEmpty: Boolean
        get() = parts.isEmpty() && pins.isEmpty() && relays.isEmpty() && symptoms.isEmpty()
}

object UniversalSearch {
    private val digitsOnlyRegex = Regex("^\\d+$")

    fun search(rawQuery: String): UniversalSearchResults {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) {
            return UniversalSearchResults(
                parts = WiringData.parts,
                pins = emptyList(),
                relays = emptyList(),
                symptoms = emptyList()
            )
        }

        val isDigitsOnly = digitsOnlyRegex.matches(q)

        val matchedParts = WiringData.filterParts(rawQuery)

        val matchedPins = WiringData.pins.values
            .filter { pin ->
                if (isDigitsOnly) {
                    pin.number.toString() == q
                } else {
                    pin.title.lowercase().contains(q) ||
                        pin.wireColor.lowercase().contains(q) ||
                        pin.connectors.lowercase().contains(q) ||
                        pin.checkInstruction.lowercase().contains(q) ||
                        TraceData.wireColorDescription(pin.wireColor).lowercase().contains(q)
                }
            }
            .sortedBy { it.number }

        val matchedRelays = DiagnosticsData.relaysAndFuses.filter { relay ->
            if (isDigitsOnly) {
                relay.relatedPins.any { it.toString() == q }
            } else {
                relay.code.lowercase().contains(q) ||
                    relay.title.lowercase().contains(q) ||
                    relay.location.lowercase().contains(q) ||
                    relay.details.lowercase().contains(q)
            }
        }

        val matchedSymptoms = DiagnosticsData.symptoms.filter { symptom ->
            if (isDigitsOnly) {
                symptom.pins.any { it.toString() == q }
            } else {
                symptom.title.lowercase().contains(q) ||
                    symptom.summary.lowercase().contains(q) ||
                    symptom.steps.any { it.lowercase().contains(q) }
            }
        }

        return UniversalSearchResults(
            parts = matchedParts,
            pins = matchedPins,
            relays = matchedRelays,
            symptoms = matchedSymptoms
        )
    }
}
