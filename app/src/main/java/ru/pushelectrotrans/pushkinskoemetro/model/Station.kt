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
    val descriptionRu: String,
    val descriptionEn: String,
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
            nameRu = "Линия 1",
            nameEn = "Line 1",
            descriptionRu = "Пушкинско-Красноармейская",
            descriptionEn = "Pushkino–Krasnoarmeyskaya",
            stationsRu = "Московский проспект — Рынок",
            stationsEn = "Moskovsky Prospekt — Rynek",
            color = Color(0xFFD71920)
        ),
        FutureLine(
            nameRu = "Линия 1А",
            nameEn = "Line 1A",
            descriptionRu = "Ответвление Пушкинско-Красноармейской линии",
            descriptionEn = "Pushkino–Krasnoarmeyskaya line branch",
            stationsRu = "Пушкино Парк — Лесные Поляны",
            stationsEn = "Pushkino Park — Lesnye Polyany",
            color = Color(0xFFD71920)
        ),
        FutureLine(
            nameRu = "Линия 2",
            nameEn = "Line 2",
            descriptionRu = "Красноармейско-Ивантеевская",
            descriptionEn = "Krasnoarmeysko–Ivanteevskaya",
            stationsRu = "Рынок — Трудовая",
            stationsEn = "Rynek — Trudovaya",
            color = Color(0xFF1976D2)
        ),
        FutureLine(
            nameRu = "Линия 3",
            nameEn = "Line 3",
            descriptionRu = "Московско-Василёвская",
            descriptionEn = "Moskovsko–Vasilyovskaya",
            stationsRu = "Московский проспект — Василёво",
            stationsEn = "Moskovsky Prospekt — Vasilevo",
            color = Color(0xFF2E7D32)
        ),
        FutureLine(
            nameRu = "Линия 4",
            nameEn = "Line 4",
            descriptionRu = "Софрино-Невзоровская",
            descriptionEn = "Sofrino–Nevzorovskaya",
            stationsRu = "Трудовая — Железнодорожная",
            stationsEn = "Trudovaya — Zheleznodorozhnaya",
            color = Color(0xFFF9A825)
        ),
        FutureLine(
            nameRu = "Линия 5",
            nameEn = "Line 5",
            descriptionRu = "Кольцевая · Малая кольцевая",
            descriptionEn = "Ring line · Small ring",
            stationsRu = "Пушкино Парк — Останкино — Лесная — Пушкино Парк",
            stationsEn = "Pushkino Park — Ostankino — Lesnaya — Pushkino Park",
            color = Color(0xFFEF6C00)
        ),
        FutureLine(
            nameRu = "Линия 6",
            nameEn = "Line 6",
            descriptionRu = "Большая кольцевая",
            descriptionEn = "Large ring",
            stationsRu = "Московский проспект — Трудовая — Банный Лес — Железнодорожная — Московский проспект",
            stationsEn = "Moskovsky Prospekt — Trudovaya — Banny Les — Zheleznodorozhnaya — Moskovsky Prospekt",
            color = Color(0xFF7B1FA2)
        ),
        FutureLine(
            nameRu = "Линия 6А",
            nameEn = "Line 6A",
            descriptionRu = "Ответвление БКЛ",
            descriptionEn = "Large ring branch",
            stationsRu = "Московский проспект — Черкизовская",
            stationsEn = "Moskovsky Prospekt — Cherkizovskaya",
            color = Color(0xFF7B1FA2)
        )
    )
}

fun stationName(station: Station, english: Boolean): String =
    if (english) station.nameEn else station.nameRu
