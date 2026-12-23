package com.example.data

import com.example.R

object WiringData {
    private const val CHECK_OUTPUT =
        "Снимите разъём ЭБУ, зажигание ON: на этом контакте жгута должно быть около 12 В (через обмотку). Нет напряжения: проверьте общий плюс, обмотку и провод."

    private const val CHECK_GROUND =
        "Прозвонка на «массу» кузова: около 0 Ом."

    val pins: Map<Int, PinInfo> = mapOf(
        1 to PinInfo(
            number = 1,
            wireColor = "PU",
            title = "Сигнал стартера",
            connectors = "F21 → M43 → блок предохранителей",
            checkInstruction = "+12 В только во время прокрутки стартером."
        ),
        2 to PinInfo(
            number = 2,
            wireColor = "OR/B",
            title = "Задние противотуманки (сигнал нагрузки)",
            connectors = "M28 → реле E37",
            checkInstruction = "+12 В при включённых задних противотуманках. Такого же цвета провод у контакта 107, не путайте."
        ),
        3 to PinInfo(
            number = 3,
            wireColor = "W/B",
            title = "Переключатель вентилятора печки",
            connectors = "F21 → M43 → M34",
            checkInstruction = "Переключатель замыкает на массу. Щёлкайте скоростями и следите за прозвонкой."
        ),
        4 to PinInfo(
            number = 4,
            wireColor = "BR/W",
            title = "Сигнал работы вентилятора радиатора",
            connectors = "M28 → реле вентилятора E5",
            checkInstruction = "+12 В, когда крутится вентилятор."
        ),
        5 to PinInfo(
            number = 5,
            wireColor = "L/W",
            title = "Обогрев заднего стекла",
            connectors = "F23 → M45 → реле M14",
            checkInstruction = "+12 В при включённом обогреве."
        ),
        8 to PinInfo(
            number = 8,
            wireColor = "R",
            title = "Диагностическая колодка",
            connectors = "F21 → M43 → M12",
            checkInstruction = "Прозвоните провод до колодки M12."
        ),
        9 to PinInfo(
            number = 9,
            wireColor = "G/OR",
            title = "Выключатели нейтрали и сцепления",
            connectors = "F21 → M43 → M18 / E222",
            checkInstruction = "Замыкание на массу меняется при нейтрали и нажатии сцепления."
        ),
        12 to PinInfo(
            number = 12,
            wireColor = "Y/G",
            title = "Датчик скорости (в щитке приборов)",
            connectors = "F21 → M43 → M23",
            checkInstruction = "При медленном прокатывании машины контакт должен замыкаться и размыкаться на массу."
        ),
        15 to PinInfo(
            number = 15,
            wireColor = "G/Y",
            title = "Датчик давления ГУР",
            connectors = "F12",
            checkInstruction = "Выключатель на массу. Срабатывает при вывернутом руле на работающем моторе."
        ),
        16 to PinInfo(
            number = 16,
            wireColor = "Y",
            title = "Концевик дроссельной заслонки",
            connectors = "F7",
            checkInstruction = "Выключатель на массу. Прозвонка должна меняться при нажатии на газ."
        ),
        18 to PinInfo(
            number = 18,
            wireColor = "B",
            title = "Датчик угла коленвала (в трамблёре), сигнал",
            connectors = "F2",
            checkInstruction = "Провод чёрный и экранированный, но это НЕ масса. Прозвоните до F2."
        ),
        19 to PinInfo(
            number = 19,
            wireColor = "W",
            title = "Датчик угла коленвала (в трамблёре), сигнал",
            connectors = "F2",
            checkInstruction = "Экранированный провод. Прозвоните до F2."
        ),
        20 to PinInfo(
            number = 20,
            wireColor = "B",
            title = "Масса датчиков: температуры и разрежения",
            connectors = "F14, F4",
            checkInstruction = "Прозвоните до чёрных проводов в F14 и F4. Масса идёт через сам блок."
        ),
        21 to PinInfo(
            number = 21,
            wireColor = "W",
            title = "Лямбда-зонд",
            connectors = "F16",
            checkInstruction = "Экранированный провод. Прозвоните до F16."
        ),
        22 to PinInfo(
            number = 22,
            wireColor = "B",
            title = "Масса ЭБУ",
            connectors = "F15 (двигатель)",
            checkInstruction = CHECK_GROUND
        ),
        26 to PinInfo(
            number = 26,
            wireColor = "W",
            title = "Управление коммутатором (силовой транзистор)",
            connectors = "F5",
            checkInstruction = "Прозвоните до белого провода в F5."
        ),
        30 to PinInfo(
            number = 30,
            wireColor = "OR",
            title = "Датчик разрежения (boost pressure), сигнал",
            connectors = "F4",
            checkInstruction = "Прозвоните до F4."
        ),
        31 to PinInfo(
            number = 31,
            wireColor = "L/OR",
            title = "Датчик температуры двигателя, сигнал",
            connectors = "F14",
            checkInstruction = "При снятом разъёме ЭБУ сопротивление между 31 и 20 равно сопротивлению датчика (ориентир Nissan NTC: 20°C ≈ 2.1–2.9 кОм, 50°C ≈ 0.68–1.00 кОм, 80°C ≈ 0.30–0.33 кОм)."
        ),
        32 to PinInfo(
            number = 32,
            wireColor = "B",
            title = "Масса ЭБУ",
            connectors = "F15 (двигатель)",
            checkInstruction = CHECK_GROUND
        ),
        101 to PinInfo(
            number = 101,
            wireColor = "W/B",
            title = "Питание ЭБУ от реле E.C.C.",
            connectors = "M4/E101 → реле E5",
            checkInstruction = "+12 В при зажигании ON. Нет: проверьте плавкую вставку, реле E.C.C., провода W (вход) и B/R (обмотка), диод E9."
        ),
        103 to PinInfo(
            number = 103,
            wireColor = "BR",
            title = "Соленоид состава смеси",
            connectors = "F8 (карбюратор)",
            checkInstruction = CHECK_OUTPUT
        ),
        104 to PinInfo(
            number = 104,
            wireColor = "Y/G",
            title = "Клапан отсечки топлива",
            connectors = "F7 (карбюратор)",
            checkInstruction = CHECK_OUTPUT
        ),
        107 to PinInfo(
            number = 107,
            wireColor = "OR/B",
            title = "Реле подогрева смеси",
            connectors = "F24 → M28 → реле E5",
            checkInstruction = CHECK_OUTPUT
        ),
        108 to PinInfo(
            number = 108,
            wireColor = "L",
            title = "Соленоид ускорительного насоса",
            connectors = "F7 (карбюратор)",
            checkInstruction = CHECK_OUTPUT
        ),
        109 to PinInfo(
            number = 109,
            wireColor = "B",
            title = "Масса ЭБУ",
            connectors = "масса двигателя F15",
            checkInstruction = CHECK_GROUND
        ),
        112 to PinInfo(
            number = 112,
            wireColor = "BR/W",
            title = "Соленоид повышения холостых (idle-up)",
            connectors = "F8 (карбюратор)",
            checkInstruction = CHECK_OUTPUT
        ),
        116 to PinInfo(
            number = 116,
            wireColor = "L/B",
            title = "Клапан подачи воздуха в выпуск (A.I.V.)",
            connectors = "F6",
            checkInstruction = CHECK_OUTPUT
        ),
    )

    val parts: List<ComponentPart> = listOf(
        ComponentPart(
            id = "E5",
            name = "Реле E.C.C.",
            connectorCode = "E5",
            wires = listOf(
                WireEntry("W", "вход +12 В от плавкой вставки"),
                WireEntry("W/B", "выход на ЭБУ", 101),
                WireEntry("B/R", "обмотка, +12 В зажигания"),
                WireEntry("W/B", "обмотка → диод E9 → масса"),
            )
        ),
        ComponentPart(
            id = "F2",
            name = "Датчик угла коленвала",
            connectorCode = "F2",
            wires = listOf(
                WireEntry("W/B", "питание", 101),
                WireEntry("B", "сигнал", 18),
                WireEntry("W", "сигнал", 19),
                WireEntry("B", "масса"),
            )
        ),
        ComponentPart(
            id = "F4",
            name = "Датчик разрежения",
            connectorCode = "F4",
            wires = listOf(
                WireEntry("W/B", "питание (со стороны датчика: R)", 101),
                WireEntry("OR", "сигнал (со стороны датчика: Y)", 30),
                WireEntry("B", "масса датчиков (со стороны датчика: B)", 20),
            )
        ),
        ComponentPart(
            id = "F14",
            name = "Датчик температуры двигателя",
            connectorCode = "F14",
            wires = listOf(
                WireEntry("L/OR", "сигнал", 31),
                WireEntry("B", "масса датчиков", 20),
            )
        ),
        ComponentPart(
            id = "F16",
            name = "Лямбда-зонд",
            connectorCode = "F16",
            wires = listOf(
                WireEntry("W", "сигнал", 21),
            )
        ),
        ComponentPart(
            id = "F5",
            name = "Силовой транзистор (коммутатор)",
            connectorCode = "F5",
            wires = listOf(
                WireEntry("W", "управление", 26),
                WireEntry("Y", "катушка зажигания"),
                WireEntry("B", "масса"),
            )
        ),
        ComponentPart(
            id = "F3",
            name = "Катушка зажигания",
            connectorCode = "F3",
            wires = listOf(
                WireEntry("BR", "+12 В зажигания (по схеме)"),
                WireEntry("Y", "к коммутатору"),
            )
        ),
        ComponentPart(
            id = "F9",
            name = "Резистор и конденсатор",
            connectorCode = "F9",
            wires = listOf(
                WireEntry("L/B", "тахометр"),
                WireEntry("Y", "катушка"),
                WireEntry("B/R", "+12 В зажигания"),
                WireEntry("B", "масса"),
            )
        ),
        ComponentPart(
            id = "F8",
            name = "Карбюратор: соленоиды смеси и холостых",
            connectorCode = "F8",
            wires = listOf(
                WireEntry("BR", "состав смеси", 103),
                WireEntry("BR/W", "idle-up", 112),
                WireEntry("B/Y", "общий +12 В, это не масса"),
            )
        ),
        ComponentPart(
            id = "F7",
            name = "Карбюратор: отсечка, насос, концевик",
            connectorCode = "F7",
            wires = listOf(
                WireEntry("Y/G", "отсечка топлива", 104),
                WireEntry("L", "ускорительный насос", 108),
                WireEntry("Y", "концевик заслонки", 16),
                WireEntry("B", "масса концевика"),
                WireEntry("B/Y", "общий +12 В, это не масса"),
                WireEntry("BR/W", "по схеме: подогрев автоподсоса"),
            )
        ),
        ComponentPart(
            id = "F6",
            name = "Клапан A.I.V.",
            connectorCode = "F6",
            wires = listOf(
                WireEntry("L/B", "управление", 116),
                WireEntry("B/Y", "+12 В"),
            )
        ),
        ComponentPart(
            id = "F12",
            name = "Датчик давления ГУР",
            connectorCode = "F12",
            wires = listOf(
                WireEntry("G/Y", "сигнал", 15),
                WireEntry("B", "масса"),
            )
        ),
        ComponentPart(
            id = "F10",
            name = "Подогреватель смеси",
            connectorCode = "F10",
            wires = listOf(
                WireEntry("OR/L", "питание от реле"),
                WireEntry("B", "масса"),
            )
        ),
        ComponentPart(
            id = "F13",
            name = "Температурный выключатель вентилятора",
            connectorCode = "F13",
            wires = listOf(
                WireEntry("B/L", "к реле вентилятора"),
                WireEntry("B", "масса"),
            )
        ),
    )

    val connectors: List<ConnectorSpec> = listOf(
        ConnectorSpec(
            titleRes = R.string.connector_16_title,
            columns = 8,
            pins = (101..116).toList()
        ),
        ConnectorSpec(
            titleRes = R.string.connector_12_title,
            columns = 6,
            pins = (1..12).toList()
        ),
        ConnectorSpec(
            titleRes = R.string.connector_20_title,
            columns = 10,
            pins = (13..22).toList() + (23..32).toList()
        ),
    )

    val diagrams: List<DiagramSpec> = listOf(
        DiagramSpec("ecu", R.string.diagram_ecu, R.drawable.diagram_schema, 200),
        DiagramSpec("engine", R.string.diagram_engine, R.drawable.diagram_engine, 180),
        DiagramSpec("body", R.string.diagram_body, R.drawable.diagram_body, 180),
        DiagramSpec("pins", R.string.diagram_pins, R.drawable.diagram_pins, 250),
    )

    val colorLegend: List<ColorLegendItem> = listOf(
        ColorLegendItem("B", "чёрный"),
        ColorLegendItem("W", "белый"),
        ColorLegendItem("R", "красный"),
        ColorLegendItem("G", "зелёный"),
        ColorLegendItem("L", "синий"),
        ColorLegendItem("Y", "жёлтый"),
        ColorLegendItem("BR", "коричневый"),
        ColorLegendItem("OR", "оранжевый"),
        ColorLegendItem("PU", "фиолетовый"),
    )

    private val digitsOnlyRegex = Regex("^\\d+$")

    fun filterParts(rawQuery: String): List<ComponentPart> {
        val query = rawQuery.trim().lowercase()
        if (query.isEmpty()) return parts
        val isDigitsOnly = digitsOnlyRegex.matches(query)
        return parts.filter { part ->
            val fields = buildList {
                add(part.name)
                add(part.connectorCode)
                part.wires.forEach { wire ->
                    add(wire.wireColor)
                    add(wire.description)
                    wire.ecuPin?.let { add(it.toString()) }
                }
            }
            fields.any { field ->
                if (isDigitsOnly) {
                    field == query
                } else {
                    field.lowercase().contains(query)
                }
            }
        }
    }
}
