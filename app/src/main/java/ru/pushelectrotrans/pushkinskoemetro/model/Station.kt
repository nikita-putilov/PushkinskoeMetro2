package ru.pushelectrotrans.pushkinskoemetro.model

import androidx.compose.ui.graphics.Color
import ru.pushelectrotrans.pushkinskoemetro.R

data class Station(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val transfersRu: String = "",
    val transfersEn: String = "",
    val factRu: String = "",
    val factEn: String = "",
    val x: Float = 0f,
    val y: Float = 0f,
    val schemeResource: Int
)

data class FutureLine(
    val nameRu: String,
    val nameEn: String,
    val stationsRu: String,
    val stationsEn: String,
    val color: Color
)

object MetroData {

    val stations = listOf(
        Station(
            id = "moskovsky_prospekt",
            nameRu = "Московский проспект",
            nameEn = "Moskovsky Prospekt",
            transfersRu = "Будущие пересадки: 3, 6, 6А",
            transfersEn = "Future transfers: 3, 6, 6A",
            factRu = "Станция названа в честь главной улицы Пушкино.",
            factEn = "The station is named after the main street of Pushkino.",
            x = 0.341f,
            y = 0.660f,
            schemeResource = R.drawable.scheme_moskovskiy_prospect
        ),
        Station(
            id = "serebryanka",
            nameRu = "Серебрянка",
            nameEn = "Serebryanka",
            factRu = "Названа в честь реки Серебрянка и микрорайона Серебрянка в Пушкино.",
            factEn = "Named after the Serebryanka river and the Serebryanka district in Pushkino.",
            x = 0.509f,
            y = 0.494f,
            schemeResource = R.drawable.scheme_serebryanka
        ),
        Station(
            id = "pushkino_park",
            nameRu = "Пушкино Парк",
            nameEn = "Pushkino Park",
            transfersRu = "Будущая пересадка: 5",
            transfersEn = "Future interchange: 5",
            factRu = "Названа в честь ТЦ, расположенного неподалёку.",
            factEn = "Named after the shopping centre located nearby.",
            x = 0.703f,
            y = 0.334f,
            schemeResource = R.drawable.scheme_pushkino_park
        )
    )

    val futureLines = listOf(
        FutureLine(
            nameRu = "Линия 3 · Красноармейская",
            nameEn = "Line 3 · Krasnoarmeyskaya",
            stationsRu = "Московский проспект — Музейная — Лицейская",
            stationsEn = "Moskovsky Prospekt — Museum — Lyceum",
            color = Color(0xFF2E7D32)
        ),
        FutureLine(
            nameRu = "Линия 5 · Царскосельская",
            nameEn = "Line 5 · Tsarskoselskaya",
            stationsRu = "Пушкино Парк — Екатерининский дворец — Александровский парк",
            stationsEn = "Pushkino Park — Catherine Palace — Alexander Park",
            color = Color(0xFF7B1FA2)
        ),
        FutureLine(
            nameRu = "Линия 6 · Обводная",
            nameEn = "Line 6 · Obvodnaya",
            stationsRu = "Московский проспект — Гатчинское шоссе — Серебрянка",
            stationsEn = "Moskovsky Prospekt — Gatchina Highway — Serebryanka",
            color = Color(0xFFEF6C00)
        ),
        FutureLine(
            nameRu = "Линия 6А · Полукольцо",
            nameEn = "Line 6A · Half-ring",
            stationsRu = "Московский проспект — Дворец — Серебрянка",
            stationsEn = "Moskovsky Prospekt — Palace — Serebryanka",
            color = Color(0xFF00838F)
        )
    )
}

fun stationName(station: Station, english: Boolean): String =
    if (english) station.nameEn else station.nameRu
