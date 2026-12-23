package com.example.data

enum class TraceGroup(val label: String) {
    ALL("Все"),
    C16("16 пин"),
    C12("12 пин"),
    C20("20 пин")
}

enum class SignalDirection(val symbol: String, val label: String) {
    INPUT("←", "Вход в ЭБУ"),
    OUTPUT("→", "Выход ЭБУ"),
    GROUND("⊥", "Масса"),
    POWER("⚡", "Питание")
}

data class TraceNode(
    val id: String,
    val code: String,
    val title: String,
    val group: TraceGroup
)

data class TraceWire(
    val id: String,
    val pinNumber: Int,
    val nodeId: String,
    val wireColor: String,
    val signalLabel: String,
    val direction: SignalDirection,
    val group: TraceGroup
)

object TraceData {
    private val colorNameRu: Map<String, String> = mapOf(
        "B" to "чёрный",
        "W" to "белый",
        "R" to "красный",
        "G" to "зелёный",
        "L" to "синий",
        "Y" to "жёлтый",
        "BR" to "коричневый",
        "OR" to "оранжевый",
        "PU" to "фиолетовый"
    )

    private val stripeInstrumentalRu: Map<String, String> = mapOf(
        "B" to "чёрной",
        "W" to "белой",
        "R" to "красной",
        "G" to "зелёной",
        "L" to "синей",
        "Y" to "жёлтой",
        "BR" to "коричневой",
        "OR" to "оранжевой",
        "PU" to "фиолетовой"
    )

    fun wireColorDescription(code: String): String {
        val parts = code.split("/")
        val base = colorNameRu[parts.firstOrNull()] ?: code
        val stripe = parts.getOrNull(1)?.let { stripeInstrumentalRu[it] }
        return if (stripe != null) "$base с $stripe полосой" else base
    }

    val nodes: List<TraceNode> = listOf(
        // 16-pin connector group
        TraceNode("E5_MAIN", "E5", "Реле E.C.C. и подогрев смеси", TraceGroup.C16),
        TraceNode("F8", "F8", "Карбюратор: смесь, idle-up", TraceGroup.C16),
        TraceNode("F7_OUT", "F7", "Карбюратор: отсечка, насос", TraceGroup.C16),
        TraceNode("F6", "F6", "Клапан A.I.V.", TraceGroup.C16),
        TraceNode("F15_16", "F15", "Масса двигателя (ЭБУ)", TraceGroup.C16),

        // 12-pin connector group
        TraceNode("M43_ST", "M43", "Стартер (замок зажигания)", TraceGroup.C12),
        TraceNode("E37", "E37", "Задние ПТФ (через M28)", TraceGroup.C12),
        TraceNode("M34", "M34", "Вентилятор печки", TraceGroup.C12),
        TraceNode("E5_FAN", "E5", "Реле вентилятора радиатора", TraceGroup.C12),
        TraceNode("M14", "M14", "Обогрев заднего стекла", TraceGroup.C12),
        TraceNode("M12", "M12", "Диагностическая колодка", TraceGroup.C12),
        TraceNode("M18", "M18/E222", "Нейтраль и сцепление", TraceGroup.C12),
        TraceNode("M23", "M23", "Датчик скорости (щиток)", TraceGroup.C12),

        // 20-pin connector group
        TraceNode("F12", "F12", "Датчик давления ГУР", TraceGroup.C20),
        TraceNode("F7_TPS", "F7", "Концевик дроссельной заслонки", TraceGroup.C20),
        TraceNode("F2", "F2", "Датчик угла коленвала", TraceGroup.C20),
        TraceNode("F4", "F4", "Датчик разрежения", TraceGroup.C20),
        TraceNode("F14", "F14", "Датчик температуры двигателя", TraceGroup.C20),
        TraceNode("F16", "F16", "Лямбда-зонд", TraceGroup.C20),
        TraceNode("F5", "F5", "Коммутатор (транзистор)", TraceGroup.C20),
        TraceNode("F15_20", "F15", "Масса двигателя (ЭБУ)", TraceGroup.C20)
    )

    val wires: List<TraceWire> = listOf(
        // 16-pin connector (101..116)
        TraceWire("w_101_e5", 101, "E5_MAIN", "W/B", "Питание ЭБУ от реле E.C.C.", SignalDirection.POWER, TraceGroup.C16),
        TraceWire("w_101_f2", 101, "F2", "W/B", "Питание датчика угла коленвала", SignalDirection.POWER, TraceGroup.C20),
        TraceWire("w_101_f4", 101, "F4", "W/B", "Питание датчика разрежения", SignalDirection.POWER, TraceGroup.C20),
        TraceWire("w_103_f8", 103, "F8", "BR", "Соленоид состава смеси", SignalDirection.OUTPUT, TraceGroup.C16),
        TraceWire("w_104_f7", 104, "F7_OUT", "Y/G", "Клапан отсечки топлива", SignalDirection.OUTPUT, TraceGroup.C16),
        TraceWire("w_107_e5", 107, "E5_MAIN", "OR/B", "Реле подогрева смеси", SignalDirection.OUTPUT, TraceGroup.C16),
        TraceWire("w_108_f7", 108, "F7_OUT", "L", "Соленоид ускорительного насоса", SignalDirection.OUTPUT, TraceGroup.C16),
        TraceWire("w_109_f15", 109, "F15_16", "B", "Масса ЭБУ", SignalDirection.GROUND, TraceGroup.C16),
        TraceWire("w_112_f8", 112, "F8", "BR/W", "Соленоид повышения холостых", SignalDirection.OUTPUT, TraceGroup.C16),
        TraceWire("w_116_f6", 116, "F6", "L/B", "Клапан A.I.V.", SignalDirection.OUTPUT, TraceGroup.C16),

        // 12-pin connector (1..12)
        TraceWire("w_1_m43", 1, "M43_ST", "PU", "Сигнал стартера", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_2_e37", 2, "E37", "OR/B", "Нагрузка: задние противотуманки", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_3_m34", 3, "M34", "W/B", "Переключатель вентилятора печки", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_4_e5", 4, "E5_FAN", "BR/W", "Сигнал вентилятора радиатора", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_5_m14", 5, "M14", "L/W", "Обогрев заднего стекла", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_8_m12", 8, "M12", "R", "Диагностическая линия", SignalDirection.OUTPUT, TraceGroup.C12),
        TraceWire("w_9_m18", 9, "M18", "G/OR", "Выключатели нейтрали и сцепления", SignalDirection.INPUT, TraceGroup.C12),
        TraceWire("w_12_m23", 12, "M23", "Y/G", "Датчик скорости", SignalDirection.INPUT, TraceGroup.C12),

        // 20-pin connector (13..32)
        TraceWire("w_15_f12", 15, "F12", "G/Y", "Датчик давления ГУР", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_16_f7", 16, "F7_TPS", "Y", "Концевик дроссельной заслонки", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_18_f2", 18, "F2", "B", "ДПКВ сигнал (экран, не масса)", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_19_f2", 19, "F2", "W", "ДПКВ сигнал (экран)", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_20_f14", 20, "F14", "B", "Масса датчика температуры", SignalDirection.GROUND, TraceGroup.C20),
        TraceWire("w_20_f4", 20, "F4", "B", "Масса датчика разрежения", SignalDirection.GROUND, TraceGroup.C20),
        TraceWire("w_21_f16", 21, "F16", "W", "Сигнал лямбда-зонда (экран)", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_22_f15", 22, "F15_20", "B", "Масса ЭБУ", SignalDirection.GROUND, TraceGroup.C20),
        TraceWire("w_26_f5", 26, "F5", "W", "Управление коммутатором", SignalDirection.OUTPUT, TraceGroup.C20),
        TraceWire("w_30_f4", 30, "F4", "OR", "Сигнал датчика разрежения", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_31_f14", 31, "F14", "L/OR", "Сигнал датчика температуры", SignalDirection.INPUT, TraceGroup.C20),
        TraceWire("w_32_f15", 32, "F15_20", "B", "Масса ЭБУ", SignalDirection.GROUND, TraceGroup.C20)
    )

    val nodeById: Map<String, TraceNode> = nodes.associateBy { it.id }

    fun wiresForGroup(group: TraceGroup): List<TraceWire> {
        return when (group) {
            TraceGroup.ALL -> wires
            TraceGroup.C16 -> wires.filter { it.group == TraceGroup.C16 || it.pinNumber == 101 }
            TraceGroup.C12 -> wires.filter { it.group == TraceGroup.C12 }
            TraceGroup.C20 -> wires.filter { it.group == TraceGroup.C20 }
        }
    }

    fun nodesForGroup(group: TraceGroup): List<TraceNode> {
        val visibleNodeIds = wiresForGroup(group).map { it.nodeId }.toSet()
        return nodes.filter { it.id in visibleNodeIds }
    }

    fun pinNumbersForGroup(group: TraceGroup): List<Int> {
        return wiresForGroup(group).map { it.pinNumber }.distinct()
    }
}
